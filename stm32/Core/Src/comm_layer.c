/**
 * @file    comm_layer.c
 * @brief   Communication Layer - Binary Framing over UART - Implementation
 *
 * Matches Android FrameProtocol.kt / StreamParser exactly.
 */

#include "comm_layer.h"
#include "main_app.h"
#include <string.h>

/* ── Private state ───────────────────────────────────────────────────────── */
static RxState_t   s_rx_state = RX_WAIT_SOF;

/* Ping-pong RX buffers — ISR ghi vào s_rx_buffers[s_rx_isr_idx], main đọc
 * s_rx_buffers[s_rx_ready_idx] sau khi s_frame_ready được set. Tránh ISR ghi
 * đè frame đang được main xử lý khi 2 lệnh Android đến trong cùng cửa sổ
 * MCP2515_SendFrame block (tối đa 10 ms). */
static CommFrame_t      s_rx_buffers[2];
static volatile uint8_t s_rx_isr_idx   = 0;  /* slot ISR đang build           */
static volatile uint8_t s_rx_ready_idx = 0;  /* slot main đọc                  */
static uint8_t          s_rx_idx       = 0;
static uint8_t          s_rx_xor       = 0;  /* running XOR accumulator       */

/* Single-byte interrupt receive buffer */
static uint8_t s_rx_byte;

/* Deferred error: set in ISR context, sent from main loop */
static volatile uint8_t s_pending_error = 0xFF;  /* 0xFF = no pending error */

/* ── Non-blocking TX queue ───────────────────────────────────────────────── */
/* 16 slots × 260 bytes ≈ 4 kB SRAM — hàng đợi phát UART không chặn: main
 * đưa khung vào hàng, ngắt TX gửi lần lượt. Hàng đầy thì bỏ khung và đếm. */
#define TX_QUEUE_DEPTH  16U
#define TX_FRAME_MAX    260U

typedef struct {
    uint8_t  buf[TX_FRAME_MAX];
    uint16_t len;
} TxSlot_t;

static TxSlot_t         s_tx_queue[TX_QUEUE_DEPTH];
static volatile uint8_t s_tx_head  = 0;   /* slot currently being sent       */
static volatile uint8_t s_tx_tail  = 0;   /* next free slot                  */
static volatile uint8_t s_tx_busy  = 0;   /* 1 = HAL_UART_Transmit_IT active */

/* ── Diagnostic counters (Phase 7) ──────────────────────────────────────── */
static volatile uint16_t s_dropped_frames = 0;  /* TX queue full count       */
static volatile uint16_t s_bad_rx_frames  = 0;  /* Bad checksum/EOF count    */

/* ── Private: compute XOR checksum ──────────────────────────────────────── */
/* CHECKSUM = TYPE XOR LEN XOR payload[0] XOR ... XOR payload[N-1]          */
static uint8_t xor_checksum(uint8_t type, uint8_t len,
                             const uint8_t *payload)
{
    uint8_t cs = type ^ len;
    for (uint8_t i = 0; i < len; i++) {
        cs ^= payload[i];
    }
    return cs;
}

/* ── Comm_Init ───────────────────────────────────────────────────────────── */
void Comm_Init(void)
{
    s_rx_state     = RX_WAIT_SOF;
    s_rx_idx       = 0;
    s_rx_xor       = 0;
    s_rx_isr_idx   = 0;
    s_rx_ready_idx = 0;
    /* Xoá cờ tràn có thể đã chốt nếu máy tính bảng gửi byte trước khi khởi tạo xong */
    __HAL_UART_CLEAR_OREFLAG(&COMM_UART);
    HAL_UART_Receive_IT(&COMM_UART, &s_rx_byte, 1);
}

/* ── Comm_RestartRx ──────────────────────────────────────────────────────── */
/* Bật lại nhận UART sau lỗi (ORE/FE/NE): HAL tắt ngắt nhận khi gặp lỗi tràn,
 * nếu không bật lại thì STM32 không còn nhận lệnh cho tới khi cấp nguồn lại. */
void Comm_RestartRx(void)
{
    s_rx_state = RX_WAIT_SOF;
    HAL_UART_Receive_IT(&COMM_UART, &s_rx_byte, 1);
}

/* ── Comm_EnsureRx ───────────────────────────────────────────────────────── */
/* Lưới an toàn gọi từ vòng lặp chính: nếu kênh nhận đang rảnh thì bật lại. */
void Comm_EnsureRx(void)
{
    if (COMM_UART.RxState == HAL_UART_STATE_READY) {
        Comm_RestartRx();
    }
}

/* ── Comm_SendFrame ──────────────────────────────────────────────────────── */
bool Comm_SendFrame(uint8_t type, const uint8_t *payload, uint8_t len)
{
    /* Build frame locally — max SOF(1)+TYPE(1)+LEN(1)+PAYLOAD(255)+CS(1)+EOF(1) = 260 B */
    uint8_t  tmp[TX_FRAME_MAX];
    uint16_t idx = 0;

    tmp[idx++] = COMM_SOF;
    tmp[idx++] = type;
    tmp[idx++] = len;

    if (len > 0 && payload) {
        memcpy(&tmp[idx], payload, len);
        idx += len;
    }

    tmp[idx++] = xor_checksum(type, len, payload ? payload : (const uint8_t *)"");
    tmp[idx++] = COMM_EOF;

    /* --- Critical section: enqueue + maybe start TX --- */
    __disable_irq();

    uint8_t next_tail = (uint8_t)((s_tx_tail + 1U) % TX_QUEUE_DEPTH);
    if (next_tail == s_tx_head) {
        /* Queue full — drop frame to avoid blocking.
         * Increment counter; main loop reports overflow to Android periodically. */
        s_dropped_frames++;
        __enable_irq();
        return false;
    }

    memcpy(s_tx_queue[s_tx_tail].buf, tmp, idx);
    s_tx_queue[s_tx_tail].len = idx;
    s_tx_tail = next_tail;

    if (!s_tx_busy) {
        s_tx_busy = 1U;
        HAL_UART_Transmit_IT(&COMM_UART,
                             s_tx_queue[s_tx_head].buf,
                             s_tx_queue[s_tx_head].len);
    }

    __enable_irq();
    return true;
}

/* ── Comm_UART_TxCallback ────────────────────────────────────────────────── */
/* Called from HAL_UART_TxCpltCallback in main.c (ISR context).               */
void Comm_UART_TxCallback(void)
{
    s_tx_head = (uint8_t)((s_tx_head + 1U) % TX_QUEUE_DEPTH);
    if (s_tx_head != s_tx_tail) {
        /* More frames waiting — send the next one */
        HAL_UART_Transmit_IT(&COMM_UART,
                             s_tx_queue[s_tx_head].buf,
                             s_tx_queue[s_tx_head].len);
    } else {
        s_tx_busy = 0U;
    }
}

/* ── Comm_SendAck ────────────────────────────────────────────────────────── */
bool Comm_SendAck(uint8_t acked_type)
{
    return Comm_SendFrame(FRAME_ACK, &acked_type, 1);
}

/* ── Comm_SendError ──────────────────────────────────────────────────────── */
bool Comm_SendError(uint8_t error_code)
{
    return Comm_SendFrame(FRAME_ERROR, &error_code, 1);
}

/* ── Comm_SendStatus ─────────────────────────────────────────────────────── */
bool Comm_SendStatus(uint8_t status_flags)
{
    return Comm_SendFrame(FRAME_STATUS, &status_flags, 1);
}

/* ── Comm_ProcessByte ────────────────────────────────────────────────────── */
bool Comm_ProcessByte(uint8_t byte)
{
    CommFrame_t *isr_frame = &s_rx_buffers[s_rx_isr_idx];

    switch (s_rx_state) {

        case RX_WAIT_SOF:
            if (byte == COMM_SOF) {
                s_rx_state = RX_WAIT_TYPE;
            }
            break;

        case RX_WAIT_TYPE:
            isr_frame->type = byte;
            s_rx_xor        = byte;   /* start XOR accumulation              */
            s_rx_state      = RX_WAIT_LEN;
            break;

        case RX_WAIT_LEN:
            if (byte > COMM_RX_MAX_LEN) {
                /* LEN hỏng: lệnh dài nhất là 13 byte. Đồng bộ lại ngay thay vì
                 * nuốt tới 255 byte tiếp theo.                              */
                s_rx_state      = RX_WAIT_SOF;
                s_pending_error = ERR_BAD_LENGTH;
                s_bad_rx_frames++;
                break;
            }
            isr_frame->len = byte;
            s_rx_xor      ^= byte;
            s_rx_idx       = 0;
            s_rx_state     = (byte == 0) ? RX_WAIT_CHECKSUM : RX_WAIT_PAYLOAD;
            break;

        case RX_WAIT_PAYLOAD:
            isr_frame->payload[s_rx_idx] = byte;
            s_rx_xor ^= byte;
            s_rx_idx++;
            if (s_rx_idx >= isr_frame->len) {
                s_rx_state = RX_WAIT_CHECKSUM;
            }
            break;

        case RX_WAIT_CHECKSUM:
            if (byte == s_rx_xor) {
                s_rx_state = RX_WAIT_EOF;
            } else {
                /* Checksum mismatch → resync; defer error to main loop */
                s_rx_state     = RX_WAIT_SOF;
                s_pending_error = ERR_BAD_FRAME;
                s_bad_rx_frames++;
            }
            break;

        case RX_WAIT_EOF:
            s_rx_state = RX_WAIT_SOF;
            if (byte == COMM_EOF) {
                /* Ping-pong: publish frame vừa hoàn thành sang ready slot,
                 * chuyển ISR sang slot khác để byte tiếp theo không ghi đè
                 * khi main loop chưa kịp xử lý.                          */
                s_rx_ready_idx = s_rx_isr_idx;
                s_rx_isr_idx   = (uint8_t)(s_rx_isr_idx ^ 1U);
                App_SetFrameReady();
                return true;
            }
            /* EOF mismatch → frame corrupted; defer error to main loop */
            s_pending_error = ERR_BAD_FRAME;
            s_bad_rx_frames++;
            break;

        default:
            s_rx_state = RX_WAIT_SOF;
            break;
    }

    return false;
}

/* ── Comm_GetFrame ───────────────────────────────────────────────────────── */
const CommFrame_t *Comm_GetFrame(void)
{
    /* Trả về slot vừa publish bởi ISR; main loop phải gọi NGAY sau khi thấy
     * s_frame_ready=true và xử lý xong trước khi 2 frame Android nữa đến (
     * trường hợp này hiếm vì Android serialize qua writeMutex).            */
    return &s_rx_buffers[s_rx_ready_idx];
}

/* ── Comm_ProcessPendingError ────────────────────────────────────────────── */
void Comm_ProcessPendingError(void)
{
    if (s_pending_error != 0xFF) {
        uint8_t code    = s_pending_error;
        s_pending_error = 0xFF;
        Comm_SendError(code);
    }
}

/* ── Comm_UART_RxCallback ────────────────────────────────────────────────── */
void Comm_UART_RxCallback(void)
{
    Comm_ProcessByte(s_rx_byte);
    HAL_UART_Receive_IT(&COMM_UART, &s_rx_byte, 1);
}

/* ── Diagnostic counter accessors (Phase 7) ──────────────────────────────── */
uint16_t Comm_GetDroppedFrameCount(void)
{
    return s_dropped_frames;
}

void Comm_ResetDroppedCount(void)
{
    s_dropped_frames = 0;
}

uint16_t Comm_GetBadFrameCount(void)
{
    return s_bad_rx_frames;
}
