package baucu;

import baucu.DuLieuBauCu.KetQuaNhapDanhSachHopLe;

import java.util.List;
import java.util.Objects;

/**
 * <<boundary / control>> Điều phối yêu cầu nhập danh sách cử tri hợp lệ (UC3B).
 */
public class DieuKhienDanhSachHopLe {

    public record PhanHoiDanhSachHopLe(
            int ma_trang_thai,
            boolean thanh_cong,
            String thong_bao,
            KetQuaNhapDanhSachHopLe du_lieu
    ) {}

    private final DichVuDanhSachHopLe dv_danh_sach_hop_le;

    public DieuKhienDanhSachHopLe(DichVuDanhSachHopLe dv_danh_sach_hop_le) {
        this.dv_danh_sach_hop_le = Objects.requireNonNull(dv_danh_sach_hop_le, "dv_danh_sach_hop_le không được null");
    }

    public PhanHoiDanhSachHopLe xuLyNhapDanhSachHopLe(
            long id_admin_req,
            long id_bau_cu_req,
            String loai_nguon_req,
            String ma_tham_chieu_req,
            List<String> ds_id_req
    ) {
        try {
            var ket_qua = dv_danh_sach_hop_le.nhapDanhSachCuTriHopLe(
                    id_admin_req, id_bau_cu_req, loai_nguon_req, ma_tham_chieu_req, ds_id_req
            );
            return new PhanHoiDanhSachHopLe(200, true, "Nhập danh sách cử tri hợp lệ thành công", ket_qua);
        } catch (IllegalArgumentException ex_dl) {
            return new PhanHoiDanhSachHopLe(400, false, ex_dl.getMessage(), null);
        } catch (SecurityException ex_quyen) {
            return new PhanHoiDanhSachHopLe(403, false, ex_quyen.getMessage(), null);
        } catch (IllegalStateException ex_nv) {
            return new PhanHoiDanhSachHopLe(409, false, ex_nv.getMessage(), null);
        } catch (Exception ex_khac) {
            return new PhanHoiDanhSachHopLe(500, false, "Lỗi hệ thống khi nhập danh sách cử tri", null);
        }
    }
}
