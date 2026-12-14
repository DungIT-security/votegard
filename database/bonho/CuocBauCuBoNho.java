package database.bonho;

import database.PhienGiaoDich;
import database.entity.CuocBauCu;
import database.repo.CuocBauCuRepo;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * <<repository>> Triển khai bộ nhớ cho bảng `cuoc_bau_cu`.
 */
public class CuocBauCuBoNho implements CuocBauCuRepo {

    private final KhoDuLieuBoNho kho_du_lieu;

    public CuocBauCuBoNho(KhoDuLieuBoNho kho_du_lieu) {
        this.kho_du_lieu = kho_du_lieu;
    }

    @Override
    public CuocBauCu themMoi(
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
    ) {
        long id_moi = kho_du_lieu.seq_bau_cu.incrementAndGet();
        Instant t_now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        CuocBauCu bc_moi = new CuocBauCu(
                id_moi, ten_tieu_de, mo_ta, loai_id_yeu_cau, key_bau_cu,
                key_cong_khai_ky_mu, key_cong_khai_phieu, sl_nguong_k, sl_manh_n,
                t_bat_dau, t_ket_thuc, "CREATED", id_nguoi_tao, t_now, t_now
        );
        kho_du_lieu.bang_cuoc_bau_cu.put(id_moi, bc_moi);
        return bc_moi;
    }

    @Override
    public Optional<CuocBauCu> timTheoId(PhienGiaoDich phien_gd, long id_bau_cu) {
        return Optional.ofNullable(kho_du_lieu.bang_cuoc_bau_cu.get(id_bau_cu));
    }

    @Override
    public Optional<CuocBauCu> khoaVaTimTheoId(PhienGiaoDich phien_gd, long id_bau_cu) {
        return timTheoId(phien_gd, id_bau_cu);
    }

    @Override
    public List<CuocBauCu> layTatCa(PhienGiaoDich phien_gd, String loc_tt_bau_cu) {
        return kho_du_lieu.bang_cuoc_bau_cu.values().stream()
                .filter(bc -> loc_tt_bau_cu == null || loc_tt_bau_cu.isBlank() || bc.tt_bau_cu().equalsIgnoreCase(loc_tt_bau_cu.trim()))
                .sorted(Comparator.comparingLong(CuocBauCu::id_bau_cu).reversed())
                .toList();
    }

    @Override
    public void capNhatTrangThai(PhienGiaoDich phien_gd, long id_bau_cu, String tt_moi) {
        CuocBauCu bc_cu = kho_du_lieu.bang_cuoc_bau_cu.get(id_bau_cu);
        if (bc_cu != null) {
            kho_du_lieu.bang_cuoc_bau_cu.put(id_bau_cu, new CuocBauCu(
                    bc_cu.id_bau_cu(), bc_cu.ten_tieu_de(), bc_cu.mo_ta(), bc_cu.loai_id_yeu_cau(),
                    bc_cu.key_bau_cu(), bc_cu.key_cong_khai_ky_mu(), bc_cu.key_cong_khai_phieu(),
                    bc_cu.sl_nguong_k(), bc_cu.sl_manh_n(), bc_cu.t_bat_dau(), bc_cu.t_ket_thuc(),
                    tt_moi, bc_cu.id_nguoi_tao(), bc_cu.t_tao(), Instant.now().truncatedTo(ChronoUnit.MICROS)
            ));
        }
    }
}
