package database.repo;

import database.PhienGiaoDich;
import database.entity.CuocBauCu;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * <<repository>> Giao diện truy vấn bảng `cuoc_bau_cu`.
 */
public interface CuocBauCuRepo {

    CuocBauCu themMoi(
            PhienGiaoDich phien_gd,
            String ten_tieu_de,
            String mo_ta,
            String loai_id_yeu_cau,
            String key_bau_cu,
            String key_cong_khai_ky_mu,
            String key_cong_khai_phieu,
            int sl_nguong_k,
            int sl_manh_n,
            Instant t_bat_dau,
            Instant t_ket_thuc,
            Long id_nguoi_tao
    );

    Optional<CuocBauCu> timTheoId(PhienGiaoDich phien_gd, long id_bau_cu);

    Optional<CuocBauCu> khoaVaTimTheoId(PhienGiaoDich phien_gd, long id_bau_cu);

    List<CuocBauCu> layTatCa(PhienGiaoDich phien_gd, String loc_tt_bau_cu);

    void capNhatTrangThai(PhienGiaoDich phien_gd, long id_bau_cu, String tt_moi);
}
