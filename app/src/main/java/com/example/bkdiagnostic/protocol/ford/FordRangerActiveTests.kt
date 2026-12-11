package com.example.bkdiagnostic.protocol.ford

import com.example.bkdiagnostic.protocol.ActiveTestCategory
import com.example.bkdiagnostic.protocol.ActiveTestCommand
import com.example.bkdiagnostic.protocol.ActiveTestRegistry

object FordRangerActiveTests {
    /** * Hàm hỗ trợ tạo mảng ByteArray 8 byte nhanh chóng.
     * Những byte không được truyền vào sẽ tự động mang giá trị 0x00.
     * Ví dụ: canData(0x01, 0x40) -> [0x01, 0x40, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00]
     */
    private fun canData(vararg bytes: Int): ByteArray {
        val arr = ByteArray(8)
        for (i in bytes.indices) {
            if (i < 8) arr[i] = bytes[i].toByte()
        }
        return arr
    }

    val COMMANDS = listOf(
        // WAKEUP TAPLO
        ActiveTestCommand(
            id = "wakeup_taplo",
            name = "Wakeup Taplo",
            description = "Bật/Tắt taplo",
            category = ActiveTestCategory.LIGHTING,
            requestCanId = 0x3B3,
            dataOn  = canData(0x44, 0x88, 0xC0, 0x0C, 0xE6, 0x00, 0x03, 0x3A),
            dataOff = canData(0x10, 0x88, 0x00, 0x00, 0xE6, 0x00, 0x03, 0x38),
            isToggle = true,
            indicatorKey = "Wakeup"
        ),

        // WARNING LAMPS
        ActiveTestCommand(
            id = "ESP_warning",
            name = "Đèn ESP",
            description = "Bật/Tắt đèn ESP",
            category = ActiveTestCategory.LIGHTING,
            requestCanId = 0x416,
            dataOn  = canData(0x40, 0x00, 0x02, 0x12, 0x00, 0x50, 0x00, 0x02),
            dataOff = canData(0x00, 0x00, 0x02, 0x12, 0x00, 0x00, 0x00, 0x02),
            isToggle = true,
            indicatorKey = "ESP"
        ),
        ActiveTestCommand(
            id = "ABS_warning",
            name = "Đèn ABS",
            description = "Bật/Tắt đèn ABS",
            category = ActiveTestCategory.LIGHTING,
            requestCanId = 0x416,
            dataOn  = canData(0x40, 0x00, 0x02, 0x12, 0x00, 0x00, 0x80, 0x02),
            dataOff = canData(0x00, 0x00, 0x02, 0x12, 0x00, 0x00, 0x00, 0x02),
            isToggle = true,
            indicatorKey = "ABS"
        ),
        ActiveTestCommand(
            id = "Traction_warning",
            name = "Đèn Cảnh báo chống trơn trượt",
            description = "Bật/Tắt đèn cảnh báo chống trơn trượt",
            category = ActiveTestCategory.LIGHTING,
            requestCanId = 0x416,
            dataOn  = canData(0x40, 0x00, 0x02, 0x12, 0x00, 0xE3, 0x00, 0x02),
            dataOff = canData(0x40, 0x00, 0x02, 0x12, 0x00, 0x00, 0x00, 0x02),
            isToggle = true,
            indicatorKey = "Traction"
        ),
        ActiveTestCommand(
            id = "MIL_warning",
            name = "Đèn Check engine",
            description = "Bật/Tắt đèn MIL",
            category = ActiveTestCategory.LIGHTING,
            requestCanId = 0x421,
            dataOn  = canData(0x0C, 0x4A, 0x06, 0x12, 0x00, 0x50, 0x00, 0x02),
            dataOff = canData(0x00, 0x4A, 0x06, 0x12, 0x00, 0x50, 0x00, 0x02),
            isToggle = true,
            indicatorKey = "MIL"
        ),
        ActiveTestCommand(
            id = "Airbag_warning",
            name = "Đèn Cảnh báo túi khí",
            description = "Bật/Tắt đèn cảnh báo túi khí",
            category = ActiveTestCategory.LIGHTING,
            requestCanId = 0x04C,
            dataOn  = canData(0x40, 0xAF, 0xFF, 0x12, 0x00, 0x50, 0x00, 0x02),
            dataOff = canData(0x00, 0xAF, 0xFF, 0x12, 0x00, 0x50, 0x00, 0x02),
            isToggle = true,
            indicatorKey = "Airbag"
        ),
        ActiveTestCommand(
            id = "ParkingBrake_warning",
            name = "Đèn Cảnh báo phanh tay",
            description = "Bật/Tắt đèn cảnh báo phanh tay",
            category = ActiveTestCategory.LIGHTING,
            requestCanId = 0x3C3,
            dataOn  = canData(0x4C, 0x48, 0x10, 0x01, 0x10, 0x00, 0x00, 0x02),
            dataOff = canData(0x4C, 0x48, 0x00, 0x01, 0x10, 0x00, 0x00, 0x02),
            isToggle = true,
            indicatorKey = "ParkingBrake"
        ),
        ActiveTestCommand(
            id = "TirePressure_warning",
            name = "Đèn Cảnh báo áp suất lốp",
            description = "Bật/Tắt đèn cảnh báo áp suất lốp",
            category = ActiveTestCategory.LIGHTING,
            requestCanId = 0x3B4,
            dataOn  = canData(0x88, 0x07, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00),
            dataOff = canData(0x00, 0x07, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00),
            isToggle = true,
            indicatorKey = "TirePressure"
        ),
        ActiveTestCommand(
            id = "FogLamp_warning",
            name = "Đèn sương mù",
            description = "Bật/Tắt đèn sương mù",
            category = ActiveTestCategory.LIGHTING,
            requestCanId = 0x3B3,
            dataOn  = canData(0x44, 0x88, 0xC0, 0x0C, 0xE6, 0x00, 0x00, 0x01),
            dataOff = canData(0x44, 0x88, 0xC0, 0x0C, 0xE3, 0x00, 0x00, 0x00),
            isToggle = true,
            indicatorKey = "FogLamp"
        ),

        // TÍN HIỆU ĐIỀU HƯỚNG & CHIẾU SÁNG
        ActiveTestCommand(
            id = "left_turn",
            name = "Đèn xi-nhan trái",
            description = "Kích hoạt xi-nhan trái",
            category = ActiveTestCategory.LIGHTING,
            requestCanId = 0x3B3,
            dataOn  = canData(0x44, 0x4A, 0x06, 0x12, 0x10, 0x50, 0x40, 0x02),
            dataOff = canData(0x44, 0x8C, 0x0C, 0xC0, 0x10, 0x50, 0x03, 0x00),
            isToggle = true,
            indicatorKey = "left_turn"
        ),
        ActiveTestCommand(
            id = "right_turn",
            name = "Đèn xi-nhan phải",
            description = "Kích hoạt xi-nhan phải",
            category = ActiveTestCategory.LIGHTING,
            requestCanId = 0x3B3,
            dataOn  = canData(0x44, 0x4A, 0x06, 0x12, 0x18, 0x50, 0x00, 0xC2),
            dataOff = canData(0x44, 0x8C, 0x0C, 0xC0, 0x10, 0x50, 0x03, 0x00),
            isToggle = true,
            indicatorKey = "right_turn"
        ),
        ActiveTestCommand(
            id = "hazard",
            name = "Đèn Cảnh báo nguy hiểm (Hazard)",
            description = "Bật tất cả xi-nhan đồng thời",
            category = ActiveTestCategory.LIGHTING,
            requestCanId = 0x3B3,
            dataOn  = canData(0x44, 0x88, 0xC0, 0x0C, 0x18, 0x50, 0x40, 0xC0),
            dataOff = canData(0x44, 0x88, 0x0C, 0xC0, 0x10, 0x50, 0x03, 0x00),
            isToggle = true,
            indicatorKey = "hazard"
        ),
        ActiveTestCommand(
            id = "LampOnLight",
            name = "Đèn định vị",
            description = "Bật đèn định vị ban ngày",
            category = ActiveTestCategory.LIGHTING,
            requestCanId = 0x3B3,
            dataOn  = canData(0x44, 0x88, 0xC0, 0x0C, 0x08, 0x50, 0x40, 0xC0),
            dataOff = canData(0x44, 0x88, 0x0C, 0xC0, 0x10, 0x50, 0x03, 0x00),
            isToggle = true,
            indicatorKey = "LampOnLight"
        ),
        ActiveTestCommand(
            id = "high_beam",
            name = "Đèn Pha (High Beam)",
            description = "Bật đèn chiếu xa",
            category = ActiveTestCategory.LIGHTING,
            requestCanId = 0x3C3,
            dataOn  = canData(0x01, 0x48, 0x10, 0x01, 0x10, 0x00, 0x00, 0x02),
            dataOff = canData(0x00, 0x48, 0x00, 0x01, 0x10, 0x00, 0x00, 0x02),
            isToggle = true,
            indicatorKey = "high_beam"
        ),

        // Horn
        ActiveTestCommand(
            id = "horn",
            name = "Còi (Horn)",
            description = "Bóp còi 1 giây",
            category = ActiveTestCategory.HORN,
            requestCanId = 0x00,
            dataOn  = canData(0x00, 0x00),
            dataOff = canData(0x00, 0x00),
            isToggle = false,
            pulseDurationMs = 2000L,
            indicatorKey = "horn"
        ),

        // Locks
        ActiveTestCommand(
            id = "door_lock",
            name = "Khóa cửa",
            description = "Gửi lệnh khóa tất cả cửa",
            category = ActiveTestCategory.LOCKS,
            requestCanId = 0x00,
            dataOn  = canData(0x00, 0x00),
            dataOff = canData(0x00, 0x00),
            isToggle = false,
            pulseDurationMs = 1000L,
            indicatorKey = "door_lock"
        ),
        ActiveTestCommand(
            id = "door_unlock",
            name = "Mở khóa cửa",
            description = "Gửi lệnh mở khóa tất cả cửa",
            category = ActiveTestCategory.LOCKS,
            requestCanId = 0x00,
            dataOn  = canData(0x00, 0x00, 0x00),
            dataOff = canData(0x00, 0x00),
            isToggle = false,
            pulseDurationMs = 1000L,
            indicatorKey = "door_lock"
        ),

        // Wiper
        ActiveTestCommand(
            id = "front_wiper",
            name = "Gạt mưa trước",
            description = "Kích hoạt gạt mưa trước 1 lần",
            category = ActiveTestCategory.WIPER,
            requestCanId = 0x00,
            dataOn  = canData(0x00, 0x00),
            dataOff = canData(0x00, 0x00),
            isToggle = false,
            pulseDurationMs = 3000L,
            indicatorKey = ""
        ),
        ActiveTestCommand(
            id = "rear_wiper",
            name = "Gạt mưa sau",
            description = "Kích hoạt gạt mưa sau",
            category = ActiveTestCategory.WIPER,
            requestCanId = 0x00,
            dataOn  = canData(0x00, 0x00),
            dataOff = canData(0x00, 0x00),
            isToggle = false,
            pulseDurationMs = 3000L,
            indicatorKey = ""
        ),

        // CLUSTER MESSAGES
        ActiveTestCommand(
            id = "blind_spot_fault",
            name = "Lỗi Hệ Thống Điểm Mù",
            description = "Hiển thị thông báo lỗi Blind Spot System Fault",
            category = ActiveTestCategory.OTHER,
            requestCanId = 0x4C1,
            dataOn  = canData(0x40, 0x05),
            dataOff = canData(0x00, 0x00),
            isToggle = true,
            indicatorKey = "bs_fault"
        ),
        ActiveTestCommand(
            id = "hill_descent_fault",
            name = "Lỗi Hỗ Trợ Đổ Đèo",
            description = "Hiển thị thông báo lỗi Hill Descent Control Fault",
            category = ActiveTestCategory.OTHER,
            requestCanId = 0x000,
            dataOn  = canData(0x00),
            dataOff = canData(0x00),
            isToggle = true,
            indicatorKey = "hdc_fault"
        ),
        ActiveTestCommand(
            id = "FrontDoor_warning",
            name = "Lỗi hai cửa trước mở",
            description = "Hiển thị thông báo lỗi Hai cửa trước mở",
            category = ActiveTestCategory.OTHER,
            requestCanId = 0x3B3,
            dataOn  = canData(0x44, 0x88, 0xC0, 0x0C, 0xE3, 0x00, 0x00, 0x39),
            dataOff = canData(0x44, 0x88, 0xC0, 0x0C, 0xE3, 0x00, 0x00, 0x00),
            isToggle = true,
            indicatorKey = "FrontDoor"
        ),
        ActiveTestCommand(
            id = "RearDoor_warning",
            name = "Lỗi hai cửa sau mở",
            description = "Hiển thị thông báo lỗi Hai cửa sau mở",
            category = ActiveTestCategory.OTHER,
            requestCanId = 0x3B3,
            dataOn  = canData(0x44, 0x88, 0xC0, 0x0C, 0xE6, 0x00, 0x03, 0x01),
            dataOff = canData(0x44, 0x88, 0xC0, 0x0C, 0xE6, 0x00, 0x00, 0x00),
            isToggle = true,
            indicatorKey = "RearDoor"
        ),
        ActiveTestCommand(
            id = "RearRightDoor_warning",
            name = "Lỗi cửa sau phải mở",
            description = "Hiển thị thông báo lỗi Cửa sau phải mở",
            category = ActiveTestCategory.OTHER,
            requestCanId = 0x3B3,
            dataOn  = canData(0x44, 0x88, 0xC0, 0x0C, 0xE6, 0x00, 0x02, 0x01),
            dataOff = canData(0x44, 0x88, 0xC0, 0x0C, 0xE6, 0x00, 0x00, 0x00),
            isToggle = true,
            indicatorKey = "RearRightDoor"
        ),
        ActiveTestCommand(
            id = "RearLeftDoor_warning",
            name = "Lỗi cửa sau trái mở",
            description = "Hiển thị thông báo lỗi Cửa sau trái mở",
            category = ActiveTestCategory.OTHER,
            requestCanId = 0x3B3,
            dataOn  = canData(0x44, 0x88, 0xC0, 0x0C, 0xE6, 0x00, 0x01, 0x01),
            dataOff = canData(0x44, 0x88, 0xC0, 0x0C, 0xE6, 0x00, 0x00, 0x00),
            isToggle = true,
            indicatorKey = "RearLeftDoor"
        ),
        ActiveTestCommand(
            id = "DriverDoor_warning",
            name = "Lỗi cửa tài mở",
            description = "Hiển thị thông báo lỗi Cửa tài mở",
            category = ActiveTestCategory.OTHER,
            requestCanId = 0x3B3,
            dataOn  = canData(0x44, 0x88, 0xC0, 0x0C, 0xE6, 0x00, 0x00, 0x31),
            dataOff = canData(0x44, 0x88, 0xC0, 0x0C, 0xE6, 0x00, 0x00, 0x00),
            isToggle = true,
            indicatorKey = "DriverDoor"
        ),
        ActiveTestCommand(
            id = "PassengerDoor_warning",
            name = "Lỗi cửa phụ mở",
            description = "Hiển thị thông báo lỗi Cửa phụ mở",
            category = ActiveTestCategory.OTHER,
            requestCanId = 0x3B3,
            dataOn  = canData(0x44, 0x88, 0xC0, 0x0C, 0xE6, 0x00, 0x00, 0x11),
            dataOff = canData(0x44, 0x88, 0xC0, 0x0C, 0xE6, 0x00, 0x00, 0x00),
            isToggle = true,
            indicatorKey = "PassengerDoor"
        ),
    )
    fun register() {
        ActiveTestRegistry.register("ford", "ranger", COMMANDS)
        ActiveTestRegistry.register("ford", "wildtrak", COMMANDS)
    }

    fun buildGearPayload(gear: String): ByteArray {
        val gearByte = when (gear) {
            "P" -> 0x00
            "R" -> 0x20
            "N" -> 0x40
            "D" -> 0x60
            "S" -> 0x80
            else -> 0x01
        }
        return canData(0x36, gearByte, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00)
    }
    fun buildSpeedometerPayload(targetSpeed: Int): ByteArray {
        // XX = (Speed * 100 - 255) / 256
        var xx = (targetSpeed * 100 - 255) / 256
        val hexString = "%02X".format(xx)
        println("Byte tốc độ gửi đi là: 0x$hexString")
        if (xx < 0) xx = 0
        if (xx > 255) xx = 255
        // Index 0..7 => [0, 1, 2, 3, 4, 5, XX, 7]
        return canData(0x00, 0x00, 0x00, 0x00, 0xF0, 0x00, xx, 0xFF)
    }
    fun buildNavPayload(direction: String): ByteArray {
        val btnByte = when (direction) {
            "DOWN"  -> 0x01 // Bit 0
            "LEFT"  -> 0x02 // Bit 1
            "RIGHT" -> 0x04 // Bit 2
            "UP"    -> 0x08 // Bit 3
            "OK"    -> 0x10 // Bit 4
            else    -> 0x00
        }
        return canData(btnByte, 0x00, btnByte, 0x00, 0x00, 0x00, 0x00, 0x00)
    }
    fun buildRpmPayload(rpm: Int): ByteArray {
        var value = rpm / 2
        if (value < 0) value = 0
        if (value > 65535) value = 65535
        // High Byte and Low Byte
        val msb = (value shr 8) and 0xFF
        val lsb = value and 0xFF
        return canData( 0x00, 0x00, 0x00, msb, lsb, 0x00, 0xFF, 0xFF)
    }
    fun buildTempPayload(tempPercent: Int): ByteArray {
        return canData(0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00)
    }
}