package database.entity;

import java.time.Instant;

/**
 * <<entity>> Ánh xạ bản ghi bảng `ds_cu_tri_hop_le`.
 */
public record CuTriHopLe(
        long id_ds_hop_le,
        long id_bau_cu,
        String hash_danh_tinh,
        String loai_nguon,
        String ma_tham_chieu_nguon,
        Long id_nguoi_nhap,
        Instant t_tao
) {}
