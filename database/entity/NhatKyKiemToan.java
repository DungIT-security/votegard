package database.entity;

import java.time.Instant;

/**
 * <<entity>> Ánh xạ bản ghi bảng `nhat_ky_kiem_toan`.
 */
public record NhatKyKiemToan(
        long id_nhat_ky,
        Long id_bau_cu,
        String loai_su_kien,
        String hash_du_lieu,
        String hash_truoc,
        String hash_hien_tai,
        Instant t_tao
) {}
