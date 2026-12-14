-- ============================================================================
-- VoteGuard - Tập tin 2/4: Script NHẬP DỮ LIỆU MẪU (MySQL 8.0)
-- Mật khẩu tài khoản mẫu:
--   admin@voteguard.vn   / Admin@123
--   auditor@voteguard.vn / Auditor@123
--   voter1@voteguard.vn  / Voter@123 (CCCD mẫu hợp lệ: 079200001001)
--   voter2@voteguard.vn  / Voter@123 (CCCD mẫu hợp lệ: 079200001002)
-- ============================================================================

USE votegard_java;

INSERT IGNORE INTO nguoi_dung (id_nguoi_dung, ten_dang_nhap, email, hash_mk, ten_ho_va_ten, vai_tro, tt_hoat_dong)
VALUES
    (1, 'admin@voteguard.vn', 'admin@voteguard.vn',
     'pbkdf2$120000$Vm90ZUd1YXJkU2FsdDAwMQ==$5tF+sctICeJpq8/aV7J/gPq0Fc8vYWpxxFfHrnRilVY=',
     'Quản trị viên Hệ thống', 'ADMIN', TRUE),
    (2, 'auditor@voteguard.vn', 'auditor@voteguard.vn',
     'pbkdf2$120000$Vm90ZUd1YXJkU2FsdDAwMg==$17dJjLz9VYBFqniXo6Mz6fTDZUTPPfI1sOBK1bkgCxM=',
     'Kiểm toán viên Độc lập', 'AUDITOR', TRUE),
    (3, 'voter1@voteguard.vn', 'voter1@voteguard.vn',
     'pbkdf2$120000$Vm90ZUd1YXJkU2FsdDAwMw==$1sTwf+z7zuwHPHNTmsurxyVHwdqlY4oSLTEk5/SpUCk=',
     'Nguyễn Văn An', 'VOTER', TRUE),
    (4, 'voter2@voteguard.vn', 'voter2@voteguard.vn',
     'pbkdf2$120000$Vm90ZUd1YXJkU2FsdDAwMw==$1sTwf+z7zuwHPHNTmsurxyVHwdqlY4oSLTEk5/SpUCk=',
     'Trần Thị Bình', 'VOTER', TRUE);

INSERT IGNORE INTO cuoc_bau_cu (
    id_bau_cu, ten_tieu_de, mo_ta, loai_id_yeu_cau,
    key_bau_cu, key_cong_khai_ky_mu, key_cong_khai_phieu,
    sl_nguong_k, sl_manh_n, t_bat_dau, t_ket_thuc, tt_bau_cu, id_nguoi_tao
) VALUES (
    1,
    'Bầu cử Ban Chấp hành Hội đồng Sinh viên 2026',
    'Cuộc bầu cử điện tử ẩn danh áp dụng băm định danh theo kỳ và tách danh tính khỏi lá phiếu.',
    'CCCD',
    'Vm90ZUd1YXJkRGVtb0VsZWN0aW9uS2V5XzMyQnl0ZXM=',
    'BLIND_PUB_KY1_DEMO_2026',
    'BALLOT_PUB_KY1_DEMO_2026',
    3,
    5,
    UTC_TIMESTAMP(6),
    DATE_ADD(UTC_TIMESTAMP(6), INTERVAL 7 DAY),
    'OPEN',
    1
);

INSERT IGNORE INTO ung_cu_vien (id_ung_cu_vien, id_bau_cu, ma_ung_cu_vien, ten_ho_va_ten, nhom_chuc_vu, mo_ta_chuong_trinh, sl_thu_tu)
VALUES
    (1, 1, 'UCV01', 'Lê Minh Khôi', 'Chủ tịch Hội đồng', 'Đẩy mạnh chuyển đổi số và minh bạch tài chính hoạt động sinh viên.', 1),
    (2, 1, 'UCV02', 'Phạm Ngọc Mai', 'Chủ tịch Hội đồng', 'Mở rộng quỹ học bổng nghiên cứu khoa học và kết nối doanh nghiệp.', 2),
    (3, 1, 'UCV03', 'Hoàng Đức Thịnh', 'Chủ tịch Hội đồng', 'Nâng cấp không gian tự học 24/7 và câu lạc bộ học thuật.', 3);

-- Hash của 079200001001, 079200001002, 079200001003 theo key_bau_cu của kỳ 1
INSERT IGNORE INTO ds_cu_tri_hop_le (id_bau_cu, hash_danh_tinh, loai_nguon, ma_tham_chieu_nguon, id_nguoi_nhap)
VALUES
    (1, '1fe5be6ab0fa52136a6eeb7c1c162c046f18d1f28c17d9db71f50de3f4d5ff0d', 'AUTHORITY_API', 'API_CONG_DAN_2026', 1),
    (1, '4408a72f219d6951293266c6b5c81d52f61aba933a6c2aae8b9d79c139b5024d', 'AUTHORITY_API', 'API_CONG_DAN_2026', 1),
    (1, '61d2ad3e6d69118123d75dbd514cb9a6fb2b36922af1679b08374bae85b59b6a', 'FILE_IMPORT', 'ds_cu_tri_mau.csv', 1);
