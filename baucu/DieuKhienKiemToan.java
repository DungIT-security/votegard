package baucu;

import baucu.DuLieuKiemPhieu.KetQuaKiemChungNhatKy;
import database.entity.NhatKyKiemToan;

import java.util.List;
import java.util.Objects;

/**
 * <<boundary / control>> Điều phối yêu cầu xem nhật ký kiểm toán và kiểm chứng chuỗi băm (UC5B).
 */
public class DieuKhienKiemToan {

    public record PhanHoiKiemToan<T>(
            int ma_trang_thai,
            boolean thanh_cong,
            String thong_bao,
            T du_lieu
    ) {}

    private final DichVuKiemToan dv_kiem_toan;

    public DieuKhienKiemToan(DichVuKiemToan dv_kiem_toan) {
        this.dv_kiem_toan = Objects.requireNonNull(dv_kiem_toan, "dv_kiem_toan không được null");
    }

    public PhanHoiKiemToan<List<NhatKyKiemToan>> xuLyLayNhatKy(long id_nguoi_xem_req, Long id_bau_cu_loc_req) {
        try {
            var ds = dv_kiem_toan.layDanhSachNhatKy(id_nguoi_xem_req, id_bau_cu_loc_req);
            return new PhanHoiKiemToan<>(200, true, "Tải nhật ký kiểm toán thành công", ds);
        } catch (SecurityException ex_quyen) {
            return new PhanHoiKiemToan<>(403, false, ex_quyen.getMessage(), null);
        } catch (Exception ex_khac) {
            return new PhanHoiKiemToan<>(500, false, "Lỗi hệ thống khi tải nhật ký kiểm toán", null);
        }
    }

    public PhanHoiKiemToan<KetQuaKiemChungNhatKy> xuLyKiemChungChuoi() {
        try {
            var kq = dv_kiem_toan.kiemChungChuoiNhatKy();
            return new PhanHoiKiemToan<>(200, kq.chuoi_hop_le(), kq.thong_diep(), kq);
        } catch (Exception ex_khac) {
            return new PhanHoiKiemToan<>(500, false, "Lỗi hệ thống khi kiểm chứng chuỗi nhật ký", null);
        }
    }
}
