package baucu;

import account.BoKiemTraQuyen;
import account.QuyenHeThong;
import baucu.DuLieuBauCu.*;
import database.BoQuanLyGiaoDich;
import database.entity.CuocBauCu;
import database.entity.UngCuVien;
import database.repo.CuocBauCuRepo;
import database.repo.DangKyCuTriRepo;
import database.repo.DsCuTriHopLeRepo;
import database.repo.PhieuBauMaHoaRepo;
import database.repo.UngCuVienRepo;
import security.BoGhiNhatKyKiemToan;
import security.DichVuMatMaBauCu;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * <<control>> Xử lý UC3A: Tạo cuộc bầu cử (sinh key_bau_cu riêng), quản lý ứng cử viên,
 * xem thống kê kỳ bầu cử và điều chuyển trạng thái (CREATED -> OPEN -> CLOSED).
 */
public class DichVuQuanLyBauCu {

    private final BoQuanLyGiaoDich ql_giao_dich;
    private final CuocBauCuRepo repo_bau_cu;
    private final UngCuVienRepo repo_ung_cu_vien;
    private final DsCuTriHopLeRepo repo_ds_hop_le;
    private final DangKyCuTriRepo repo_dang_ky;
    private final PhieuBauMaHoaRepo repo_phieu;
    private final BoKiemTraQuyen bo_kiem_tra_quyen;
    private final DichVuMatMaBauCu dv_mat_ma;
    private final BoGhiNhatKyKiemToan bo_nhat_ky;

    public DichVuQuanLyBauCu(
            BoQuanLyGiaoDich ql_giao_dich,
            CuocBauCuRepo repo_bau_cu,
            UngCuVienRepo repo_ung_cu_vien,
            DsCuTriHopLeRepo repo_ds_hop_le,
            DangKyCuTriRepo repo_dang_ky,
            PhieuBauMaHoaRepo repo_phieu,
            BoKiemTraQuyen bo_kiem_tra_quyen,
            DichVuMatMaBauCu dv_mat_ma,
            BoGhiNhatKyKiemToan bo_nhat_ky
    ) {
        this.ql_giao_dich = Objects.requireNonNull(ql_giao_dich);
        this.repo_bau_cu = Objects.requireNonNull(repo_bau_cu);
        this.repo_ung_cu_vien = Objects.requireNonNull(repo_ung_cu_vien);
        this.repo_ds_hop_le = Objects.requireNonNull(repo_ds_hop_le);
        this.repo_dang_ky = Objects.requireNonNull(repo_dang_ky);
        this.repo_phieu = Objects.requireNonNull(repo_phieu);
        this.bo_kiem_tra_quyen = Objects.requireNonNull(bo_kiem_tra_quyen);
        this.dv_mat_ma = Objects.requireNonNull(dv_mat_ma);
        this.bo_nhat_ky = Objects.requireNonNull(bo_nhat_ky);
    }

    public ThongTinBauCu taoCuocBauCu(long id_admin_tao, YeuCauTaoBauCu yeu_cau) {
        kiemTraDuLieuTaoBauCu(yeu_cau);

        String loai_id_chuan = (yeu_cau.loai_id_yeu_cau() == null || yeu_cau.loai_id_yeu_cau().isBlank())
                ? "CCCD"
                : yeu_cau.loai_id_yeu_cau().trim().toUpperCase();

        String key_bau_cu_moi = dv_mat_ma.sinhKhoaBauCuBase64();

        return ql_giao_dich.thucThiTrongGiaoDich(phien_gd -> {
            bo_kiem_tra_quyen.kiemTraQuyen(phien_gd, id_admin_tao, QuyenHeThong.TAO_CUOC_BAU_CU);

            CuocBauCu bc_moi = repo_bau_cu.themMoi(
                    phien_gd,
                    yeu_cau.ten_tieu_de().trim(),
                    yeu_cau.mo_ta(),
                    loai_id_chuan,
                    key_bau_cu_moi,
                    yeu_cau.key_cong_khai_ky_mu().trim(),
                    yeu_cau.key_cong_khai_phieu().trim(),
                    yeu_cau.sl_nguong_k(),
                    yeu_cau.sl_manh_n(),
                    yeu_cau.t_bat_dau(),
                    yeu_cau.t_ket_thuc(),
                    id_admin_tao
            );

            bo_nhat_ky.ghiSuKien(
                    phien_gd,
                    bc_moi.id_bau_cu(),
                    "ELECTION_CREATED",
                    "id_bau_cu=" + bc_moi.id_bau_cu() + "|admin=" + id_admin_tao + "|loai_id=" + loai_id_chuan
            );
            return anhXaBauCu(bc_moi);
        });
    }

    public List<ThongTinUngCuVien> themDanhSachUngCuVien(
            long id_admin,
            long id_bau_cu,
            List<UngCuVienDauVao> ds_ucv_dau_vao
    ) {
        if (ds_ucv_dau_vao == null || ds_ucv_dau_vao.isEmpty()) {
            throw new IllegalArgumentException("Danh sách ứng cử viên không được rỗng");
        }

        return ql_giao_dich.thucThiTrongGiaoDich(phien_gd -> {
            bo_kiem_tra_quyen.kiemTraQuyen(phien_gd, id_admin, QuyenHeThong.TAO_CUOC_BAU_CU);

            CuocBauCu bc = repo_bau_cu.khoaVaTimTheoId(phien_gd, id_bau_cu)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy cuộc bầu cử id=" + id_bau_cu));
            if (!"CREATED".equals(bc.tt_bau_cu())) {
                throw new IllegalStateException("Chỉ được thêm ứng cử viên khi cuộc bầu cử ở trạng thái CREATED");
            }

            List<ThongTinUngCuVien> ds_ket_qua = new ArrayList<>();
            for (UngCuVienDauVao ucv : ds_ucv_dau_vao) {
                if (ucv.ma_ung_cu_vien() == null || ucv.ma_ung_cu_vien().isBlank()
                        || ucv.ten_ho_va_ten() == null || ucv.ten_ho_va_ten().isBlank()) {
                    throw new IllegalArgumentException("Mã ứng cử viên và họ tên không được để trống");
                }
                String ma_chuan = ucv.ma_ung_cu_vien().trim().toUpperCase();
                String ten_chuan = ucv.ten_ho_va_ten().trim().replaceAll("\\s+", " ");

                UngCuVien ucv_moi = repo_ung_cu_vien.themMoi(
                        phien_gd, id_bau_cu, ma_chuan, ten_chuan,
                        ucv.nhom_chuc_vu(), ucv.mo_ta_chuong_trinh(), ucv.sl_thu_tu()
                );
                ds_ket_qua.add(anhXaUngCuVien(ucv_moi));
            }

            bo_nhat_ky.ghiSuKien(
                    phien_gd,
                    id_bau_cu,
                    "CANDIDATES_ADDED",
                    "id_bau_cu=" + id_bau_cu + "|admin=" + id_admin + "|so_luong=" + ds_ket_qua.size()
            );
            return ds_ket_qua;
        });
    }

    public String capNhatTrangThaiBauCu(long id_admin, long id_bau_cu, String tt_moi_raw) {
        if (tt_moi_raw == null || tt_moi_raw.isBlank()) {
            throw new IllegalArgumentException("Trạng thái mới không được để trống");
        }
        String tt_moi = tt_moi_raw.trim().toUpperCase();

        return ql_giao_dich.thucThiTrongGiaoDich(phien_gd -> {
            bo_kiem_tra_quyen.kiemTraQuyen(phien_gd, id_admin, QuyenHeThong.MO_DONG_CUOC_BAU_CU);

            CuocBauCu bc = repo_bau_cu.khoaVaTimTheoId(phien_gd, id_bau_cu)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy cuộc bầu cử id=" + id_bau_cu));
            String tt_hien_tai = bc.tt_bau_cu();

            boolean hop_le = switch (tt_hien_tai) {
                case "CREATED" -> "OPEN".equals(tt_moi);
                case "OPEN" -> "CLOSED".equals(tt_moi);
                default -> false;
            };
            if (!hop_le) {
                if ("CLOSED".equals(tt_hien_tai) && "TALLIED".equals(tt_moi)) {
                    throw new IllegalStateException("Chuyển sang TALLIED phải thực hiện qua quy trình Kiểm phiếu (UC5A)");
                }
                throw new IllegalStateException("Không thể chuyển trạng thái từ " + tt_hien_tai + " sang " + tt_moi);
            }

            if ("OPEN".equals(tt_moi)) {
                if (repo_ung_cu_vien.demTheoBauCu(phien_gd, id_bau_cu) < 2) {
                    throw new IllegalStateException("Cuộc bầu cử cần ít nhất 2 ứng cử viên trước khi mở");
                }
                if (repo_ds_hop_le.demTheoBauCu(phien_gd, id_bau_cu) < 1) {
                    throw new IllegalStateException("Cuộc bầu cử cần có danh sách cử tri hợp lệ trước khi mở");
                }
            }

            repo_bau_cu.capNhatTrangThai(phien_gd, id_bau_cu, tt_moi);
            bo_nhat_ky.ghiSuKien(
                    phien_gd,
                    id_bau_cu,
                    "ELECTION_STATUS_CHANGED",
                    "id_bau_cu=" + id_bau_cu + "|admin=" + id_admin + "|tu=" + tt_hien_tai + "|sang=" + tt_moi
            );
            return tt_moi;
        });
    }

    public List<ThongTinBauCu> layDanhSachCuocBauCu(String loc_tt_bau_cu) {
        return ql_giao_dich.thucThiChiDoc(phien_gd ->
                repo_bau_cu.layTatCa(phien_gd, loc_tt_bau_cu).stream()
                        .map(this::anhXaBauCu)
                        .toList()
        );
    }

    public List<ThongTinUngCuVien> layDanhSachUngCuVien(long id_bau_cu) {
        return ql_giao_dich.thucThiChiDoc(phien_gd ->
                repo_ung_cu_vien.layTheoBauCu(phien_gd, id_bau_cu).stream()
                        .map(this::anhXaUngCuVien)
                        .toList()
        );
    }

    public ThongKeBauCu layThongKeBauCu(long id_bau_cu) {
        return ql_giao_dich.thucThiChiDoc(phien_gd -> new ThongKeBauCu(
                id_bau_cu,
                repo_ung_cu_vien.demTheoBauCu(phien_gd, id_bau_cu),
                repo_ds_hop_le.demTheoBauCu(phien_gd, id_bau_cu),
                repo_dang_ky.demTheoBauCu(phien_gd, id_bau_cu),
                repo_phieu.demTheoBauCu(phien_gd, id_bau_cu)
        ));
    }

    private ThongTinBauCu anhXaBauCu(CuocBauCu bc) {
        return new ThongTinBauCu(
                bc.id_bau_cu(),
                bc.ten_tieu_de(),
                bc.mo_ta(),
                bc.loai_id_yeu_cau(),
                bc.key_cong_khai_ky_mu(),
                bc.key_cong_khai_phieu(),
                bc.sl_nguong_k(),
                bc.sl_manh_n(),
                bc.t_bat_dau(),
                bc.t_ket_thuc(),
                bc.tt_bau_cu(),
                bc.id_nguoi_tao()
        );
    }

    private ThongTinUngCuVien anhXaUngCuVien(UngCuVien ucv) {
        return new ThongTinUngCuVien(
                ucv.id_ung_cu_vien(),
                ucv.id_bau_cu(),
                ucv.ma_ung_cu_vien(),
                ucv.ten_ho_va_ten(),
                ucv.nhom_chuc_vu(),
                ucv.mo_ta_chuong_trinh(),
                ucv.sl_thu_tu()
        );
    }

    private void kiemTraDuLieuTaoBauCu(YeuCauTaoBauCu yc) {
        if (yc == null || yc.ten_tieu_de() == null || yc.ten_tieu_de().isBlank()) {
            throw new IllegalArgumentException("Tiêu đề cuộc bầu cử không được để trống");
        }
        if (yc.key_cong_khai_ky_mu() == null || yc.key_cong_khai_ky_mu().isBlank()
                || yc.key_cong_khai_phieu() == null || yc.key_cong_khai_phieu().isBlank()) {
            throw new IllegalArgumentException("Thiếu khóa công khai ký mù hoặc khóa công khai phiếu bầu");
        }
        if (yc.sl_nguong_k() < 2 || yc.sl_manh_n() < yc.sl_nguong_k() || yc.sl_manh_n() > 255) {
            throw new IllegalArgumentException("Tham số ngưỡng Shamir không hợp lệ (2 <= sl_nguong_k <= sl_manh_n <= 255)");
        }
        if (yc.t_bat_dau() == null || yc.t_ket_thuc() == null || !yc.t_ket_thuc().isAfter(yc.t_bat_dau())) {
            throw new IllegalArgumentException("Thời gian kết thúc phải sau thời gian bắt đầu");
        }
    }
}
