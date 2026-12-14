package baucu;

import account.BoKiemTraQuyen;
import account.QuyenHeThong;
import baucu.DuLieuKiemPhieu.*;
import database.BoQuanLyGiaoDich;
import database.entity.CuocBauCu;
import database.entity.DongKetQua;
import database.entity.KetQuaKiemPhieu;
import database.entity.PhieuBauMaHoa;
import database.entity.UngCuVien;
import database.repo.CuocBauCuRepo;
import database.repo.KetQuaKiemPhieuRepo;
import database.repo.PhieuBauMaHoaRepo;
import database.repo.TokenDaDungRepo;
import database.repo.UngCuVienRepo;
import security.BoGhiNhatKyKiemToan;
import security.DichVuMatMaBauCu;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * <<control>> Xử lý UC5A: Tổng hợp kết quả kiểm phiếu vào `ket_qua_kiem_phieu`,
 * chuyển trạng thái kỳ bầu cử sang `TALLIED`, ghi `nhat_ky_kiem_toan` và trả kết quả.
 */
public class DichVuKiemPhieu {

    private final BoQuanLyGiaoDich ql_giao_dich;
    private final CuocBauCuRepo repo_bau_cu;
    private final UngCuVienRepo repo_ung_cu_vien;
    private final PhieuBauMaHoaRepo repo_phieu;
    private final TokenDaDungRepo repo_token_da_dung;
    private final KetQuaKiemPhieuRepo repo_ket_qua;
    private final BoKiemTraQuyen bo_kiem_tra_quyen;
    private final DichVuMatMaBauCu dv_mat_ma;
    private final BoGhiNhatKyKiemToan bo_nhat_ky;
    private final BoGiaiMaPhieuBauCu bo_giai_ma_phieu;

    public DichVuKiemPhieu(
            BoQuanLyGiaoDich ql_giao_dich,
            CuocBauCuRepo repo_bau_cu,
            UngCuVienRepo repo_ung_cu_vien,
            PhieuBauMaHoaRepo repo_phieu,
            TokenDaDungRepo repo_token_da_dung,
            KetQuaKiemPhieuRepo repo_ket_qua,
            BoKiemTraQuyen bo_kiem_tra_quyen,
            DichVuMatMaBauCu dv_mat_ma,
            BoGhiNhatKyKiemToan bo_nhat_ky,
            BoGiaiMaPhieuBauCu bo_giai_ma_phieu
    ) {
        this.ql_giao_dich = Objects.requireNonNull(ql_giao_dich);
        this.repo_bau_cu = Objects.requireNonNull(repo_bau_cu);
        this.repo_ung_cu_vien = Objects.requireNonNull(repo_ung_cu_vien);
        this.repo_phieu = Objects.requireNonNull(repo_phieu);
        this.repo_token_da_dung = Objects.requireNonNull(repo_token_da_dung);
        this.repo_ket_qua = Objects.requireNonNull(repo_ket_qua);
        this.bo_kiem_tra_quyen = Objects.requireNonNull(bo_kiem_tra_quyen);
        this.dv_mat_ma = Objects.requireNonNull(dv_mat_ma);
        this.bo_nhat_ky = Objects.requireNonNull(bo_nhat_ky);
        this.bo_giai_ma_phieu = Objects.requireNonNull(bo_giai_ma_phieu);
    }

    public BaoCaoKiemPhieu thucHienKiemPhieu(long id_nguoi_thuc_hien, long id_bau_cu) {
        return ql_giao_dich.thucThiTrongGiaoDich(phien_gd -> {
            bo_kiem_tra_quyen.kiemTraQuyen(phien_gd, id_nguoi_thuc_hien, QuyenHeThong.THAM_GIA_KIEM_PHIEU);

            CuocBauCu ky_bau_cu = repo_bau_cu.khoaVaTimTheoId(phien_gd, id_bau_cu)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy cuộc bầu cử id=" + id_bau_cu));
            if (!"CLOSED".equals(ky_bau_cu.tt_bau_cu())) {
                throw new IllegalStateException(
                        "Chỉ có thể kiểm phiếu khi cuộc bầu cử đang ở trạng thái CLOSED (hiện tại: " + ky_bau_cu.tt_bau_cu() + ")"
                );
            }

            List<UngCuVien> ds_ucv = repo_ung_cu_vien.layTheoBauCu(phien_gd, id_bau_cu);
            if (ds_ucv.isEmpty()) {
                throw new IllegalStateException("Cuộc bầu cử không có ứng cử viên nào để kiểm phiếu");
            }

            Map<Long, UngCuVien> map_ucv = new LinkedHashMap<>();
            Map<Long, Long> bo_dem_phieu = new LinkedHashMap<>();
            for (UngCuVien ucv : ds_ucv) {
                map_ucv.put(ucv.id_ung_cu_vien(), ucv);
                bo_dem_phieu.put(ucv.id_ung_cu_vien(), 0L);
            }

            List<PhieuBauMaHoa> ds_phieu_ma_hoa = repo_phieu.layTheoBauCu(phien_gd, id_bau_cu);
            Set<String> tap_hash_token_da_dung = repo_token_da_dung.layTapHashTokenTheoBauCu(phien_gd, id_bau_cu);

            // Đối chiếu SHA-256(token_an_danh) với bảng token_da_dung
            List<PhieuBauMaHoa> ds_phieu_can_giai_ma = new ArrayList<>();
            for (PhieuBauMaHoa phieu : ds_phieu_ma_hoa) {
                String hash_token = dv_mat_ma.sha256Hex(phieu.token_an_danh());
                if (tap_hash_token_da_dung.contains(hash_token)) {
                    ds_phieu_can_giai_ma.add(phieu);
                }
            }

            List<PhieuDaGiaiMa> ds_phieu_da_giai_ma = bo_giai_ma_phieu.giaiMaDanhSachPhieu(
                    id_bau_cu, ky_bau_cu.key_bau_cu(), ds_phieu_can_giai_ma
            );

            Set<Long> tap_id_phieu_da_dem = new HashSet<>();
            long sl_phieu_hop_le = 0L;
            for (PhieuDaGiaiMa phieu_giai : ds_phieu_da_giai_ma) {
                if (!tap_id_phieu_da_dem.add(phieu_giai.id_phieu())) {
                    throw new IllegalStateException("Phát hiện trùng id_phieu khi giải mã: " + phieu_giai.id_phieu());
                }
                if (!bo_dem_phieu.containsKey(phieu_giai.id_ung_cu_vien())) {
                    throw new IllegalArgumentException("Phiếu chứa id_ung_cu_vien không thuộc kỳ bầu cử: " + phieu_giai.id_ung_cu_vien());
                }
                bo_dem_phieu.put(phieu_giai.id_ung_cu_vien(), bo_dem_phieu.get(phieu_giai.id_ung_cu_vien()) + 1L);
                sl_phieu_hop_le++;
            }

            Instant t_kiem_phieu = Instant.now().truncatedTo(ChronoUnit.MICROS);
            List<DongKetQua> ds_ket_qua = new ArrayList<>();
            for (Map.Entry<Long, Long> muc_dem : bo_dem_phieu.entrySet()) {
                long id_ucv = muc_dem.getKey();
                long sl_phieu = muc_dem.getValue();
                KetQuaKiemPhieu kq_luu = repo_ket_qua.luuHoacCapNhat(phien_gd, id_bau_cu, id_ucv, sl_phieu, t_kiem_phieu);
                UngCuVien ucv = map_ucv.get(id_ucv);
                ds_ket_qua.add(new DongKetQua(
                        kq_luu.id_ket_qua(),
                        id_bau_cu,
                        id_ucv,
                        ucv.ma_ung_cu_vien(),
                        ucv.ten_ho_va_ten(),
                        sl_phieu,
                        t_kiem_phieu
                ));
            }
            ds_ket_qua.sort((a, b) -> Long.compare(b.sl_phieu_bau(), a.sl_phieu_bau()));

            repo_bau_cu.capNhatTrangThai(phien_gd, id_bau_cu, "TALLIED");
            bo_nhat_ky.ghiSuKien(
                    phien_gd,
                    id_bau_cu,
                    "ELECTION_TALLIED",
                    "id_bau_cu=" + id_bau_cu + "|nguoi_kiem=" + id_nguoi_thuc_hien
                            + "|tong_phieu_ma_hoa=" + ds_phieu_ma_hoa.size()
                            + "|phieu_hop_le=" + sl_phieu_hop_le
            );

            return new BaoCaoKiemPhieu(
                    id_bau_cu,
                    "TALLIED",
                    ds_phieu_ma_hoa.size(),
                    sl_phieu_hop_le,
                    t_kiem_phieu,
                    ds_ket_qua
            );
        });
    }

    public List<DongKetQua> layKetQuaKiemPhieu(long id_bau_cu) {
        return ql_giao_dich.thucThiChiDoc(phien_gd -> repo_ket_qua.layKetQuaChiTietTheoBauCu(phien_gd, id_bau_cu));
    }
}
