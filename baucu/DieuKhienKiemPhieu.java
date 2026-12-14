package baucu;

import baucu.DuLieuKiemPhieu.BaoCaoKiemPhieu;
import database.entity.DongKetQua;

import java.util.List;
import java.util.Objects;

/**
 * <<boundary / control>> Điều phối yêu cầu kiểm phiếu và xem kết quả bầu cử (UC5A).
 */
public class DieuKhienKiemPhieu {

    public record PhanHoiKiemPhieu<T>(
            int ma_trang_thai,
            boolean thanh_cong,
            String thong_bao,
            T du_lieu
    ) {}

    private final DichVuKiemPhieu dv_kiem_phieu;

    public DieuKhienKiemPhieu(DichVuKiemPhieu dv_kiem_phieu) {
        this.dv_kiem_phieu = Objects.requireNonNull(dv_kiem_phieu, "dv_kiem_phieu không được null");
    }

    public PhanHoiKiemPhieu<BaoCaoKiemPhieu> xuLyKiemPhieu(long id_nguoi_thuc_hien_req, long id_bau_cu_req) {
        try {
            var kq = dv_kiem_phieu.thucHienKiemPhieu(id_nguoi_thuc_hien_req, id_bau_cu_req);
            return new PhanHoiKiemPhieu<>(200, true, "Kiểm phiếu và tổng hợp kết quả thành công", kq);
        } catch (IllegalArgumentException ex_dl) {
            return new PhanHoiKiemPhieu<>(400, false, ex_dl.getMessage(), null);
        } catch (SecurityException ex_bm) {
            return new PhanHoiKiemPhieu<>(403, false, ex_bm.getMessage(), null);
        } catch (IllegalStateException ex_nv) {
            return new PhanHoiKiemPhieu<>(409, false, ex_nv.getMessage(), null);
        } catch (Exception ex_khac) {
            return new PhanHoiKiemPhieu<>(500, false, "Lỗi hệ thống khi thực hiện kiểm phiếu", null);
        }
    }

    public PhanHoiKiemPhieu<List<DongKetQua>> xuLyLayKetQua(long id_bau_cu_req) {
        try {
            var ds = dv_kiem_phieu.layKetQuaKiemPhieu(id_bau_cu_req);
            return new PhanHoiKiemPhieu<>(200, true, "Lấy kết quả kiểm phiếu thành công", ds);
        } catch (Exception ex_khac) {
            return new PhanHoiKiemPhieu<>(500, false, "Lỗi hệ thống khi truy vấn kết quả kiểm phiếu", null);
        }
    }
}
