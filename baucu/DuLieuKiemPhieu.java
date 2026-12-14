package baucu;

import database.entity.DongKetQua;

import java.time.Instant;
import java.util.List;

/**
 * <<entity / dto>> Các cấu trúc dữ liệu đầu vào và đầu ra cho kiểm phiếu (UC5A) và kiểm toán (UC5B).
 */
public final class DuLieuKiemPhieu {

    private DuLieuKiemPhieu() {}

    public record PhieuDaGiaiMa(
            long id_phieu,
            long id_ung_cu_vien
    ) {}

    public record BaoCaoKiemPhieu(
            long id_bau_cu,
            String tt_bau_cu,
            long sl_phieu_da_ma_hoa,
            long sl_phieu_hop_le,
            Instant t_kiem_phieu,
            List<DongKetQua> ds_ket_qua
    ) {}

    public record KetQuaKiemChungNhatKy(
            boolean chuoi_hop_le,
            int sl_ban_ghi_da_kiem,
            Long id_nhat_ky_loi,
            String thong_diep
    ) {}
}
