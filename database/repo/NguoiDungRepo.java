package database.repo;

import database.PhienGiaoDich;
import database.entity.NguoiDung;

import java.util.List;
import java.util.Optional;

/**
 * <<repository>> Giao diện truy vấn bảng `nguoi_dung`.
 */
public interface NguoiDungRepo {

    NguoiDung themMoi(PhienGiaoDich phien_gd, String ten_dang_nhap, String email, String hash_mk, String ten_ho_va_ten, String vai_tro, boolean tt_hoat_dong);

    Optional<NguoiDung> timTheoEmail(PhienGiaoDich phien_gd, String email);

    Optional<NguoiDung> timTheoId(PhienGiaoDich phien_gd, long id_nguoi_dung);

    Optional<NguoiDung> khoaVaTimTheoId(PhienGiaoDich phien_gd, long id_nguoi_dung);

    List<NguoiDung> timDanhSach(PhienGiaoDich phien_gd, String loc_vai_tro, Boolean loc_tt_hoat_dong);

    void capNhatVaiTro(PhienGiaoDich phien_gd, long id_nguoi_dung, String vai_tro_moi);

    void capNhatTrangThaiHoatDong(PhienGiaoDich phien_gd, long id_nguoi_dung, boolean tt_hoat_dong_moi);

    long demAdminHoatDongKhacKhoaHang(PhienGiaoDich phien_gd, long id_admin_loai_tru);
}
