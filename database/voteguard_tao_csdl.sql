-- ============================================================================
-- VoteGuard - Hệ thống Bỏ phiếu Điện tử Ẩn danh
-- Tập tin 1/4: Script TẠO CSDL (DDL MySQL 8.0, InnoDB, utf8mb4_unicode_ci, 3NF)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS votegard_java
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE votegard_java;

-- ============================================================================
-- NHÓM 1: TÀI KHOẢN & PHÂN QUYỀN
-- ============================================================================

CREATE TABLE IF NOT EXISTS nguoi_dung (
    id_nguoi_dung   BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    ten_dang_nhap   VARCHAR(191) NOT NULL COMMENT 'Tên đăng nhập duy nhất (chuẩn hóa theo email)',
    email           VARCHAR(191) NOT NULL COMMENT 'Email đăng ký và đăng nhập',
    hash_mk         VARCHAR(255) NOT NULL COMMENT 'Chuỗi băm PBKDF2WithHmacSHA256 kèm salt',
    ten_ho_va_ten   VARCHAR(150) NOT NULL COMMENT 'Họ và tên người dùng',
    vai_tro         ENUM('VOTER', 'ADMIN', 'AUDITOR') NOT NULL DEFAULT 'VOTER',
    tt_hoat_dong    BOOLEAN NOT NULL DEFAULT TRUE COMMENT 'TRUE = hoạt động, FALSE = bị khóa',
    t_tao           DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    t_cap_nhat      DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_nguoi_dung_ten_dn UNIQUE (ten_dang_nhap),
    CONSTRAINT uq_nguoi_dung_email UNIQUE (email),
    INDEX idx_nguoi_dung_vai_tro_tt (vai_tro, tt_hoat_dong)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- NHÓM 2: CUỘC BẦU CỬ, DANH SÁCH CỬ TRI HỢP LỆ & ỨNG CỬ VIÊN
-- ============================================================================

CREATE TABLE IF NOT EXISTS cuoc_bau_cu (
    id_bau_cu           BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    ten_tieu_de         VARCHAR(255) NOT NULL,
    mo_ta               TEXT NULL,
    loai_id_yeu_cau     VARCHAR(32) NOT NULL DEFAULT 'CCCD' COMMENT 'CCCD, MSSV, EMPLOYEE_ID...',
    key_bau_cu          TEXT NOT NULL COMMENT 'Khóa bí mật riêng của kỳ (HMAC danh tính & dẫn xuất khóa)',
    key_cong_khai_ky_mu TEXT NOT NULL COMMENT 'Khóa công khai / tham số xác thực token ký mù',
    key_cong_khai_phieu TEXT NOT NULL COMMENT 'Khóa công khai mã hóa lá phiếu',
    sl_nguong_k         TINYINT UNSIGNED NOT NULL DEFAULT 3 COMMENT 'Ngưỡng mảnh Shamir tối thiểu (k >= 2)',
    sl_manh_n           TINYINT UNSIGNED NOT NULL DEFAULT 5 COMMENT 'Tổng số mảnh Shamir (n >= k)',
    t_bat_dau           DATETIME(6) NOT NULL,
    t_ket_thuc          DATETIME(6) NOT NULL,
    tt_bau_cu           ENUM('CREATED', 'OPEN', 'CLOSED', 'TALLIED') NOT NULL DEFAULT 'CREATED',
    id_nguoi_tao        BIGINT UNSIGNED NULL,
    t_tao               DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    t_cap_nhat          DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_bau_cu_nguoi_tao FOREIGN KEY (id_nguoi_tao)
        REFERENCES nguoi_dung(id_nguoi_dung) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT chk_bau_cu_nguong CHECK (sl_nguong_k >= 2 AND sl_manh_n >= sl_nguong_k),
    CONSTRAINT chk_bau_cu_thoi_gian CHECK (t_ket_thuc > t_bat_dau),
    INDEX idx_bau_cu_tt (tt_bau_cu),
    INDEX idx_bau_cu_thoi_gian (t_bat_dau, t_ket_thuc)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS dang_ky_cu_tri (
    id_dang_ky      BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_bau_cu       BIGINT UNSIGNED NOT NULL,
    id_nguoi_dung   BIGINT UNSIGNED NOT NULL,
    hash_danh_tinh  CHAR(64) NOT NULL COMMENT 'HMAC-SHA256(key_bau_cu, CCCD/ID) theo từng kỳ',
    tt_dang_ky      ENUM('UNCLAIMED', 'TOKEN_ISSUED', 'BALLOT_CAST') NOT NULL DEFAULT 'UNCLAIMED',
    t_nhan_token    DATETIME(6) NULL COMMENT 'Thời điểm xác thực ID và cấp token ẩn danh',
    t_nop_phieu     DATETIME(6) NULL COMMENT 'Mốc thời gian làm tròn khi hoàn tất bỏ phiếu',
    t_tao           DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    t_cap_nhat      DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_dk_bau_cu_nguoi_dung UNIQUE (id_bau_cu, id_nguoi_dung),
    CONSTRAINT uq_dk_bau_cu_hash_dt UNIQUE (id_bau_cu, hash_danh_tinh),
    CONSTRAINT fk_dk_bau_cu FOREIGN KEY (id_bau_cu)
        REFERENCES cuoc_bau_cu(id_bau_cu) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_dk_nguoi_dung FOREIGN KEY (id_nguoi_dung)
        REFERENCES nguoi_dung(id_nguoi_dung) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_dk_bau_cu_tt (id_bau_cu, tt_dang_ky)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ds_cu_tri_hop_le (
    id_ds_hop_le        BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_bau_cu           BIGINT UNSIGNED NOT NULL,
    hash_danh_tinh      CHAR(64) NOT NULL COMMENT 'HMAC-SHA256(key_bau_cu, CCCD/ID) hợp lệ',
    loai_nguon          ENUM('FILE_IMPORT', 'AUTHORITY_API') NOT NULL,
    ma_tham_chieu_nguon VARCHAR(191) NULL COMMENT 'Tên file tải lên hoặc mã API cơ quan',
    id_nguoi_nhap       BIGINT UNSIGNED NULL,
    t_tao               DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_ds_hop_le_bau_cu_hash UNIQUE (id_bau_cu, hash_danh_tinh),
    CONSTRAINT fk_ds_hop_le_bau_cu FOREIGN KEY (id_bau_cu)
        REFERENCES cuoc_bau_cu(id_bau_cu) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_ds_hop_le_nguoi_nhap FOREIGN KEY (id_nguoi_nhap)
        REFERENCES nguoi_dung(id_nguoi_dung) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX idx_ds_hop_le_bau_cu_nguon (id_bau_cu, loai_nguon)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ung_cu_vien (
    id_ung_cu_vien      BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_bau_cu           BIGINT UNSIGNED NOT NULL,
    ma_ung_cu_vien      VARCHAR(64) NOT NULL,
    ten_ho_va_ten       VARCHAR(150) NOT NULL,
    nhom_chuc_vu        VARCHAR(100) NULL,
    mo_ta_chuong_trinh  TEXT NULL,
    sl_thu_tu           INT NOT NULL DEFAULT 0,
    t_tao               DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_ucv_bau_cu_ma UNIQUE (id_bau_cu, ma_ung_cu_vien),
    CONSTRAINT fk_ucv_bau_cu FOREIGN KEY (id_bau_cu)
        REFERENCES cuoc_bau_cu(id_bau_cu) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_ucv_bau_cu_thu_tu (id_bau_cu, sl_thu_tu)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- NHÓM 3: PHIẾU BẦU ẨN DANH, CHỐNG PHÁT LẠI, KIỂM TOÁN & KẾT QUẢ
-- - ZERO FOREIGN KEY trỏ về nguoi_dung hoặc dang_ky_cu_tri
-- - Không lưu id_nguoi_dung, CCCD/ID gốc hay hash_danh_tinh
-- ============================================================================

CREATE TABLE IF NOT EXISTS phieu_bau_ma_hoa (
    id_phieu            BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_bau_cu           BIGINT UNSIGNED NOT NULL,
    token_an_danh       VARCHAR(255) NOT NULL COMMENT 'Token ẩn danh đã xác thực không gắn danh tính',
    nd_phieu_ma_hoa     LONGTEXT NOT NULL COMMENT 'Nội dung lá phiếu mã hóa AES-256-GCM',
    hash_bien_nhan      CHAR(64) NOT NULL COMMENT 'Biên nhận SHA-256 duy nhất',
    t_khoi_tron         DATETIME(6) NOT NULL COMMENT 'Mốc thời gian làm tròn theo khung 15 phút',
    t_tao               DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_phieu_token_an_danh UNIQUE (token_an_danh),
    CONSTRAINT uq_phieu_hash_bien_nhan UNIQUE (hash_bien_nhan),
    CONSTRAINT fk_phieu_bau_cu FOREIGN KEY (id_bau_cu)
        REFERENCES cuoc_bau_cu(id_bau_cu) ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_phieu_bau_cu_khoi (id_bau_cu, t_khoi_tron)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS token_da_dung (
    hash_token      CHAR(64) NOT NULL PRIMARY KEY COMMENT 'SHA-256(token_an_danh) chống phát lại',
    id_bau_cu       BIGINT UNSIGNED NOT NULL,
    t_khoi_su_dung  DATETIME(6) NOT NULL,
    t_tao           DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_token_da_dung_bau_cu FOREIGN KEY (id_bau_cu)
        REFERENCES cuoc_bau_cu(id_bau_cu) ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_token_da_dung_bau_cu_t (id_bau_cu, t_khoi_su_dung)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS nhat_ky_kiem_toan (
    id_nhat_ky      BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_bau_cu       BIGINT UNSIGNED NULL COMMENT 'NULL nếu là sự kiện quản trị toàn hệ thống',
    loai_su_kien    VARCHAR(64) NOT NULL,
    hash_du_lieu    CHAR(64) NOT NULL COMMENT 'SHA-256 của dữ liệu sự kiện (không chứa PII)',
    hash_truoc      CHAR(64) NOT NULL COMMENT 'hash_hien_tai của bản ghi liền trước',
    hash_hien_tai   CHAR(64) NOT NULL COMMENT 'SHA-256(hash_truoc|loai_su_kien|hash_du_lieu|t_tao_utc)',
    t_tao           DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_nk_hash_hien_tai UNIQUE (hash_hien_tai),
    CONSTRAINT fk_nk_bau_cu FOREIGN KEY (id_bau_cu)
        REFERENCES cuoc_bau_cu(id_bau_cu) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX idx_nk_bau_cu_t (id_bau_cu, t_tao),
    INDEX idx_nk_hash_truoc (hash_truoc),
    INDEX idx_nk_su_kien (loai_su_kien, t_tao)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ket_qua_kiem_phieu (
    id_ket_qua      BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_bau_cu       BIGINT UNSIGNED NOT NULL,
    id_ung_cu_vien  BIGINT UNSIGNED NOT NULL,
    sl_phieu_bau    BIGINT UNSIGNED NOT NULL DEFAULT 0,
    t_kiem_phieu    DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_kq_bau_cu_ucv UNIQUE (id_bau_cu, id_ung_cu_vien),
    CONSTRAINT fk_kq_bau_cu FOREIGN KEY (id_bau_cu)
        REFERENCES cuoc_bau_cu(id_bau_cu) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_kq_ung_cu_vien FOREIGN KEY (id_ung_cu_vien)
        REFERENCES ung_cu_vien(id_ung_cu_vien) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
