create database module_payment3;

use module_payment3;

-- Bảng 1: don_hang
-- Lưu trữ thông tin và trạng thái chung của mỗi đơn hàng.
CREATE TABLE don_hang (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tong_tien DECIMAL(10, 2) NOT NULL,
    trang_thai_don_hang VARCHAR(50), 
    ngay_tao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    da_thanh_toan DECIMAL(10, 2) DEFAULT 0.00,
    danh_sach_san_pham TEXT
);

-- Bảng 2: thanh_toan
-- Ghi lại chi tiết của mỗi giao dịch thanh toán cho một đơn hàng.
CREATE TABLE thanh_toan (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    id_don_hang BIGINT NOT NULL,
    phuong_thuc VARCHAR(50), 
    trang_thai_thanh_toan VARCHAR(50), 
    ngay_thanh_toan TIMESTAMP,

    -- Tạo khóa ngoại để liên kết bảng thanh_toan với bảng don_hang
    FOREIGN KEY (id_don_hang) REFERENCES don_hang(id)
);