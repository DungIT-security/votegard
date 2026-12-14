package database.repo;

import database.PhienGiaoDich;
import database.entity.UngCuVien;

import java.util.List;

/**
 * <<repository>> Giao diện truy vấn bảng `ung_cu_vien`.
 */
public interface UngCuVienRepo {

    UngCuVien themMoi(
            PhienGiaoDich phien_gd,
            long id_bau_cu,
            String ma_ung_cu_vien,
            String ten_ho_va_ten,
            String nhom_chuc_vu,
            String mo_ta_chuong_trinh,
            int sl_thu_tu
    );

    List<UngCuVien> layTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu);

    long demTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu);
}
