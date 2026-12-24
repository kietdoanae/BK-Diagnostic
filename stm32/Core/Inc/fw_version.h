/**
 * @file    fw_version.h
 * @brief   Số phiên bản firmware hộp VCI. Lịch sử từng bản: stm32/VERSIONS.md
 *
 * Quy ước MAJOR.MINOR.PATCH:
 *   MAJOR  đổi khi giao thức UART với ứng dụng không còn tương thích
 *   MINOR  đổi khi thêm lệnh hoặc thêm mã lỗi
 *   PATCH  đổi khi chỉ sửa lỗi, giao thức giữ nguyên
 * Mỗi lần nạp bản mới: tăng số ở đây, thêm một dòng vào VERSIONS.md,
 * lưu tệp .bin kèm số phiên bản trong tên.
 */
#ifndef FW_VERSION_H
#define FW_VERSION_H

#define FW_VERSION_MAJOR  1
#define FW_VERSION_MINOR  2
#define FW_VERSION_PATCH  1
#define FW_VERSION_STR    "1.2.1"
#define FW_BUILD_DATE     "2026-12-24"

#endif /* FW_VERSION_H */
