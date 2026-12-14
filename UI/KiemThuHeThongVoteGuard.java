package UI;

import baucu.DuLieuBauCu.UngCuVienDauVao;
import baucu.DuLieuBauCu.YeuCauTaoBauCu;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * <<UI / test>> Bộ kiểm thử tích hợp end-to-end toàn bộ luồng nghiệp vụ & bảo mật VoteGuard:
 * UC1 -> UC2 -> UC3A -> UC3B -> UC4A/B/C -> Chống phát lại / Chống bỏ phiếu lặp -> UC5A -> UC5B.
 */
public final class KiemThuHeThongVoteGuard {

    private KiemThuHeThongVoteGuard() {}

    public static void main(String[] ds_tham_so) {
        BoDichVuHeThong bo_dv = BoDichVuHeThong.khoiTaoCheDoDemoBoNho(true);

        // 1. UC1: Đăng nhập Admin, Auditor, Voter 1 & Đăng ký Voter 3 mới
        var ph_admin = bo_dv.dk_xac_thuc.xuLyDangNhap("admin@voteguard.vn", "Admin@123");
        xacNhan(ph_admin.thanh_cong(), "UC1: Đăng nhập Admin thất bại");
        long id_admin = ph_admin.du_lieu_tai_khoan().id_nguoi_dung();

        var ph_auditor = bo_dv.dk_xac_thuc.xuLyDangNhap("auditor@voteguard.vn", "Auditor@123");
        xacNhan(ph_auditor.thanh_cong(), "UC1: Đăng nhập Auditor thất bại");
        long id_auditor = ph_auditor.du_lieu_tai_khoan().id_nguoi_dung();

        var ph_voter1 = bo_dv.dk_xac_thuc.xuLyDangNhap("voter1@voteguard.vn", "Voter@123");
        xacNhan(ph_voter1.thanh_cong(), "UC1: Đăng nhập Voter 1 thất bại");
        long id_voter1 = ph_voter1.du_lieu_tai_khoan().id_nguoi_dung();

        var ph_voter3 = bo_dv.dk_xac_thuc.xuLyDangKy("voter3@voteguard.vn", "Voter@123", "Phạm Minh Tuấn");
        xacNhan(ph_voter3.thanh_cong(), "UC1: Đăng ký Voter 3 thất bại");
        long id_voter3 = ph_voter3.du_lieu_tai_khoan().id_nguoi_dung();

        // 2. UC2: Kiểm tra phân quyền + Chặn tự khóa Admin + Khóa/Mở tài khoản Voter 3
        var ph_chan_tu_khoa = bo_dv.dk_quan_tri.xuLyDoiTrangThaiHoatDong(id_admin, id_admin, false);
        xacNhan(!ph_chan_tu_khoa.thanh_cong() && ph_chan_tu_khoa.ma_trang_thai() == 409,
                "UC2: Phải chặn Admin tự khóa chính mình");

        var ph_khong_quyen = bo_dv.dk_quan_tri.xuLyLayDanhSach(id_voter1, null, null);
        xacNhan(!ph_khong_quyen.thanh_cong() && ph_khong_quyen.ma_trang_thai() == 403,
                "UC2: Voter không được phép xem danh sách người dùng");

        var ph_khoa_v3 = bo_dv.dk_quan_tri.xuLyDoiTrangThaiHoatDong(id_admin, id_voter3, false);
        xacNhan(ph_khoa_v3.thanh_cong(), "UC2: Khóa tài khoản Voter 3 thất bại");
        var ph_v3_dn_bi_khoa = bo_dv.dk_xac_thuc.xuLyDangNhap("voter3@voteguard.vn", "Voter@123");
        xacNhan(!ph_v3_dn_bi_khoa.thanh_cong() && ph_v3_dn_bi_khoa.ma_trang_thai() == 401,
                "UC1/UC2: Tài khoản bị khóa không được phép đăng nhập");
        bo_dv.dk_quan_tri.xuLyDoiTrangThaiHoatDong(id_admin, id_voter3, true);

        // 3. UC3A & UC3B: Tạo kỳ bầu cử mới, thêm ứng cử viên, nhập whitelist, mở kỳ
        var ph_tao_ky = bo_dv.dk_quan_ly_bau_cu.xuLyTaoBauCu(id_admin, new YeuCauTaoBauCu(
                "Bầu cử Kiểm thử Tích hợp",
                "Kiểm thử toàn bộ luồng bỏ phiếu ẩn danh",
                "MSSV",
                bo_dv.dv_mat_ma.taoKhoaCongKhaiMau("KYMU"),
                bo_dv.dv_mat_ma.taoKhoaCongKhaiMau("PHIEU"),
                2, 3,
                Instant.now().minus(1, ChronoUnit.MINUTES),
                Instant.now().plus(2, ChronoUnit.DAYS)
        ));
        xacNhan(ph_tao_ky.thanh_cong(), "UC3A: Tạo kỳ bầu cử thất bại");
        long id_ky = ph_tao_ky.du_lieu().id_bau_cu();

        var ph_ucv = bo_dv.dk_quan_ly_bau_cu.xuLyThemUngCuVien(id_admin, id_ky, List.of(
                new UngCuVienDauVao("A01", "Ứng viên Alpha", "Nhóm 1", "Chương trình A", 1),
                new UngCuVienDauVao("B02", "Ứng viên Beta", "Nhóm 1", "Chương trình B", 2)
        ));
        xacNhan(ph_ucv.thanh_cong() && ph_ucv.du_lieu().size() == 2, "UC3A: Thêm ứng cử viên thất bại");
        long id_ucv_alpha = ph_ucv.du_lieu().get(0).id_ung_cu_vien();
        long id_ucv_beta = ph_ucv.du_lieu().get(1).id_ung_cu_vien();

        var ph_wl = bo_dv.dk_danh_sach_hop_le.xuLyNhapDanhSachHopLe(
                id_admin, id_ky, "FILE_IMPORT", "sv_k2026.csv",
                List.of("SV2026001", "SV2026002", "SV2026001")
        );
        xacNhan(ph_wl.thanh_cong() && ph_wl.du_lieu().sl_doc_vao() == 2 && ph_wl.du_lieu().sl_them_moi() == 2,
                "UC3B: Nhập danh sách cử tri hợp lệ phải khử trùng chính xác");

        var ph_mo = bo_dv.dk_quan_ly_bau_cu.xuLyChuyenTrangThai(id_admin, id_ky, "OPEN");
        xacNhan(ph_mo.thanh_cong() && "OPEN".equals(ph_mo.du_lieu()), "UC3A: Mở kỳ bầu cử thất bại");

        // 4. UC4: Xác thực ID, chống giả mạo ID, cấp token, bỏ phiếu, chống phát lại & chống dùng chung ID
        var ph_id_sai = bo_dv.dk_bo_phieu.xuLyXacThucId(id_voter1, id_ky, "SV9999999");
        xacNhan(!ph_id_sai.thanh_cong() && ph_id_sai.ma_trang_thai() == 403, "UC4A: Phải từ chối ID ngoài whitelist");

        var ph_tok1 = bo_dv.dk_bo_phieu.xuLyXacThucId(id_voter1, id_ky, "SV2026001");
        xacNhan(ph_tok1.thanh_cong(), "UC4A: Cấp token ẩn danh cho Voter 1 thất bại");
        String tok1 = ph_tok1.du_lieu().token_an_danh();

        // Thử dùng cùng SV2026001 cho Voter 3 -> phải chặn!
        var ph_trung_id = bo_dv.dk_bo_phieu.xuLyXacThucId(id_voter3, id_ky, "SV2026001");
        xacNhan(!ph_trung_id.thanh_cong() && ph_trung_id.ma_trang_thai() == 409,
                "UC4A: Phải chặn 2 tài khoản dùng chung 1 MSSV/CCCD");

        var ph_vote1 = bo_dv.dk_bo_phieu.xuLyMaHoaVaNopPhieu(id_voter1, id_ky, tok1, id_ucv_alpha);
        xacNhan(ph_vote1.thanh_cong(), "UC4B: Nộp phiếu Voter 1 thất bại");
        String bien_nhan1 = ph_vote1.du_lieu().hash_bien_nhan();

        // Chống phát lại (replay attack) với chính tok1!
        var ph_replay = bo_dv.dk_bo_phieu.xuLyMaHoaVaNopPhieu(id_voter1, id_ky, tok1, id_ucv_beta);
        xacNhan(!ph_replay.thanh_cong(), "UC4B: Phải chặn phát lại cùng token ẩn danh");

        // Voter 3 dùng SV2026002 bỏ phiếu cho Beta
        var ph_tok3 = bo_dv.dk_bo_phieu.xuLyXacThucId(id_voter3, id_ky, "SV2026002");
        xacNhan(ph_tok3.thanh_cong(), "UC4A: Cấp token Voter 3 thất bại");
        var ph_vote3 = bo_dv.dk_bo_phieu.xuLyMaHoaVaNopPhieu(id_voter3, id_ky, ph_tok3.du_lieu().token_an_danh(), id_ucv_beta);
        xacNhan(ph_vote3.thanh_cong(), "UC4B: Nộp phiếu Voter 3 thất bại");

        // UC4C: Tra cứu biên nhận công khai
        var ph_bn = bo_dv.dk_bo_phieu.xuLyTraCuuBienNhan(bien_nhan1);
        xacNhan(ph_bn.thanh_cong() && ph_bn.du_lieu().ton_tai(), "UC4C: Tra cứu biên nhận hợp lệ thất bại");

        // 5. UC3A -> Đóng kỳ & UC5A Kiểm phiếu & UC5B Kiểm chứng chuỗi băm
        var ph_nhay_coc = bo_dv.dk_quan_ly_bau_cu.xuLyChuyenTrangThai(id_admin, id_ky, "TALLIED");
        xacNhan(!ph_nhay_coc.thanh_cong(), "UC3A: Không được phép nhảy trực tiếp sang TALLIED bỏ qua UC5A");

        var ph_dong = bo_dv.dk_quan_ly_bau_cu.xuLyChuyenTrangThai(id_admin, id_ky, "CLOSED");
        xacNhan(ph_dong.thanh_cong(), "UC3A: Đóng kỳ bầu cử thất bại");

        var ph_kiem_phieu = bo_dv.dk_kiem_phieu.xuLyKiemPhieu(id_auditor, id_ky);
        xacNhan(ph_kiem_phieu.thanh_cong(), "UC5A: Kiểm phiếu thất bại: " + ph_kiem_phieu.thong_bao());
        xacNhan(ph_kiem_phieu.du_lieu().sl_phieu_hop_le() == 2, "UC5A: Số phiếu hợp lệ phải bằng 2");

        var ph_chuoi = bo_dv.dk_kiem_toan.xuLyKiemChungChuoi();
        xacNhan(ph_chuoi.thanh_cong() && ph_chuoi.du_lieu().chuoi_hop_le(),
                "UC5B: Chuỗi băm nhật ký kiểm toán phải toàn vẹn");

        // Thử giả mạo bản ghi kiểm toán #1 và kiểm chứng lại -> phải phát hiện ngay!
        bo_dv.kho_bo_nho.giaMaoSuKienNhatKyDeKiemThu(1L, "TAMPERED_EVENT");
        var ph_chuoi_gia = bo_dv.dk_kiem_toan.xuLyKiemChungChuoi();
        xacNhan(!ph_chuoi_gia.thanh_cong() && !ph_chuoi_gia.du_lieu().chuoi_hop_le(),
                "UC5B: Phải phát hiện khi nhật ký kiểm toán bị chỉnh sửa trái phép");

        System.out.println("PASS ALL: Da kiem thu thanh cong toan bo 7 thu muc, UC1->UC5B, chong phat lai, Zero-FK va chuoi bam kiem toan!");
    }

    private static void xacNhan(boolean dieu_kien, String thong_bao_loi) {
        if (!dieu_kien) {
            throw new AssertionError("THAT BAI: " + thong_bao_loi);
        }
    }
}
