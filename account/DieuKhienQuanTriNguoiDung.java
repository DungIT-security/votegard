package account;

import java.util.List;
import java.util.Objects;

/**
 * <<boundary / control>> Tiếp nhận yêu cầu quản trị tài khoản của Admin (UC2).
 */
public class DieuKhienQuanTriNguoiDung {

    public record PhanHoiQuanTri<T>(
            int ma_trang_thai,
            boolean thanh_cong,
            String thong_bao,
            T du_lieu
    ) {}

    private final DichVuQuanTriNguoiDung dv_quan_tri;

    public DieuKhienQuanTriNguoiDung(DichVuQuanTriNguoiDung dv_quan_tri) {
        this.dv_quan_tri = Objects.requireNonNull(dv_quan_tri, "dv_quan_tri không được null");
    }

    public PhanHoiQuanTri<List<DichVuQuanTriNguoiDung.ThongTinQuyenNguoiDung>> xuLyLayDanhSach(
            long id_admin_req,
            String loc_vai_tro_req,
            Boolean loc_tt_hoat_dong_req
    ) {
        try {
            var ds_ket_qua = dv_quan_tri.layDanhSachNguoiDung(id_admin_req, loc_vai_tro_req, loc_tt_hoat_dong_req);
            return new PhanHoiQuanTri<>(200, true, "Lấy danh sách tài khoản thành công", ds_ket_qua);
        } catch (IllegalArgumentException ex_dl) {
            return new PhanHoiQuanTri<>(400, false, ex_dl.getMessage(), null);
        } catch (SecurityException ex_quyen) {
            return new PhanHoiQuanTri<>(403, false, ex_quyen.getMessage(), null);
        } catch (Exception ex_khac) {
            return new PhanHoiQuanTri<>(500, false, "Lỗi hệ thống khi tải danh sách tài khoản", null);
        }
    }

    public PhanHoiQuanTri<DichVuQuanTriNguoiDung.ThongTinQuyenNguoiDung> xuLyDoiVaiTro(
            long id_admin_req,
            long id_nguoi_dung_req,
            String vai_tro_moi_req
    ) {
        try {
            var ket_qua = dv_quan_tri.capNhatVaiTro(id_admin_req, id_nguoi_dung_req, vai_tro_moi_req);
            return new PhanHoiQuanTri<>(200, true, "Cập nhật vai trò thành công", ket_qua);
        } catch (IllegalArgumentException ex_dl) {
            return new PhanHoiQuanTri<>(400, false, ex_dl.getMessage(), null);
        } catch (SecurityException ex_quyen) {
            return new PhanHoiQuanTri<>(403, false, ex_quyen.getMessage(), null);
        } catch (IllegalStateException ex_nghiep_vu) {
            return new PhanHoiQuanTri<>(409, false, ex_nghiep_vu.getMessage(), null);
        } catch (Exception ex_khac) {
            return new PhanHoiQuanTri<>(500, false, "Lỗi hệ thống khi cập nhật vai trò", null);
        }
    }

    public PhanHoiQuanTri<DichVuQuanTriNguoiDung.ThongTinQuyenNguoiDung> xuLyDoiTrangThaiHoatDong(
            long id_admin_req,
            long id_nguoi_dung_req,
            boolean tt_hoat_dong_moi_req
    ) {
        try {
            var ket_qua = dv_quan_tri.capNhatTrangThaiHoatDong(id_admin_req, id_nguoi_dung_req, tt_hoat_dong_moi_req);
            return new PhanHoiQuanTri<>(200, true, "Cập nhật trạng thái hoạt động thành công", ket_qua);
        } catch (IllegalArgumentException ex_dl) {
            return new PhanHoiQuanTri<>(400, false, ex_dl.getMessage(), null);
        } catch (SecurityException ex_quyen) {
            return new PhanHoiQuanTri<>(403, false, ex_quyen.getMessage(), null);
        } catch (IllegalStateException ex_nghiep_vu) {
            return new PhanHoiQuanTri<>(409, false, ex_nghiep_vu.getMessage(), null);
        } catch (Exception ex_khac) {
            return new PhanHoiQuanTri<>(500, false, "Lỗi hệ thống khi cập nhật trạng thái hoạt động", null);
        }
    }
}
