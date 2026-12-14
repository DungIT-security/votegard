package account;

import database.BoQuanLyGiaoDich;
import database.entity.NguoiDung;
import database.repo.NguoiDungRepo;
import security.BoGhiNhatKyKiemToan;
import security.DichVuMatMaBauCu;

import java.util.Arrays;
import java.util.Objects;

/**
 * <<control>> Xử lý UC1: Đăng ký tài khoản mới và đăng nhập bằng email + mật khẩu
 * trên bảng `nguoi_dung`.
 */
public class DichVuXacThuc {

    private final BoQuanLyGiaoDich ql_giao_dich;
    private final NguoiDungRepo repo_nguoi_dung;
    private final DichVuMatMaBauCu dv_mat_ma;
    private final BoGhiNhatKyKiemToan bo_nhat_ky;

    public DichVuXacThuc(
            BoQuanLyGiaoDich ql_giao_dich,
            NguoiDungRepo repo_nguoi_dung,
            DichVuMatMaBauCu dv_mat_ma,
            BoGhiNhatKyKiemToan bo_nhat_ky
    ) {
        this.ql_giao_dich = Objects.requireNonNull(ql_giao_dich, "ql_giao_dich không được null");
        this.repo_nguoi_dung = Objects.requireNonNull(repo_nguoi_dung, "repo_nguoi_dung không được null");
        this.dv_mat_ma = Objects.requireNonNull(dv_mat_ma, "dv_mat_ma không được null");
        this.bo_nhat_ky = Objects.requireNonNull(bo_nhat_ky, "bo_nhat_ky không được null");
    }

    public ThongTinTaiKhoan dangKy(String email_dau_vao, char[] mang_mk_dau_vao, String ten_ho_ten_dau_vao) {
        String email_chuan = chuanHoaEmail(email_dau_vao);
        String ten_ho_ten_chuan = chuanHoaHoTen(ten_ho_ten_dau_vao);
        kiemTraMatKhauHopLe(mang_mk_dau_vao);

        char[] mang_mk_an_toan = Arrays.copyOf(mang_mk_dau_vao, mang_mk_dau_vao.length);
        try {
            String hash_mk_moi = dv_mat_ma.bamMatKhau(mang_mk_an_toan);
            return ql_giao_dich.thucThiTrongGiaoDich(phien_gd -> {
                if (repo_nguoi_dung.timTheoEmail(phien_gd, email_chuan).isPresent()) {
                    throw new IllegalStateException("Email này đã được đăng ký tài khoản");
                }
                NguoiDung nd_moi = repo_nguoi_dung.themMoi(
                        phien_gd,
                        email_chuan,
                        email_chuan,
                        hash_mk_moi,
                        ten_ho_ten_chuan,
                        "VOTER",
                        true
                );
                bo_nhat_ky.ghiSuKien(
                        phien_gd,
                        null,
                        "USER_REGISTERED",
                        "id_nguoi_dung=" + nd_moi.id_nguoi_dung() + "|vai_tro=VOTER"
                );
                return anhXaThongTin(nd_moi);
            });
        } finally {
            Arrays.fill(mang_mk_an_toan, '\0');
        }
    }

    public ThongTinTaiKhoan dangNhap(String email_dau_vao, char[] mang_mk_dau_vao) {
        String email_chuan = chuanHoaEmail(email_dau_vao);
        if (mang_mk_dau_vao == null || mang_mk_dau_vao.length == 0) {
            throw new IllegalArgumentException("Mật khẩu không được để trống");
        }

        char[] mang_mk_an_toan = Arrays.copyOf(mang_mk_dau_vao, mang_mk_dau_vao.length);
        try {
            return ql_giao_dich.thucThiChiDoc(phien_gd -> {
                NguoiDung nd = repo_nguoi_dung.timTheoEmail(phien_gd, email_chuan)
                        .orElseThrow(() -> new SecurityException("Email hoặc mật khẩu không chính xác"));

                if (!nd.tt_hoat_dong() || nd.hash_mk() == null) {
                    throw new SecurityException("Tài khoản đang bị vô hiệu hóa");
                }

                if (!dv_mat_ma.xacThucMatKhau(mang_mk_an_toan, nd.hash_mk())) {
                    throw new SecurityException("Email hoặc mật khẩu không chính xác");
                }

                return anhXaThongTin(nd);
            });
        } finally {
            Arrays.fill(mang_mk_an_toan, '\0');
        }
    }

    public ThongTinTaiKhoan layThongTinTheoId(long id_nguoi_dung) {
        return ql_giao_dich.thucThiChiDoc(phien_gd -> {
            NguoiDung nd = repo_nguoi_dung.timTheoId(phien_gd, id_nguoi_dung)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản id=" + id_nguoi_dung));
            return anhXaThongTin(nd);
        });
    }

    private ThongTinTaiKhoan anhXaThongTin(NguoiDung nd) {
        return new ThongTinTaiKhoan(
                nd.id_nguoi_dung(),
                nd.ten_dang_nhap(),
                nd.email(),
                nd.ten_ho_va_ten(),
                nd.vai_tro(),
                nd.tt_hoat_dong()
        );
    }

    private String chuanHoaEmail(String email_dau_vao) {
        if (email_dau_vao == null || email_dau_vao.isBlank()) {
            throw new IllegalArgumentException("Email không được để trống");
        }
        String email_sach = email_dau_vao.trim().toLowerCase();
        if (!email_sach.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Định dạng email không hợp lệ");
        }
        return email_sach;
    }

    private String chuanHoaHoTen(String ten_ho_ten_dau_vao) {
        if (ten_ho_ten_dau_vao == null || ten_ho_ten_dau_vao.trim().isEmpty()) {
            throw new IllegalArgumentException("Họ và tên không được để trống");
        }
        return ten_ho_ten_dau_vao.trim().replaceAll("\\s+", " ");
    }

    private void kiemTraMatKhauHopLe(char[] mang_mk) {
        if (mang_mk == null || mang_mk.length < 8) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 8 ký tự");
        }
    }
}
