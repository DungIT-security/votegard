package database.entity;

import java.time.Instant;

/**
 * <<entity>> Ánh xạ bản ghi bảng `token_da_dung`.
 */
public record TokenDaDung(
        String hash_token,
        long id_bau_cu,
        Instant t_khoi_su_dung,
        Instant t_tao
) {}
