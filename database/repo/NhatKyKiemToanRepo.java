package database.repo;

import database.PhienGiaoDich;
import database.entity.NhatKyKiemToan;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * <<repository>> Giao diện truy vấn bảng `nhat_ky_kiem_toan`.
 */
public interface NhatKyKiemToanRepo {

    Optional<String> khoaVaLayHashCuoiCung(PhienGiaoDich phien_gd);

    NhatKyKiemToan themMoi(
            PhienGiaoDich phien_gd,
            Long id_bau_cu,
            String loai_su_kien,
            String hash_du_lieu,
            String hash_truoc,
            String hash_hien_tai,
            Instant t_tao
    );

    List<NhatKyKiemToan> layTatCaTheoThuTu(PhienGiaoDich phien_gd);

    List<NhatKyKiemToan> layTheoBauCu(PhienGiaoDich phien_gd, Long id_bau_cu);
}
