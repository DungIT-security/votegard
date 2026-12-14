package database.repo;

import database.PhienGiaoDich;
import database.entity.DangKyCuTri;

import java.time.Instant;
import java.util.Optional;

/**
 * <<repository>> Giao diện truy vấn bảng `dang_ky_cu_tri`.
 */
public interface DangKyCuTriRepo {

    Optional<DangKyCuTri> khoaVaTimTheoBauCuVaNguoiDung(PhienGiaoDich phien_gd, long id_bau_cu, long id_nguoi_dung);

    Optional<DangKyCuTri> khoaVaTimTheoBauCuVaHashDanhTinh(PhienGiaoDich phien_gd, long id_bau_cu, String hash_danh_tinh);

    Optional<DangKyCuTri> timTheoBauCuVaNguoiDung(PhienGiaoDich phien_gd, long id_bau_cu, long id_nguoi_dung);

    DangKyCuTri themMoi(PhienGiaoDich phien_gd, long id_bau_cu, long id_nguoi_dung, String hash_danh_tinh, String tt_dang_ky, Instant t_nhan_token);

    void capNhatDaCapToken(PhienGiaoDich phien_gd, long id_dang_ky, String hash_danh_tinh, Instant t_nhan_token);

    void capNhatDaNopPhieu(PhienGiaoDich phien_gd, long id_dang_ky, Instant t_nop_phieu);

    long demTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu);
}
