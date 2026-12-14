package database.entity;

import java.time.Instant;

/**
 * <<entity>> Ánh xạ bản ghi bảng `ung_cu_vien`.
 */
public record UngCuVien(
        long id_ung_cu_vien,
        long id_bau_cu,
        String ma_ung_cu_vien,
        String ten_ho_va_ten,
        String nhom_chuc_vu,
        String mo_ta_chuong_trinh,
        int sl_thu_tu,
        Instant t_tao
) {}
