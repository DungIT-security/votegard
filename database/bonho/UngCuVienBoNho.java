package database.bonho;

import database.PhienGiaoDich;
import database.entity.UngCuVien;
import database.repo.UngCuVienRepo;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

/**
 * <<repository>> Triển khai bộ nhớ cho bảng `ung_cu_vien`.
 */
public class UngCuVienBoNho implements UngCuVienRepo {

    private final KhoDuLieuBoNho kho_du_lieu;

    public UngCuVienBoNho(KhoDuLieuBoNho kho_du_lieu) {
        this.kho_du_lieu = kho_du_lieu;
    }

    @Override
    public UngCuVien themMoi(
            PhienGiaoDich phien_gd,
            long id_bau_cu,
            String ma_ung_cu_vien,
            String ten_ho_va_ten,
            String nhom_chuc_vu,
            String mo_ta_chuong_trinh,
            int sl_thu_tu
    ) {
        boolean trung = kho_du_lieu.bang_ung_cu_vien.values().stream()
                .anyMatch(ucv -> ucv.id_bau_cu() == id_bau_cu && ucv.ma_ung_cu_vien().equalsIgnoreCase(ma_ung_cu_vien));
        if (trung) {
            throw new IllegalStateException("Trùng mã ứng cử viên trong cùng cuộc bầu cử");
        }
        long id_moi = kho_du_lieu.seq_ung_cu_vien.incrementAndGet();
        UngCuVien ucv_moi = new UngCuVien(
                id_moi, id_bau_cu, ma_ung_cu_vien, ten_ho_va_ten,
                nhom_chuc_vu, mo_ta_chuong_trinh, sl_thu_tu,
                Instant.now().truncatedTo(ChronoUnit.MICROS)
        );
        kho_du_lieu.bang_ung_cu_vien.put(id_moi, ucv_moi);
        return ucv_moi;
    }

    @Override
    public List<UngCuVien> layTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu) {
        return kho_du_lieu.bang_ung_cu_vien.values().stream()
                .filter(ucv -> ucv.id_bau_cu() == id_bau_cu)
                .sorted(Comparator.comparingInt(UngCuVien::sl_thu_tu).thenComparingLong(UngCuVien::id_ung_cu_vien))
                .toList();
    }

    @Override
    public long demTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu) {
        return kho_du_lieu.bang_ung_cu_vien.values().stream()
                .filter(ucv -> ucv.id_bau_cu() == id_bau_cu)
                .count();
    }
}
