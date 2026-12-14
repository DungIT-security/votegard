package security;

import database.PhienGiaoDich;
import database.entity.NhatKyKiemToan;
import database.repo.NhatKyKiemToanRepo;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * <<security>> Thành phần dùng chung ghi chuỗi băm nhật ký kiểm toán (`nhat_ky_kiem_toan`).
 * Cắt mốc thời gian về microsecond (khớp MySQL DATETIME(6)) để đảm bảo kiểm chứng toàn vẹn chính xác.
 */
public final class BoGhiNhatKyKiemToan {

    public static final String HASH_GENESIS = "0".repeat(64);

    private final NhatKyKiemToanRepo repo_nhat_ky;
    private final DichVuMatMaBauCu dv_mat_ma;

    public BoGhiNhatKyKiemToan(NhatKyKiemToanRepo repo_nhat_ky, DichVuMatMaBauCu dv_mat_ma) {
        this.repo_nhat_ky = Objects.requireNonNull(repo_nhat_ky, "repo_nhat_ky không được null");
        this.dv_mat_ma = Objects.requireNonNull(dv_mat_ma, "dv_mat_ma không được null");
    }

    public NhatKyKiemToan ghiSuKien(PhienGiaoDich phien_gd, Long id_bau_cu, String loai_su_kien, String noi_dung_khong_pii) {
        String hash_truoc = repo_nhat_ky.khoaVaLayHashCuoiCung(phien_gd).orElse(HASH_GENESIS);
        Instant t_tao = Instant.now().truncatedTo(ChronoUnit.MICROS);
        String hash_du_lieu = dv_mat_ma.sha256Hex(noi_dung_khong_pii);
        String hash_hien_tai = tinhHashMatXich(hash_truoc, loai_su_kien, hash_du_lieu, t_tao);
        return repo_nhat_ky.themMoi(phien_gd, id_bau_cu, loai_su_kien, hash_du_lieu, hash_truoc, hash_hien_tai, t_tao);
    }

    public String tinhHashMatXich(String hash_truoc, String loai_su_kien, String hash_du_lieu, Instant t_tao) {
        Instant t_micro = t_tao.truncatedTo(ChronoUnit.MICROS);
        return dv_mat_ma.sha256Hex(hash_truoc + "|" + loai_su_kien + "|" + hash_du_lieu + "|" + t_micro);
    }
}
