package UI;

import account.BoKiemTraQuyen;
import account.DichVuQuanTriNguoiDung;
import account.DichVuXacThuc;
import account.DieuKhienQuanTriNguoiDung;
import account.DieuKhienXacThuc;
import baucu.BoGiaiMaPhieuMacDinh;
import baucu.DichVuBoPhieuAnDanh;
import baucu.DichVuDanhSachHopLe;
import baucu.DichVuKiemPhieu;
import baucu.DichVuKiemToan;
import baucu.DichVuQuanLyBauCu;
import baucu.DieuKhienBoPhieuAnDanh;
import baucu.DieuKhienDanhSachHopLe;
import baucu.DieuKhienKiemPhieu;
import baucu.DieuKhienKiemToan;
import baucu.DieuKhienQuanLyBauCu;
import baucu.DuLieuBauCu.UngCuVienDauVao;
import baucu.DuLieuBauCu.YeuCauTaoBauCu;
import database.BoQuanLyGiaoDich;
import database.BoQuanLyGiaoDichJdbc;
import database.CauHinhCSDL;
import database.NguonDuLieuJdbc;
import database.bonho.*;
import database.entity.NguoiDung;
import database.jdbc.*;
import database.repo.*;
import security.BoGhiNhatKyKiemToan;
import security.DichVuMatMaBauCu;

import java.sql.Connection;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * <<UI / wiring>> Khởi tạo toàn bộ đồ thị phụ thuộc của VoteGuard
 * (hỗ trợ cả chế độ MySQL 8.0 JDBC thật và chế độ Demo Bộ nhớ).
 */
public final class BoDichVuHeThong {

    public final boolean che_do_mysql_that;
    public final String mo_ta_ket_noi;
    public final KhoDuLieuBoNho kho_bo_nho;

    public final DichVuMatMaBauCu dv_mat_ma;
    public final BoGhiNhatKyKiemToan bo_nhat_ky;
    public final BoKiemTraQuyen bo_kiem_tra_quyen;

    public final DichVuXacThuc dv_xac_thuc;
    public final DieuKhienXacThuc dk_xac_thuc;

    public final DichVuQuanTriNguoiDung dv_quan_tri;
    public final DieuKhienQuanTriNguoiDung dk_quan_tri;

    public final DichVuQuanLyBauCu dv_quan_ly_bau_cu;
    public final DieuKhienQuanLyBauCu dk_quan_ly_bau_cu;

    public final DichVuDanhSachHopLe dv_danh_sach_hop_le;
    public final DieuKhienDanhSachHopLe dk_danh_sach_hop_le;

    public final DichVuBoPhieuAnDanh dv_bo_phieu;
    public final DieuKhienBoPhieuAnDanh dk_bo_phieu;

    public final DichVuKiemPhieu dv_kiem_phieu;
    public final DieuKhienKiemPhieu dk_kiem_phieu;

    public final DichVuKiemToan dv_kiem_toan;
    public final DieuKhienKiemToan dk_kiem_toan;

    private BoDichVuHeThong(
            boolean che_do_mysql_that,
            String mo_ta_ket_noi,
            KhoDuLieuBoNho kho_bo_nho,
            BoQuanLyGiaoDich ql_giao_dich,
            NguoiDungRepo repo_nguoi_dung,
            CuocBauCuRepo repo_bau_cu,
            UngCuVienRepo repo_ung_cu_vien,
            DsCuTriHopLeRepo repo_ds_hop_le,
            DangKyCuTriRepo repo_dang_ky,
            PhieuBauMaHoaRepo repo_phieu,
            TokenDaDungRepo repo_token_da_dung,
            NhatKyKiemToanRepo repo_nhat_ky,
            KetQuaKiemPhieuRepo repo_ket_qua
    ) {
        this.che_do_mysql_that = che_do_mysql_that;
        this.mo_ta_ket_noi = mo_ta_ket_noi;
        this.kho_bo_nho = kho_bo_nho;

        this.dv_mat_ma = new DichVuMatMaBauCu();
        this.bo_nhat_ky = new BoGhiNhatKyKiemToan(repo_nhat_ky, dv_mat_ma);
        this.bo_kiem_tra_quyen = new BoKiemTraQuyen(repo_nguoi_dung);

        this.dv_xac_thuc = new DichVuXacThuc(ql_giao_dich, repo_nguoi_dung, dv_mat_ma, bo_nhat_ky);
        this.dk_xac_thuc = new DieuKhienXacThuc(dv_xac_thuc);

        this.dv_quan_tri = new DichVuQuanTriNguoiDung(ql_giao_dich, repo_nguoi_dung, bo_kiem_tra_quyen, bo_nhat_ky);
        this.dk_quan_tri = new DieuKhienQuanTriNguoiDung(dv_quan_tri);

        this.dv_quan_ly_bau_cu = new DichVuQuanLyBauCu(
                ql_giao_dich, repo_bau_cu, repo_ung_cu_vien, repo_ds_hop_le,
                repo_dang_ky, repo_phieu, bo_kiem_tra_quyen, dv_mat_ma, bo_nhat_ky
        );
        this.dk_quan_ly_bau_cu = new DieuKhienQuanLyBauCu(dv_quan_ly_bau_cu);

        this.dv_danh_sach_hop_le = new DichVuDanhSachHopLe(
                ql_giao_dich, repo_bau_cu, repo_ds_hop_le, bo_kiem_tra_quyen, dv_mat_ma, bo_nhat_ky
        );
        this.dk_danh_sach_hop_le = new DieuKhienDanhSachHopLe(dv_danh_sach_hop_le);

        this.dv_bo_phieu = new DichVuBoPhieuAnDanh(
                ql_giao_dich, repo_bau_cu, repo_ds_hop_le, repo_dang_ky,
                repo_ung_cu_vien, repo_phieu, repo_token_da_dung,
                bo_kiem_tra_quyen, dv_mat_ma, bo_nhat_ky
        );
        this.dk_bo_phieu = new DieuKhienBoPhieuAnDanh(dv_bo_phieu);

        this.dv_kiem_phieu = new DichVuKiemPhieu(
                ql_giao_dich, repo_bau_cu, repo_ung_cu_vien, repo_phieu,
                repo_token_da_dung, repo_ket_qua, bo_kiem_tra_quyen,
                dv_mat_ma, bo_nhat_ky, new BoGiaiMaPhieuMacDinh(dv_mat_ma)
        );
        this.dk_kiem_phieu = new DieuKhienKiemPhieu(dv_kiem_phieu);

        this.dv_kiem_toan = new DichVuKiemToan(ql_giao_dich, repo_nhat_ky, bo_kiem_tra_quyen, bo_nhat_ky);
        this.dk_kiem_toan = new DieuKhienKiemToan(dv_kiem_toan);
    }

    public static BoDichVuHeThong khoiTaoTuDong() {
        if (NguonDuLieuJdbc.kiemTraSanSangDriverMySQL()) {
            CauHinhCSDL cau_hinh = CauHinhCSDL.macDinh();
            NguonDuLieuJdbc nguon_dl = new NguonDuLieuJdbc(cau_hinh);
            try (Connection conn_thu = nguon_dl.getConnection()) {
                if (conn_thu.isValid(2)) {
                    return new BoDichVuHeThong(
                            true,
                            "MySQL 8.0 JDBC (" + cau_hinh.url_jdbc() + ")",
                            null,
                            new BoQuanLyGiaoDichJdbc(nguon_dl),
                            new NguoiDungJdbc(),
                            new CuocBauCuJdbc(),
                            new UngCuVienJdbc(),
                            new DsCuTriHopLeJdbc(),
                            new DangKyCuTriJdbc(),
                            new PhieuBauMaHoaJdbc(),
                            new TokenDaDungJdbc(),
                            new NhatKyKiemToanJdbc(),
                            new KetQuaKiemPhieuJdbc()
                    );
                }
            } catch (Exception ignored) {
                // Tự động chuyển sang chế độ Demo Bộ nhớ nếu MySQL chưa chạy
            }
        }
        return khoiTaoCheDoDemoBoNho(true);
    }

    public static BoDichVuHeThong khoiTaoCheDoDemoBoNho(boolean nap_du_lieu_mau) {
        KhoDuLieuBoNho kho = new KhoDuLieuBoNho();
        NguoiDungRepo repo_nd = new NguoiDungBoNho(kho);
        BoDichVuHeThong bo_dv = new BoDichVuHeThong(
                false,
                "Demo Bộ nhớ cục bộ (mô phỏng đầy đủ giao dịch & ràng buộc 3NF)",
                kho,
                kho,
                repo_nd,
                new CuocBauCuBoNho(kho),
                new UngCuVienBoNho(kho),
                new DsCuTriHopLeBoNho(kho),
                new DangKyCuTriBoNho(kho),
                new PhieuBauMaHoaBoNho(kho),
                new TokenDaDungBoNho(kho),
                new NhatKyKiemToanBoNho(kho),
                new KetQuaKiemPhieuBoNho(kho)
        );
        if (nap_du_lieu_mau) {
            napDuLieuMauBoNho(bo_dv, kho, repo_nd);
        }
        return bo_dv;
    }

    private static void napDuLieuMauBoNho(BoDichVuHeThong bo_dv, KhoDuLieuBoNho kho, NguoiDungRepo repo_nd) {
        NguoiDung admin = kho.thucThiTrongGiaoDich(phien_gd -> {
            NguoiDung nd_admin = repo_nd.themMoi(
                    phien_gd, "admin@voteguard.vn", "admin@voteguard.vn",
                    bo_dv.dv_mat_ma.bamMatKhau("Admin@123".toCharArray()),
                    "Quản trị viên Hệ thống", "ADMIN", true
            );
            bo_dv.bo_nhat_ky.ghiSuKien(phien_gd, null, "SYSTEM_INIT", "admin=" + nd_admin.id_nguoi_dung());

            NguoiDung nd_auditor = repo_nd.themMoi(
                    phien_gd, "auditor@voteguard.vn", "auditor@voteguard.vn",
                    bo_dv.dv_mat_ma.bamMatKhau("Auditor@123".toCharArray()),
                    "Kiểm toán viên Độc lập", "AUDITOR", true
            );
            bo_dv.bo_nhat_ky.ghiSuKien(phien_gd, null, "USER_ROLE_SEEDED", "target=" + nd_auditor.id_nguoi_dung() + "|vai_tro=AUDITOR");
            return nd_admin;
        });

        bo_dv.dv_xac_thuc.dangKy("voter1@voteguard.vn", "Voter@123".toCharArray(), "Nguyễn Văn An");
        bo_dv.dv_xac_thuc.dangKy("voter2@voteguard.vn", "Voter@123".toCharArray(), "Trần Thị Bình");

        Instant t_bat_dau = Instant.now().minus(1, ChronoUnit.HOURS);
        Instant t_ket_thuc = Instant.now().plus(7, ChronoUnit.DAYS);

        var ky_1 = bo_dv.dv_quan_ly_bau_cu.taoCuocBauCu(admin.id_nguoi_dung(), new YeuCauTaoBauCu(
                "Bầu cử Ban Chấp hành Hội đồng Sinh viên 2026",
                "Kỳ bầu cử áp dụng xác thực CCCD theo khóa riêng kỳ và bỏ phiếu ẩn danh AES-256-GCM.",
                "CCCD",
                bo_dv.dv_mat_ma.taoKhoaCongKhaiMau("KYMU"),
                bo_dv.dv_mat_ma.taoKhoaCongKhaiMau("PHIEU"),
                3, 5, t_bat_dau, t_ket_thuc
        ));

        bo_dv.dv_quan_ly_bau_cu.themDanhSachUngCuVien(admin.id_nguoi_dung(), ky_1.id_bau_cu(), List.of(
                new UngCuVienDauVao("UCV01", "Lê Minh Khôi", "Chủ tịch Hội đồng", "Chuyển đổi số & minh bạch tài chính", 1),
                new UngCuVienDauVao("UCV02", "Phạm Ngọc Mai", "Chủ tịch Hội đồng", "Mở rộng quỹ học bổng nghiên cứu", 2),
                new UngCuVienDauVao("UCV03", "Hoàng Đức Thịnh", "Chủ tịch Hội đồng", "Không gian tự học 24/7 cho sinh viên", 3)
        ));

        bo_dv.dv_danh_sach_hop_le.nhapDanhSachCuTriHopLe(
                admin.id_nguoi_dung(),
                ky_1.id_bau_cu(),
                "AUTHORITY_API",
                "API_CONG_DAN_2026",
                List.of("079200001001", "079200001002", "079200001003")
        );
        bo_dv.dv_quan_ly_bau_cu.capNhatTrangThaiBauCu(admin.id_nguoi_dung(), ky_1.id_bau_cu(), "OPEN");
    }
}
