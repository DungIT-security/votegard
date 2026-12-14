package database.entity;

import java.time.Instant;

/**
 * <<entity>> Ánh xạ bản ghi bảng `phieu_bau_ma_hoa` (tách biệt hoàn toàn danh tính).
 */
public record PhieuBauMaHoa(
        long id_phieu,
        long id_bau_cu,
        String token_an_danh,
        String nd_phieu_ma_hoa,
        String hash_bien_nhan,
        Instant t_khoi_tron,
        Instant t_tao
) {}
