package database.bonho;

import database.PhienGiaoDich;
import database.entity.NhatKyKiemToan;
import database.repo.NhatKyKiemToanRepo;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * <<repository>> Triển khai bộ nhớ cho bảng `nhat_ky_kiem_toan`.
 */
public class NhatKyKiemToanBoNho implements NhatKyKiemToanRepo {

    private final KhoDuLieuBoNho kho_du_lieu;

    public NhatKyKiemToanBoNho(KhoDuLieuBoNho kho_du_lieu) {
        this.kho_du_lieu = kho_du_lieu;
    }

    @Override
    public Optional<String> khoaVaLayHashCuoiCung(PhienGiaoDich phien_gd) {
        return kho_du_lieu.bang_nhat_ky.values().stream()
                .max(Comparator.comparingLong(NhatKyKiemToan::id_nhat_ky))
                .map(NhatKyKiemToan::hash_hien_tai);
    }

    @Override
    public NhatKyKiemToan themMoi(
            PhienGiaoDich phien_gd,
            Long id_bau_cu,
            String loai_su_kien,
            String hash_du_lieu,
            String hash_truoc,
            String hash_hien_tai,
            Instant t_tao
    ) {
        boolean trung = kho_du_lieu.bang_nhat_ky.values().stream()
                .anyMatch(nk -> nk.hash_hien_tai().equals(hash_hien_tai));
        if (trung) {
            throw new IllegalStateException("Trùng hash_hien_tai trong nhật ký kiểm toán");
        }
        long id_moi = kho_du_lieu.seq_nhat_ky.incrementAndGet();
        NhatKyKiemToan nk_moi = new NhatKyKiemToan(id_moi, id_bau_cu, loai_su_kien, hash_du_lieu, hash_truoc, hash_hien_tai, t_tao);
        kho_du_lieu.bang_nhat_ky.put(id_moi, nk_moi);
        return nk_moi;
    }

    @Override
    public List<NhatKyKiemToan> layTatCaTheoThuTu(PhienGiaoDich phien_gd) {
        return kho_du_lieu.bang_nhat_ky.values().stream()
                .sorted(Comparator.comparingLong(NhatKyKiemToan::id_nhat_ky))
                .toList();
    }

    @Override
    public List<NhatKyKiemToan> layTheoBauCu(PhienGiaoDich phien_gd, Long id_bau_cu) {
        return kho_du_lieu.bang_nhat_ky.values().stream()
                .filter(nk -> Objects.equals(nk.id_bau_cu(), id_bau_cu))
                .sorted(Comparator.comparingLong(NhatKyKiemToan::id_nhat_ky).reversed())
                .toList();
    }
}
