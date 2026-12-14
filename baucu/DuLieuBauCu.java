package baucu;

import java.time.Instant;

/**
 * <<entity / dto>> Các cấu trúc dữ liệu đầu vào và đầu ra cho quản lý cuộc bầu cử (UC3A)
 * và nhập danh sách cử tri hợp lệ (UC3B).
 */
public final class DuLieuBauCu {

    private DuLieuBauCu() {}

    public record YeuCauTaoBauCu(
            String ten_tieu_de,
            String mo_ta,
            String loai_id_yeu_cau,
            String key_cong_khai_ky_mu,
            String key_cong_khai_phieu,
            int sl_nguong_k,
            int sl_manh_n,
            Instant t_bat_dau,
            Instant t_ket_thuc
    ) {}

    public record ThongTinBauCu(
            long id_bau_cu,
            String ten_tieu_de,
            String mo_ta,
            String loai_id_yeu_cau,
            String key_cong_khai_ky_mu,
            String key_cong_khai_phieu,
            int sl_nguong_k,
            int sl_manh_n,
            Instant t_bat_dau,
            Instant t_ket_thuc,
            String tt_bau_cu,
            Long id_nguoi_tao
    ) {}

    public record ThongKeBauCu(
            long id_bau_cu,
            long sl_ung_cu_vien,
            long sl_cu_tri_hop_le,
            long sl_da_dang_ky,
            long sl_phieu_da_nop
    ) {}

    public record UngCuVienDauVao(
            String ma_ung_cu_vien,
            String ten_ho_va_ten,
            String nhom_chuc_vu,
            String mo_ta_chuong_trinh,
            int sl_thu_tu
    ) {}

    public record ThongTinUngCuVien(
            long id_ung_cu_vien,
            long id_bau_cu,
            String ma_ung_cu_vien,
            String ten_ho_va_ten,
            String nhom_chuc_vu,
            String mo_ta_chuong_trinh,
            int sl_thu_tu
    ) {}

    public record KetQuaNhapDanhSachHopLe(
            long id_bau_cu,
            String loai_nguon,
            String ma_tham_chieu_nguon,
            int sl_doc_vao,
            int sl_them_moi
    ) {}
}
