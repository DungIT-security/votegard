package account;

import database.BoQuanLyGiaoDich;
import database.entity.NguoiDung;
import database.repo.NguoiDungRepo;
import security.BoGhiNhatKyKiemToan;

import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * <<control>> Xử lý UC2: Quản trị tài khoản và phân quyền của ADMIN trên bảng `nguoi_dung`.
 */
public class DichVuQuanTriNguoiDung {

    private static final Set<String> TAP_VAI_TRO_HOP_LE = Set.of("VOTER", "ADMIN", "AUDITOR");

    private final BoQuanLyGiaoDich ql_giao_dich;
    private final NguoiDungRepo repo_nguoi_dung;
    private final BoKiemTraQuyen bo_kiem_tra_quyen;
    private final BoGhiNhatKyKiemToan bo_nhat_ky;

    public record ThongTinQuyenNguoiDung(
            ThongTinTaiKhoan tai_khoan,
            Set<QuyenHeThong> ds_quyen
    ) {}

    public DichVuQuanTriNguoiDung(
            BoQuanLyGiaoDich ql_giao_dich,
            NguoiDungRepo repo_nguoi_dung,
            BoKiemTraQuyen bo_kiem_tra_quyen,
            BoGhiNhatKyKiemToan bo_nhat_ky
    ) {
        this.ql_giao_dich = Objects.requireNonNull(ql_giao_dich, "ql_giao_dich không được null");
        this.repo_nguoi_dung = Objects.requireNonNull(repo_nguoi_dung, "repo_nguoi_dung không được null");
        this.bo_kiem_tra_quyen = Objects.requireNonNull(bo_kiem_tra_quyen, "bo_kiem_tra_quyen không được null");
        this.bo_nhat_ky = Objects.requireNonNull(bo_nhat_ky, "bo_nhat_ky không được null");
    }

    public List<ThongTinQuyenNguoiDung> layDanhSachNguoiDung(
            long id_admin_thuc_hien,
            String loc_vai_tro,
            Boolean loc_tt_hoat_dong
    ) {
        String vai_tro_loc = (loc_vai_tro != null && !loc_vai_tro.isBlank()) ? chuanHoaVaiTro(loc_vai_tro) : null;
        return ql_giao_dich.thucThiChiDoc(phien_gd -> {
            bo_kiem_tra_quyen.kiemTraQuyen(phien_gd, id_admin_thuc_hien, QuyenHeThong.XEM_DANH_SACH_NGUOI_DUNG);
            return repo_nguoi_dung.timDanhSach(phien_gd, vai_tro_loc, loc_tt_hoat_dong).stream()
                    .map(this::anhXaQuyen)
                    .toList();
        });
    }

    public ThongTinQuyenNguoiDung capNhatVaiTro(
            long id_admin_thuc_hien,
            long id_nguoi_dung_muc_tieu,
            String vai_tro_moi_raw
    ) {
        String vai_tro_moi = chuanHoaVaiTro(vai_tro_moi_raw);

        return ql_giao_dich.thucThiTrongGiaoDich(phien_gd -> {
            bo_kiem_tra_quyen.kiemTraQuyen(phien_gd, id_admin_thuc_hien, QuyenHeThong.CAP_NHAT_VAI_TRO);

            NguoiDung muc_tieu = repo_nguoi_dung.khoaVaTimTheoId(phien_gd, id_nguoi_dung_muc_tieu)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản mục tiêu với id=" + id_nguoi_dung_muc_tieu));

            if (muc_tieu.vai_tro().equals(vai_tro_moi)) {
                return anhXaQuyen(muc_tieu);
            }

            if (id_admin_thuc_hien == id_nguoi_dung_muc_tieu && !"ADMIN".equals(vai_tro_moi)) {
                throw new IllegalStateException("Admin không thể tự hạ vai trò của chính mình");
            }

            if ("ADMIN".equals(muc_tieu.vai_tro()) && muc_tieu.tt_hoat_dong() && !"ADMIN".equals(vai_tro_moi)) {
                if (repo_nguoi_dung.demAdminHoatDongKhacKhoaHang(phien_gd, id_nguoi_dung_muc_tieu) == 0) {
                    throw new IllegalStateException("Không thể hạ quyền Admin cuối cùng đang hoạt động");
                }
            }

            repo_nguoi_dung.capNhatVaiTro(phien_gd, id_nguoi_dung_muc_tieu, vai_tro_moi);
            bo_nhat_ky.ghiSuKien(
                    phien_gd,
                    null,
                    "USER_ROLE_UPDATED",
                    "admin=" + id_admin_thuc_hien + "|target=" + id_nguoi_dung_muc_tieu
                            + "|oldRole=" + muc_tieu.vai_tro() + "|newRole=" + vai_tro_moi
            );

            ThongTinTaiKhoan tk_sau = new ThongTinTaiKhoan(
                    muc_tieu.id_nguoi_dung(),
                    muc_tieu.ten_dang_nhap(),
                    muc_tieu.email(),
                    muc_tieu.ten_ho_va_ten(),
                    vai_tro_moi,
                    muc_tieu.tt_hoat_dong()
            );
            return new ThongTinQuyenNguoiDung(tk_sau, BoPhanQuyenVaiTro.layTapQuyen(vai_tro_moi));
        });
    }

    public ThongTinQuyenNguoiDung capNhatTrangThaiHoatDong(
            long id_admin_thuc_hien,
            long id_nguoi_dung_muc_tieu,
            boolean tt_hoat_dong_moi
    ) {
        return ql_giao_dich.thucThiTrongGiaoDich(phien_gd -> {
            bo_kiem_tra_quyen.kiemTraQuyen(phien_gd, id_admin_thuc_hien, QuyenHeThong.CAP_NHAT_TRANG_THAI_HOAT_DONG);

            NguoiDung muc_tieu = repo_nguoi_dung.khoaVaTimTheoId(phien_gd, id_nguoi_dung_muc_tieu)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản mục tiêu với id=" + id_nguoi_dung_muc_tieu));

            if (muc_tieu.tt_hoat_dong() == tt_hoat_dong_moi) {
                return anhXaQuyen(muc_tieu);
            }

            if (id_admin_thuc_hien == id_nguoi_dung_muc_tieu && !tt_hoat_dong_moi) {
                throw new IllegalStateException("Admin không thể tự khóa tài khoản của chính mình");
            }

            if ("ADMIN".equals(muc_tieu.vai_tro()) && !tt_hoat_dong_moi) {
                if (repo_nguoi_dung.demAdminHoatDongKhacKhoaHang(phien_gd, id_nguoi_dung_muc_tieu) == 0) {
                    throw new IllegalStateException("Không thể khóa Admin cuối cùng đang hoạt động");
                }
            }

            repo_nguoi_dung.capNhatTrangThaiHoatDong(phien_gd, id_nguoi_dung_muc_tieu, tt_hoat_dong_moi);
            bo_nhat_ky.ghiSuKien(
                    phien_gd,
                    null,
                    "USER_STATUS_UPDATED",
                    "admin=" + id_admin_thuc_hien + "|target=" + id_nguoi_dung_muc_tieu
                            + "|oldActive=" + muc_tieu.tt_hoat_dong() + "|newActive=" + tt_hoat_dong_moi
            );

            ThongTinTaiKhoan tk_sau = new ThongTinTaiKhoan(
                    muc_tieu.id_nguoi_dung(),
                    muc_tieu.ten_dang_nhap(),
                    muc_tieu.email(),
                    muc_tieu.ten_ho_va_ten(),
                    muc_tieu.vai_tro(),
                    tt_hoat_dong_moi
            );
            return new ThongTinQuyenNguoiDung(tk_sau, BoPhanQuyenVaiTro.layTapQuyen(tk_sau.vai_tro()));
        });
    }

    public Set<QuyenHeThong> layQuyenHieuLucCuaNguoiDung(long id_nguoi_dung) {
        return ql_giao_dich.thucThiChiDoc(phien_gd -> repo_nguoi_dung.timTheoId(phien_gd, id_nguoi_dung)
                .filter(NguoiDung::tt_hoat_dong)
                .map(nd -> BoPhanQuyenVaiTro.layTapQuyen(nd.vai_tro()))
                .orElse(Set.of()));
    }

    private ThongTinQuyenNguoiDung anhXaQuyen(NguoiDung nd) {
        ThongTinTaiKhoan tk = new ThongTinTaiKhoan(
                nd.id_nguoi_dung(),
                nd.ten_dang_nhap(),
                nd.email(),
                nd.ten_ho_va_ten(),
                nd.vai_tro(),
                nd.tt_hoat_dong()
        );
        return new ThongTinQuyenNguoiDung(tk, BoPhanQuyenVaiTro.layTapQuyen(nd.vai_tro()));
    }

    private String chuanHoaVaiTro(String vai_tro_raw) {
        if (vai_tro_raw == null || vai_tro_raw.isBlank()) {
            throw new IllegalArgumentException("Vai trò không được để trống");
        }
        String vai_tro_chuan = vai_tro_raw.trim().toUpperCase();
        if (!TAP_VAI_TRO_HOP_LE.contains(vai_tro_chuan)) {
            throw new IllegalArgumentException("Vai trò không hợp lệ (chỉ chấp nhận VOTER, ADMIN, AUDITOR)");
        }
        return vai_tro_chuan;
    }
}
