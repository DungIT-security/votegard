package database.bonho;

import database.PhienGiaoDich;
import database.entity.CuTriHopLe;
import database.repo.DsCuTriHopLeRepo;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * <<repository>> Triển khai bộ nhớ cho bảng `ds_cu_tri_hop_le`.
 */
public class DsCuTriHopLeBoNho implements DsCuTriHopLeRepo {

    private final KhoDuLieuBoNho kho_du_lieu;

    public DsCuTriHopLeBoNho(KhoDuLieuBoNho kho_du_lieu) {
        this.kho_du_lieu = kho_du_lieu;
    }

    @Override
    public int themHangLoatBoQuaTrung(
            PhienGiaoDich phien_gd,
            long id_bau_cu,
            List<String> ds_hash_danh_tinh,
            String loai_nguon,
            String ma_tham_chieu_nguon,
            Long id_nguoi_nhap
    ) {
        int sl_them = 0;
        for (String hash_dt : ds_hash_danh_tinh) {
            if (!tonTaiHashDanhTinh(phien_gd, id_bau_cu, hash_dt)) {
                long id_moi = kho_du_lieu.seq_ds_hop_le.incrementAndGet();
                kho_du_lieu.bang_ds_hop_le.put(id_moi, new CuTriHopLe(
                        id_moi, id_bau_cu, hash_dt, loai_nguon, ma_tham_chieu_nguon,
                        id_nguoi_nhap, Instant.now().truncatedTo(ChronoUnit.MICROS)
                ));
                sl_them++;
            }
        }
        return sl_them;
    }

    @Override
    public boolean tonTaiHashDanhTinh(PhienGiaoDich phien_gd, long id_bau_cu, String hash_danh_tinh) {
        return kho_du_lieu.bang_ds_hop_le.values().stream()
                .anyMatch(wl -> wl.id_bau_cu() == id_bau_cu && wl.hash_danh_tinh().equals(hash_danh_tinh));
    }

    @Override
    public long demTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu) {
        return kho_du_lieu.bang_ds_hop_le.values().stream()
                .filter(wl -> wl.id_bau_cu() == id_bau_cu)
                .count();
    }

    @Override
    public List<CuTriHopLe> layTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu) {
        return kho_du_lieu.bang_ds_hop_le.values().stream()
                .filter(wl -> wl.id_bau_cu() == id_bau_cu)
                .toList();
    }
}
