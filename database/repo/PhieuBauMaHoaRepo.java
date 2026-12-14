package database.repo;

import database.PhienGiaoDich;
import database.entity.PhieuBauMaHoa;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * <<repository>> Giao diện truy vấn bảng `phieu_bau_ma_hoa`.
 */
public interface PhieuBauMaHoaRepo {

    PhieuBauMaHoa themMoi(
            PhienGiaoDich phien_gd,
            long id_bau_cu,
            String token_an_danh,
            String nd_phieu_ma_hoa,
            String hash_bien_nhan,
            Instant t_khoi_tron
    );

    List<PhieuBauMaHoa> layTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu);

    Optional<PhieuBauMaHoa> timTheoHashBienNhan(PhienGiaoDich phien_gd, String hash_bien_nhan);

    long demTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu);
}
