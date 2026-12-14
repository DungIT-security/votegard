-- ============================================================================
-- VoteGuard - Tập tin 3/4: Script XUẤT & KIỂM CHỨNG DỮ LIỆU (MySQL 8.0)
-- ============================================================================

USE votegard_java;

-- 1. Xuất tổng hợp trạng thái các cuộc bầu cử (không lộ PII)
SELECT
    bc.id_bau_cu,
    bc.ten_tieu_de,
    bc.loai_id_yeu_cau,
    bc.tt_bau_cu,
    bc.sl_nguong_k,
    bc.sl_manh_n,
    (SELECT COUNT(*) FROM ung_cu_vien u WHERE u.id_bau_cu = bc.id_bau_cu) AS sl_ung_cu_vien,
    (SELECT COUNT(*) FROM ds_cu_tri_hop_le w WHERE w.id_bau_cu = bc.id_bau_cu) AS sl_cu_tri_hop_le,
    (SELECT COUNT(*) FROM dang_ky_cu_tri d WHERE d.id_bau_cu = bc.id_bau_cu AND d.tt_dang_ky = 'TOKEN_ISSUED') AS sl_da_cap_token,
    (SELECT COUNT(*) FROM dang_ky_cu_tri d WHERE d.id_bau_cu = bc.id_bau_cu AND d.tt_dang_ky = 'BALLOT_CAST') AS sl_da_bo_phieu,
    (SELECT COUNT(*) FROM phieu_bau_ma_hoa p WHERE p.id_bau_cu = bc.id_bau_cu) AS sl_phieu_trong_hom
FROM cuoc_bau_cu bc
ORDER BY bc.id_bau_cu DESC;

-- 2. Xuất kết quả kiểm phiếu chính thức theo từng kỳ bầu cử
SELECT
    bc.id_bau_cu,
    bc.ten_tieu_de,
    ucv.ma_ung_cu_vien,
    ucv.ten_ho_va_ten,
    ucv.nhom_chuc_vu,
    kq.sl_phieu_bau,
    kq.t_kiem_phieu
FROM ket_qua_kiem_phieu kq
JOIN cuoc_bau_cu bc ON kq.id_bau_cu = bc.id_bau_cu
JOIN ung_cu_vien ucv ON kq.id_ung_cu_vien = ucv.id_ung_cu_vien
ORDER BY bc.id_bau_cu DESC, kq.sl_phieu_bau DESC, ucv.sl_thu_tu ASC;

-- 3. Xuất bảng biên nhận công khai phục vụ cử tri đối chiếu (không lộ lá phiếu hay danh tính)
SELECT
    id_bau_cu,
    hash_bien_nhan,
    t_khoi_tron
FROM phieu_bau_ma_hoa
ORDER BY id_bau_cu DESC, t_khoi_tron ASC, hash_bien_nhan ASC;

-- 4. Xuất chuỗi nhật ký kiểm toán phục vụ kiểm chứng bên ngoài
SELECT
    id_nhat_ky,
    id_bau_cu,
    loai_su_kien,
    hash_du_lieu,
    hash_truoc,
    hash_hien_tai,
    t_tao
FROM nhat_ky_kiem_toan
ORDER BY id_nhat_ky ASC;

-- 5. Kiểm chứng thiết kế ZERO FOREIGN KEY từ phieu_bau_ma_hoa và token_da_dung tới danh tính
SELECT
    TABLE_NAME,
    COLUMN_NAME,
    CONSTRAINT_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'votegard_java'
  AND TABLE_NAME IN ('phieu_bau_ma_hoa', 'token_da_dung')
  AND REFERENCED_TABLE_NAME IS NOT NULL;
