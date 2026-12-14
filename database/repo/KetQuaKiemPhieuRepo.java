package database.repo;

import database.PhienGiaoDich;
import database.entity.DongKetQua;
import database.entity.KetQuaKiemPhieu;

import java.time.Instant;
import java.util.List;

/**
 * <<repository>> Giao diện truy vấn bảng `ket_qua_kiem_phieu`.
 */
public interface KetQuaKiemPhieuRepo {

    KetQuaKiemPhieu luuHoacCapNhat(PhienGiaoDich phien_gd, long id_bau_cu, long id_ung_cu_vien, long sl_phieu_bau, Instant t_kiem_phieu);

    List<DongKetQua> layKetQuaChiTietTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu);
}
