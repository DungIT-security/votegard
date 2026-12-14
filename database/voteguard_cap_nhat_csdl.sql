-- ============================================================================
-- VoteGuard - Tập tin 4/4: Script CẬP NHẬT & BẢO TRÌ CSDL AN TOÀN (MySQL 8.0)
-- Quy tắc bất biến:
--   - KHÔNG BAO GIỜ UPDATE/DELETE thủ công trên `phieu_bau_ma_hoa`, `token_da_dung`, `nhat_ky_kiem_toan`
--     để đảm bảo tính bất biến và toàn vẹn chuỗi băm kiểm toán.
-- ============================================================================

USE votegard_java;

-- 1. Tự động đóng các cuộc bầu cử đã quá thời hạn t_ket_thuc mà vẫn đang OPEN
UPDATE cuoc_bau_cu
SET tt_bau_cu = 'CLOSED'
WHERE tt_bau_cu = 'OPEN'
  AND t_ket_thuc <= UTC_TIMESTAMP(6);

-- 2. Gia hạn thời gian kết thúc cho cuộc bầu cử đang CREATED hoặc OPEN (ví dụ id_bau_cu = 1)
-- UPDATE cuoc_bau_cu
-- SET t_ket_thuc = DATE_ADD(t_ket_thuc, INTERVAL 2 DAY)
-- WHERE id_bau_cu = 1 AND tt_bau_cu IN ('CREATED', 'OPEN');

-- 3. Mở khóa / khóa tài khoản không phải ADMIN cuối cùng
-- UPDATE nguoi_dung
-- SET tt_hoat_dong = TRUE
-- WHERE email = 'voter1@voteguard.vn';

-- 4. Kiểm tra các bản ghi đăng ký bị kẹt ở TOKEN_ISSUED sau khi kỳ bầu cử đã CLOSED/TALLIED
SELECT
    id_bau_cu,
    tt_dang_ky,
    COUNT(*) AS so_luong
FROM dang_ky_cu_tri
GROUP BY id_bau_cu, tt_dang_ky
ORDER BY id_bau_cu DESC, tt_dang_ky;
