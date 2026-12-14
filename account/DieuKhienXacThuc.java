package account;

import java.util.Objects;

/**
 * <<boundary / control>> Điều phối yêu cầu đăng ký / đăng nhập ở tầng ứng dụng (UC1).
 */
public class DieuKhienXacThuc {

    public record PhanHoiXacThuc(
            int ma_trang_thai,
            boolean thanh_cong,
            String thong_bao,
            ThongTinTaiKhoan du_lieu_tai_khoan
    ) {}

    private final DichVuXacThuc dv_xac_thuc;

    public DieuKhienXacThuc(DichVuXacThuc dv_xac_thuc) {
        this.dv_xac_thuc = Objects.requireNonNull(dv_xac_thuc, "dv_xac_thuc không được null");
    }

    public PhanHoiXacThuc xuLyDangKy(String email_req, String mk_req, String ho_ten_req) {
        char[] mang_mk = mk_req != null ? mk_req.toCharArray() : new char[0];
        try {
            ThongTinTaiKhoan tai_khoan_moi = dv_xac_thuc.dangKy(email_req, mang_mk, ho_ten_req);
            return new PhanHoiXacThuc(201, true, "Đăng ký tài khoản thành công", tai_khoan_moi);
        } catch (IllegalArgumentException ex_dl) {
            return new PhanHoiXacThuc(400, false, ex_dl.getMessage(), null);
        } catch (IllegalStateException ex_trung) {
            return new PhanHoiXacThuc(409, false, ex_trung.getMessage(), null);
        } catch (Exception ex_khac) {
            return new PhanHoiXacThuc(500, false, "Lỗi hệ thống khi đăng ký tài khoản", null);
        }
    }

    public PhanHoiXacThuc xuLyDangNhap(String email_req, String mk_req) {
        char[] mang_mk = mk_req != null ? mk_req.toCharArray() : new char[0];
        try {
            ThongTinTaiKhoan tai_khoan_dn = dv_xac_thuc.dangNhap(email_req, mang_mk);
            return new PhanHoiXacThuc(200, true, "Đăng nhập thành công", tai_khoan_dn);
        } catch (IllegalArgumentException ex_dl) {
            return new PhanHoiXacThuc(400, false, ex_dl.getMessage(), null);
        } catch (SecurityException ex_bm) {
            return new PhanHoiXacThuc(401, false, ex_bm.getMessage(), null);
        } catch (Exception ex_khac) {
            return new PhanHoiXacThuc(500, false, "Lỗi hệ thống khi đăng nhập", null);
        }
    }
}
