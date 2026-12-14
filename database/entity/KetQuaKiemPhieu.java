package database.entity;

import java.time.Instant;

/**
 * <<entity>> Ánh xạ bản ghi bảng `ket_qua_kiem_phieu`.
 */
public record KetQuaKiemPhieu(
        long id_ket_qua,
        long id_bau_cu,
        long id_ung_cu_vien,
        long sl_phieu_bau,
        Instant t_kiem_phieu
) {}
