package database.repo;

import database.PhienGiaoDich;
import database.entity.CuTriHopLe;

import java.util.List;

/**
 * <<repository>> Giao diện truy vấn bảng `ds_cu_tri_hop_le`.
 */
public interface DsCuTriHopLeRepo {

    int themHangLoatBoQuaTrung(
            PhienGiaoDich phien_gd,
            long id_bau_cu,
            List<String> ds_hash_danh_tinh,
            String loai_nguon,
            String ma_tham_chieu_nguon,
            Long id_nguoi_nhap
    );

    boolean tonTaiHashDanhTinh(PhienGiaoDich phien_gd, long id_bau_cu, String hash_danh_tinh);

    long demTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu);

    List<CuTriHopLe> layTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu);
}
