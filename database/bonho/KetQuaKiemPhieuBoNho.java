package database.bonho;

import database.PhienGiaoDich;
import database.entity.DongKetQua;
import database.entity.KetQuaKiemPhieu;
import database.entity.UngCuVien;
import database.repo.KetQuaKiemPhieuRepo;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <<repository>> Triển khai bộ nhớ cho bảng `ket_qua_kiem_phieu`.
 */
public class KetQuaKiemPhieuBoNho implements KetQuaKiemPhieuRepo {

    private final KhoDuLieuBoNho kho_du_lieu;

    public KetQuaKiemPhieuBoNho(KhoDuLieuBoNho kho_du_lieu) {
        this.kho_du_lieu = kho_du_lieu;
    }

    @Override
    public KetQuaKiemPhieu luuHoacCapNhat(
            PhienGiaoDich phien_gd,
            long id_bau_cu,
            long id_ung_cu_vien,
            long sl_phieu_bau,
            Instant t_kiem_phieu
    ) {
        Optional<KetQuaKiemPhieu> kq_hien_co = kho_du_lieu.bang_ket_qua.values().stream()
                .filter(kq -> kq.id_bau_cu() == id_bau_cu && kq.id_ung_cu_vien() == id_ung_cu_vien)
                .findFirst();
        if (kq_hien_co.isPresent()) {
            long id_cu = kq_hien_co.get().id_ket_qua();
            KetQuaKiemPhieu kq_moi = new KetQuaKiemPhieu(id_cu, id_bau_cu, id_ung_cu_vien, sl_phieu_bau, t_kiem_phieu);
            kho_du_lieu.bang_ket_qua.put(id_cu, kq_moi);
            return kq_moi;
        }
        long id_moi = kho_du_lieu.seq_ket_qua.incrementAndGet();
        KetQuaKiemPhieu kq_moi = new KetQuaKiemPhieu(id_moi, id_bau_cu, id_ung_cu_vien, sl_phieu_bau, t_kiem_phieu);
        kho_du_lieu.bang_ket_qua.put(id_moi, kq_moi);
        return kq_moi;
    }

    @Override
    public List<DongKetQua> layKetQuaChiTietTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu) {
        Map<Long, UngCuVien> map_ucv = kho_du_lieu.bang_ung_cu_vien.values().stream()
                .filter(ucv -> ucv.id_bau_cu() == id_bau_cu)
                .collect(Collectors.toMap(UngCuVien::id_ung_cu_vien, ucv -> ucv));

        return kho_du_lieu.bang_ket_qua.values().stream()
                .filter(kq -> kq.id_bau_cu() == id_bau_cu)
                .map(kq -> {
                    UngCuVien ucv = map_ucv.get(kq.id_ung_cu_vien());
                    return new DongKetQua(
                            kq.id_ket_qua(),
                            kq.id_bau_cu(),
                            kq.id_ung_cu_vien(),
                            ucv != null ? ucv.ma_ung_cu_vien() : "UCV-" + kq.id_ung_cu_vien(),
                            ucv != null ? ucv.ten_ho_va_ten() : "Ứng cử viên #" + kq.id_ung_cu_vien(),
                            kq.sl_phieu_bau(),
                            kq.t_kiem_phieu()
                    );
                })
                .sorted(Comparator.comparingLong(DongKetQua::sl_phieu_bau).reversed()
                        .thenComparingLong(DongKetQua::id_ung_cu_vien))
                .toList();
    }
}
