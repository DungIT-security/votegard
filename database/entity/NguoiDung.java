package database.entity;

import java.time.Instant;

/**
 * <<entity>> Ánh xạ bản ghi bảng `nguoi_dung`.
 */
public record NguoiDung(
        long id_nguoi_dung,
        String ten_dang_nhap,
        String email,
        String hash_mk,
        String ten_ho_va_ten,
        String vai_tro,
        boolean tt_hoat_dong,
        Instant t_tao,
        Instant t_cap_nhat
) {}
