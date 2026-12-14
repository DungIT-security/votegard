package database.entity;

import java.time.Instant;

/**
 * <<entity>> Ánh xạ bản ghi bảng `dang_ky_cu_tri`.
 */
public record DangKyCuTri(
        long id_dang_ky,
        long id_bau_cu,
        long id_nguoi_dung,
        String hash_danh_tinh,
        String tt_dang_ky,
        Instant t_nhan_token,
        Instant t_nop_phieu,
        Instant t_tao,
        Instant t_cap_nhat
) {}
