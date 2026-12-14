package baucu;

import baucu.DuLieuBauCu.*;

import java.util.List;
import java.util.Objects;

/**
 * <<boundary / control>> Điều phối yêu cầu quản lý cuộc bầu cử và ứng cử viên (UC3A).
 */
public class DieuKhienQuanLyBauCu {

    public record PhanHoiBauCu<T>(
            int ma_trang_thai,
            boolean thanh_cong,
            String thong_bao,
            T du_lieu
    ) {}

    private final DichVuQuanLyBauCu dv_quan_ly_bau_cu;

    public DieuKhienQuanLyBauCu(DichVuQuanLyBauCu dv_quan_ly_bau_cu) {
        this.dv_quan_ly_bau_cu = Objects.requireNonNull(dv_quan_ly_bau_cu, "dv_quan_ly_bau_cu không được null");
    }

    public PhanHoiBauCu<ThongTinBauCu> xuLyTaoBauCu(long id_admin_req, YeuCauTaoBauCu yeu_cau_req) {
        try {
            var ket_qua = dv_quan_ly_bau_cu.taoCuocBauCu(id_admin_req, yeu_cau_req);
            return new PhanHoiBauCu<>(201, true, "Tạo cuộc bầu cử thành công", ket_qua);
        } catch (IllegalArgumentException ex_dl) {
            return new PhanHoiBauCu<>(400, false, ex_dl.getMessage(), null);
        } catch (SecurityException ex_quyen) {
            return new PhanHoiBauCu<>(403, false, ex_quyen.getMessage(), null);
        } catch (Exception ex_khac) {
            return new PhanHoiBauCu<>(500, false, "Lỗi hệ thống khi tạo cuộc bầu cử", null);
        }
    }

    public PhanHoiBauCu<List<ThongTinUngCuVien>> xuLyThemUngCuVien(
            long id_admin_req,
            long id_bau_cu_req,
            List<UngCuVienDauVao> ds_ucv_req
    ) {
        try {
            var ket_qua = dv_quan_ly_bau_cu.themDanhSachUngCuVien(id_admin_req, id_bau_cu_req, ds_ucv_req);
            return new PhanHoiBauCu<>(201, true, "Thêm ứng cử viên thành công", ket_qua);
        } catch (IllegalArgumentException ex_dl) {
            return new PhanHoiBauCu<>(400, false, ex_dl.getMessage(), null);
        } catch (SecurityException ex_quyen) {
            return new PhanHoiBauCu<>(403, false, ex_quyen.getMessage(), null);
        } catch (IllegalStateException ex_nv) {
            return new PhanHoiBauCu<>(409, false, ex_nv.getMessage(), null);
        } catch (Exception ex_khac) {
            return new PhanHoiBauCu<>(500, false, "Lỗi hệ thống khi thêm ứng cử viên", null);
        }
    }

    public PhanHoiBauCu<String> xuLyChuyenTrangThai(long id_admin_req, long id_bau_cu_req, String tt_moi_req) {
        try {
            var tt_sau = dv_quan_ly_bau_cu.capNhatTrangThaiBauCu(id_admin_req, id_bau_cu_req, tt_moi_req);
            return new PhanHoiBauCu<>(200, true, "Cập nhật trạng thái cuộc bầu cử thành công", tt_sau);
        } catch (IllegalArgumentException ex_dl) {
            return new PhanHoiBauCu<>(400, false, ex_dl.getMessage(), null);
        } catch (SecurityException ex_quyen) {
            return new PhanHoiBauCu<>(403, false, ex_quyen.getMessage(), null);
        } catch (IllegalStateException ex_nv) {
            return new PhanHoiBauCu<>(409, false, ex_nv.getMessage(), null);
        } catch (Exception ex_khac) {
            return new PhanHoiBauCu<>(500, false, "Lỗi hệ thống khi chuyển trạng thái cuộc bầu cử", null);
        }
    }
}
