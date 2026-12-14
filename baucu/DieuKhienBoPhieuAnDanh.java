package baucu;

import baucu.DuLieuBoPhieu.*;

import java.util.Objects;

/**
 * <<boundary / control>> Điều phối yêu cầu xác thực ID, nộp phiếu ẩn danh và tra cứu biên nhận (UC4).
 */
public class DieuKhienBoPhieuAnDanh {

    public record PhanHoiBoPhieu<T>(
            int ma_trang_thai,
            boolean thanh_cong,
            String thong_bao,
            T du_lieu
    ) {}

    private final DichVuBoPhieuAnDanh dv_bo_phieu;

    public DieuKhienBoPhieuAnDanh(DichVuBoPhieuAnDanh dv_bo_phieu) {
        this.dv_bo_phieu = Objects.requireNonNull(dv_bo_phieu, "dv_bo_phieu không được null");
    }

    public PhanHoiBoPhieu<KetQuaCapTokenAnDanh> xuLyXacThucId(
            long id_nguoi_dung_req,
            long id_bau_cu_req,
            String id_cu_tri_req
    ) {
        try {
            var kq = dv_bo_phieu.xacThucVaCapTokenAnDanh(id_nguoi_dung_req, id_bau_cu_req, id_cu_tri_req);
            return new PhanHoiBoPhieu<>(200, true, "Xác thực CCCD/ID và cấp token ẩn danh thành công", kq);
        } catch (IllegalArgumentException ex_dl) {
            return new PhanHoiBoPhieu<>(400, false, ex_dl.getMessage(), null);
        } catch (SecurityException ex_bm) {
            return new PhanHoiBoPhieu<>(403, false, ex_bm.getMessage(), null);
        } catch (IllegalStateException ex_trung) {
            return new PhanHoiBoPhieu<>(409, false, ex_trung.getMessage(), null);
        } catch (Exception ex_khac) {
            return new PhanHoiBoPhieu<>(500, false, "Lỗi hệ thống khi xác thực CCCD/ID", null);
        }
    }

    public PhanHoiBoPhieu<KetQuaNopPhieu> xuLyNopPhieu(
            long id_nguoi_dung_req,
            long id_bau_cu_req,
            String token_an_danh_req,
            String nd_phieu_ma_hoa_req
    ) {
        try {
            var kq = dv_bo_phieu.nopPhieuBauAnDanh(
                    id_nguoi_dung_req, id_bau_cu_req, token_an_danh_req, nd_phieu_ma_hoa_req
            );
            return new PhanHoiBoPhieu<>(201, true, "Nộp phiếu bầu ẩn danh thành công", kq);
        } catch (IllegalArgumentException ex_dl) {
            return new PhanHoiBoPhieu<>(400, false, ex_dl.getMessage(), null);
        } catch (SecurityException ex_bm) {
            return new PhanHoiBoPhieu<>(401, false, ex_bm.getMessage(), null);
        } catch (IllegalStateException ex_trung) {
            return new PhanHoiBoPhieu<>(409, false, ex_trung.getMessage(), null);
        } catch (Exception ex_khac) {
            return new PhanHoiBoPhieu<>(500, false, "Lỗi hệ thống khi ghi nhận phiếu bầu", null);
        }
    }

    public PhanHoiBoPhieu<KetQuaNopPhieu> xuLyMaHoaVaNopPhieu(
            long id_nguoi_dung_req,
            long id_bau_cu_req,
            String token_an_danh_req,
            long id_ung_cu_vien_req
    ) {
        try {
            var kq = dv_bo_phieu.maHoaVaNopPhieu(
                    id_nguoi_dung_req, id_bau_cu_req, token_an_danh_req, id_ung_cu_vien_req
            );
            return new PhanHoiBoPhieu<>(201, true, "Mã hóa và nộp phiếu bầu ẩn danh thành công", kq);
        } catch (IllegalArgumentException ex_dl) {
            return new PhanHoiBoPhieu<>(400, false, ex_dl.getMessage(), null);
        } catch (SecurityException ex_bm) {
            return new PhanHoiBoPhieu<>(401, false, ex_bm.getMessage(), null);
        } catch (IllegalStateException ex_trung) {
            return new PhanHoiBoPhieu<>(409, false, ex_trung.getMessage(), null);
        } catch (Exception ex_khac) {
            return new PhanHoiBoPhieu<>(500, false, "Lỗi hệ thống khi mã hóa và nộp phiếu", null);
        }
    }

    public PhanHoiBoPhieu<KetQuaTraCuuBienNhan> xuLyTraCuuBienNhan(String hash_bien_nhan_req) {
        try {
            var kq = dv_bo_phieu.traCuuBienNhan(hash_bien_nhan_req);
            return new PhanHoiBoPhieu<>(kq.ton_tai() ? 200 : 404, kq.ton_tai(), kq.thong_diep(), kq);
        } catch (IllegalArgumentException ex_dl) {
            return new PhanHoiBoPhieu<>(400, false, ex_dl.getMessage(), null);
        } catch (Exception ex_khac) {
            return new PhanHoiBoPhieu<>(500, false, "Lỗi hệ thống khi tra cứu biên nhận", null);
        }
    }
}
