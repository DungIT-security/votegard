package baucu;

import java.time.Instant;

/**
 * <<entity / dto>> Các cấu trúc dữ liệu đầu vào và đầu ra cho luồng bỏ phiếu ẩn danh (UC4).
 */
public final class DuLieuBoPhieu {

    private DuLieuBoPhieu() {}

    public record KetQuaCapTokenAnDanh(
            long id_dang_ky,
            long id_bau_cu,
            String token_an_danh,
            String tt_dang_ky
    ) {}

    public record KetQuaNopPhieu(
            long id_phieu,
            long id_bau_cu,
            String hash_bien_nhan,
            Instant t_khoi_tron
    ) {}

    public record KetQuaTraCuuBienNhan(
            boolean ton_tai,
            long id_bau_cu,
            String hash_bien_nhan,
            Instant t_khoi_tron,
            String thong_diep
    ) {}

    public record TrangThaiDangKyCuTri(
            long id_bau_cu,
            long id_nguoi_dung,
            String tt_dang_ky,
            Instant t_nhan_token,
            Instant t_nop_phieu
    ) {}
}
