package database.entity;

import java.time.Instant;

/**
 * <<entity>> Ánh xạ bản ghi bảng `cuoc_bau_cu`.
 */
public record CuocBauCu(
        long id_bau_cu,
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
        String tt_bau_cu,
        Long id_nguoi_tao,
        Instant t_tao,
        Instant t_cap_nhat
) {}
