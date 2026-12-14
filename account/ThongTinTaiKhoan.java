package account;

/**
 * <<entity / dto>> Thông tin tài khoản trả về sau khi đăng ký hoặc đăng nhập (UC1).
 */
public record ThongTinTaiKhoan(
        long id_nguoi_dung,
        String ten_dang_nhap,
        String email,
        String ten_ho_va_ten,
        String vai_tro,
        boolean tt_hoat_dong
) {}
