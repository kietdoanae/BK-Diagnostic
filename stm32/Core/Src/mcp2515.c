/**
 * @file    mcp2515.c
 * @brief   MCP2515 CAN Controller SPI Driver - Implementation
 */

#include "mcp2515.h"

/* ── Private: CS helpers ─────────────────────────────────────────────────── */
static inline void cs_low(void)
{
    HAL_GPIO_WritePin(MCP2515_CS_GPIO, MCP2515_CS_PIN, GPIO_PIN_RESET);
}

static inline void cs_high(void)
{
    HAL_GPIO_WritePin(MCP2515_CS_GPIO, MCP2515_CS_PIN, GPIO_PIN_SET);
}

/* ── Private: SPI byte transfer ──────────────────────────────────────────── */
static uint8_t spi_transfer(uint8_t byte)
{
    uint8_t rx = 0;
    HAL_SPI_TransmitReceive(&MCP2515_SPI, &byte, &rx, 1, MCP2515_SPI_TIMEOUT_MS);
    return rx;
}

/* ── Private: Register read/write ────────────────────────────────────────── */
static void reg_write(uint8_t addr, uint8_t val)
{
    cs_low();
    spi_transfer(MCP2515_INSTR_WRITE);
    spi_transfer(addr);
    spi_transfer(val);
    cs_high();
}

static uint8_t reg_read(uint8_t addr)
{
    uint8_t val;
    cs_low();
    spi_transfer(MCP2515_INSTR_READ);
    spi_transfer(addr);
    val = spi_transfer(0x00);
    cs_high();
    return val;
}

static void reg_bit_modify(uint8_t addr, uint8_t mask, uint8_t val)
{
    cs_low();
    spi_transfer(MCP2515_INSTR_BIT_MODIFY);
    spi_transfer(addr);
    spi_transfer(mask);
    spi_transfer(val);
    cs_high();
}

/* ── MCP2515_Reset ───────────────────────────────────────────────────────── */
MCP2515_Status_t MCP2515_Reset(void)
{
    cs_low();
    spi_transfer(MCP2515_INSTR_RESET);
    cs_high();
    HAL_Delay(10);  /* Wait for MCP2515 to reset (~2 ms, use 10 ms for safety) */

    /* Verify we're in config mode after reset */
    uint8_t stat = reg_read(MCP2515_REG_CANSTAT);
    if ((stat & MCP2515_MODE_MASK) != MCP2515_MODE_CONFIG) {
        return MCP2515_ERROR;
    }
    return MCP2515_OK;
}

static void write_std_id_reg(uint8_t base, uint16_t id11);

/* ── MCP2515_Init ────────────────────────────────────────────────────────── */
MCP2515_Status_t MCP2515_Init(void)
{
    /* 1. Reset chip → enters CONFIG mode */
    if (MCP2515_Reset() != MCP2515_OK) {
        return MCP2515_ERROR;
    }

    /* 2. Set CAN bit timing: 500 kbps @ 8 MHz crystal */
    reg_write(MCP2515_REG_CNF1, MCP2515_CNF1_500KBPS);
    reg_write(MCP2515_REG_CNF2, MCP2515_CNF2_500KBPS);
    reg_write(MCP2515_REG_CNF3, MCP2515_CNF3_500KBPS);

    /* 3. Nhận mọi khung chuẩn 11-bit HỢP LỆ: RXM = 00, mask = 0.
     *    Không dùng RXM = 11: ở chế độ đó MCP2515 nạp cả phần khung bị lỗi
     *    vào bộ đệm, nên khi phát mà không nút nào ACK thì máy tính bảng
     *    nhận một dòng khung rỗng (ID 0, DLC 0) không dứt.
     *    Mask và filter không có giá trị mặc định sau reset nên ghi đủ.   */
    write_std_id_reg(MCP2515_REG_RXM0SIDH, 0x000);
    write_std_id_reg(MCP2515_REG_RXM1SIDH, 0x000);
    write_std_id_reg(MCP2515_REG_RXF0SIDH, 0x000);
    write_std_id_reg(MCP2515_REG_RXF1SIDH, 0x000);
    write_std_id_reg(MCP2515_REG_RXF2SIDH, 0x000);
    write_std_id_reg(MCP2515_REG_RXF3SIDH, 0x000);
    write_std_id_reg(MCP2515_REG_RXF4SIDH, 0x000);
    write_std_id_reg(MCP2515_REG_RXF5SIDH, 0x000);
    reg_write(MCP2515_REG_RXB0CTRL, MCP2515_RXB0CTRL_ACCEPT_ALL);  /* BUKT = 1: tràn sang RXB1 */
    reg_write(MCP2515_REG_RXB1CTRL, MCP2515_RXB1CTRL_ACCEPT_ALL);

    /* 4. Bật cờ ngắt RX0/RX1 trong CANINTE. Chân INT không nối về MCU;
     *    firmware đọc cờ CANINTF bằng polling.                          */
    reg_write(MCP2515_REG_CANINTE, MCP2515_INTF_RX0IF | MCP2515_INTF_RX1IF);

    /* 5. Switch to Normal mode */
    if (MCP2515_SetMode(MCP2515_MODE_NORMAL) != MCP2515_OK) {
        return MCP2515_ERROR;
    }

    return MCP2515_OK;
}

/* ── MCP2515_SetMode ─────────────────────────────────────────────────────── */
MCP2515_Status_t MCP2515_SetMode(uint8_t mode)
{
    reg_bit_modify(MCP2515_REG_CANCTRL, MCP2515_MODE_MASK, mode);

    /* Poll until mode change is confirmed (max 200 ms).
     * Một số module MCP2515 dùng thạch anh khởi động chậm (typical 10-50ms,
     * có module tới 200ms để stable). Trước đây timeout 10ms vừa đủ với
     * module cũ; sau khi đổi phần cứng, module mới khởi động chậm hơn nên
     * phải nới timeout. 200ms an toàn vì SetMode chỉ gọi khi init/chuyển
     * baud — không nằm trong hot path RX/TX.                               */
    uint32_t t_start = HAL_GetTick();
    while ((reg_read(MCP2515_REG_CANSTAT) & MCP2515_MODE_MASK) != mode) {
        if ((HAL_GetTick() - t_start) > 200) {
            return MCP2515_TIMEOUT;
        }
    }
    return MCP2515_OK;
}

/* ── MCP2515_SendFrame ───────────────────────────────────────────────────── */
MCP2515_Status_t MCP2515_SendFrame(const CAN_Frame_t *frame)
{
    if (!frame || frame->dlc > 8) return MCP2515_ERROR;

    /* Wait for TXB0 to be free (TXREQ bit clear).
     * Timeout 10 ms (cũ 50 ms) — đủ rộng cho 1 frame ở 125 kbps (~1 ms thực
     * tế ở 500 kbps) nhưng không block main loop quá lâu khi CAN bus lỗi.
     * Frame fail sẽ được Android retry; chấp nhận drop hơn là treo gateway. */
    uint32_t t_start = HAL_GetTick();
    while (reg_read(MCP2515_REG_TXB0CTRL) & 0x08) {  /* bit3 = TXREQ */
        if ((HAL_GetTick() - t_start) > 10) {
            /* Khung cũ chưa được nút nào ACK: huỷ yêu cầu phát (TXREQ = 0) để
             * nó không tự bắn ra khi bus hoạt động trở lại.              */
            reg_bit_modify(MCP2515_REG_TXB0CTRL, 0x08, 0x00);
            return MCP2515_TIMEOUT;
        }
    }

    /* Write SID (11-bit standard ID) */
    reg_write(MCP2515_REG_TXB0SIDH, (frame->id >> 3) & 0xFF);
    reg_write(MCP2515_REG_TXB0SIDL, (frame->id & 0x07) << 5);  /* EXIDE=0 */

    /* Write DLC */
    reg_write(MCP2515_REG_TXB0DLC, frame->dlc & 0x0F);

    /* Write data bytes */
    for (uint8_t i = 0; i < frame->dlc; i++) {
        reg_write(MCP2515_REG_TXB0D0 + i, frame->data[i]);
    }

    /* Request transmission */
    cs_low();
    spi_transfer(MCP2515_INSTR_RTS_TX0);
    cs_high();

    return MCP2515_OK;
}

/* ── MCP2515_RxAvailable ─────────────────────────────────────────────────── */
bool MCP2515_RxAvailable(void)
{
    uint8_t intf = reg_read(MCP2515_REG_CANINTF);
    return (intf & (MCP2515_INTF_RX0IF | MCP2515_INTF_RX1IF)) != 0;
}

/* ── Private: Burst-read one RX buffer via SPI ───────────────────────────── */
static MCP2515_Status_t read_rx_buffer(uint8_t instr, CAN_Frame_t *frame)
{
    cs_low();
    spi_transfer(instr);

    uint8_t sidh = spi_transfer(0x00);
    uint8_t sidl = spi_transfer(0x00);
    spi_transfer(0x00);  /* EID8 - not used */
    spi_transfer(0x00);  /* EID0 - not used */
    uint8_t dlc  = spi_transfer(0x00) & 0x0F;

    frame->id  = ((uint16_t)sidh << 3) | (sidl >> 5);
    if (dlc > 8) dlc = 8;                 /* DLC 9..15 trên bus vẫn chỉ có 8 byte */
    frame->dlc = dlc;
    for (uint8_t i = 0; i < 8; i++) frame->data[i] = 0;   /* không để sót dữ liệu khung trước */

    for (uint8_t i = 0; i < dlc; i++) {
        frame->data[i] = spi_transfer(0x00);
    }
    cs_high();

    return MCP2515_OK;
}

/* ── MCP2515_ReceiveFrame ────────────────────────────────────────────────── */
MCP2515_Status_t MCP2515_ReceiveFrame(CAN_Frame_t *frame)
{
    if (!frame) return MCP2515_ERROR;

    uint8_t intf = reg_read(MCP2515_REG_CANINTF);

    /* Prefer RXB0, fall back to RXB1 */
    if (intf & MCP2515_INTF_RX0IF) {
        return read_rx_buffer(MCP2515_INSTR_READ_RX0, frame);
    }
    if (intf & MCP2515_INTF_RX1IF) {
        return read_rx_buffer(MCP2515_INSTR_READ_RX1, frame);
    }

    return MCP2515_NO_MSG;
}

/* ── MCP2515_ClearInterrupts ─────────────────────────────────────────────── */
void MCP2515_ClearInterrupts(void)
{
    reg_write(MCP2515_REG_CANINTF, 0x00);
}

/* ── MCP2515_ApplyTiming ─────────────────────────────────────────────────── */
void MCP2515_ApplyTiming(uint8_t cnf1, uint8_t cnf2, uint8_t cnf3)
{
    reg_write(MCP2515_REG_CNF1, cnf1);
    reg_write(MCP2515_REG_CNF2, cnf2);
    reg_write(MCP2515_REG_CNF3, cnf3);
}

/* ── Phase 7: Bus health helpers ─────────────────────────────────────────── */

bool MCP2515_TxPending(void)
{
    return (reg_read(MCP2515_REG_TXB0CTRL) & 0x08) != 0;   /* bit3 = TXREQ */
}

void MCP2515_AbortTx(void)
{
    reg_bit_modify(MCP2515_REG_TXB0CTRL, 0x08, 0x00);
}

uint8_t MCP2515_ReadEflg(void)
{
    return reg_read(MCP2515_REG_EFLG);
}

uint8_t MCP2515_ReadTec(void)
{
    return reg_read(MCP2515_REG_TEC);
}

uint8_t MCP2515_ReadRec(void)
{
    return reg_read(MCP2515_REG_REC);
}

void MCP2515_ClearEflgBits(uint8_t bits)
{
    /* Only RX0OVR/RX1OVR bits are software-clearable via BIT-MODIFY */
    uint8_t mask = bits & (MCP2515_EFLG_RX0OVR | MCP2515_EFLG_RX1OVR);
    if (mask) {
        reg_bit_modify(MCP2515_REG_EFLG, mask, 0x00);
    }
}

uint8_t MCP2515_ReadRegister(uint8_t addr)
{
    return reg_read(addr);
}

/* ── Acceptance filter (lệnh 0x21 SET_FILTER) ────────────────────────────── */
/* Ghi 4 byte SIDH/SIDL/EID8/EID0 của 1 thanh ghi mask hoặc filter 11-bit.
 * SIDL bit3 = EXIDE = 0 → filter chỉ khớp frame chuẩn 11-bit.               */
static void write_std_id_reg(uint8_t base, uint16_t id11)
{
    reg_write(base,     (uint8_t)((id11 >> 3) & 0xFF));   /* SIDH = SID10..3  */
    reg_write(base + 1, (uint8_t)((id11 & 0x07) << 5));   /* SIDL = SID2..0   */
    reg_write(base + 2, 0x00);                            /* EID8             */
    reg_write(base + 3, 0x00);                            /* EID0             */
}

MCP2515_Status_t MCP2515_SetAcceptanceFilter(uint16_t id, uint16_t mask)
{
    id   &= 0x7FF;
    mask &= 0x7FF;

    /* Mask/filter chỉ ghi được ở CONFIG mode */
    if (MCP2515_SetMode(MCP2515_MODE_CONFIG) != MCP2515_OK) {
        return MCP2515_TIMEOUT;
    }

    if (mask == 0) {
        /* Tắt lọc: trả về đúng cấu hình của MCP2515_Init() */
        write_std_id_reg(MCP2515_REG_RXM0SIDH, 0x000);
        write_std_id_reg(MCP2515_REG_RXM1SIDH, 0x000);
        write_std_id_reg(MCP2515_REG_RXF0SIDH, 0x000);
        write_std_id_reg(MCP2515_REG_RXF1SIDH, 0x000);
        write_std_id_reg(MCP2515_REG_RXF2SIDH, 0x000);
        write_std_id_reg(MCP2515_REG_RXF3SIDH, 0x000);
        write_std_id_reg(MCP2515_REG_RXF4SIDH, 0x000);
        write_std_id_reg(MCP2515_REG_RXF5SIDH, 0x000);
        reg_write(MCP2515_REG_RXB0CTRL, MCP2515_RXB0CTRL_ACCEPT_ALL);
        reg_write(MCP2515_REG_RXB1CTRL, MCP2515_RXB1CTRL_ACCEPT_ALL);
    } else {
        /* RXB0 dùng RXM0 + RXF0/RXF1; RXB1 dùng RXM1 + RXF2..RXF5.
         * Đặt tất cả cùng 1 mask/filter để cả 2 buffer (kể cả khi tràn BUKT)
         * đều chỉ nhận dải mong muốn.                                       */
        write_std_id_reg(MCP2515_REG_RXM0SIDH, mask);
        write_std_id_reg(MCP2515_REG_RXM1SIDH, mask);
        write_std_id_reg(MCP2515_REG_RXF0SIDH, id);
        write_std_id_reg(MCP2515_REG_RXF1SIDH, id);
        write_std_id_reg(MCP2515_REG_RXF2SIDH, id);
        write_std_id_reg(MCP2515_REG_RXF3SIDH, id);
        write_std_id_reg(MCP2515_REG_RXF4SIDH, id);
        write_std_id_reg(MCP2515_REG_RXF5SIDH, id);
        reg_write(MCP2515_REG_RXB0CTRL, MCP2515_RXB0CTRL_FILTERED);
        reg_write(MCP2515_REG_RXB1CTRL, MCP2515_RXB1CTRL_FILTERED);
    }

    /* Bỏ các frame cũ (không khớp lọc) đang nằm trong RX buffer */
    reg_bit_modify(MCP2515_REG_CANINTF, MCP2515_INTF_RX0IF | MCP2515_INTF_RX1IF, 0x00);

    return MCP2515_SetMode(MCP2515_MODE_NORMAL);
}
