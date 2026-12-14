package baucu;

import account.BoKiemTraQuyen;
import account.QuyenHeThong;
import baucu.DuLieuBauCu.KetQuaNhapDanhSachHopLe;
import database.BoQuanLyGiaoDich;
import database.entity.CuocBauCu;
import database.repo.CuocBauCuRepo;
import database.repo.DsCuTriHopLeRepo;
import security.BoGhiNhatKyKiemToan;
import security.DichVuMatMaBauCu;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * <<control>> Xử lý UC3B (tách riêng từ UC3): Quản lý và nhập danh sách cử tri hợp lệ
 * từ File (`FILE_IMPORT`) hoặc API cơ quan (`AUTHORITY_API`), băm theo `key_bau_cu` riêng của kỳ.
 */
public class DichVuDanhSachHopLe {

    private static final Set<String> TAP_NGUON_HOP_LE = Set.of("FILE_IMPORT", "AUTHORITY_API");

    private final BoQuanLyGiaoDich ql_giao_dich;
    private final CuocBauCuRepo repo_bau_cu;
    private final DsCuTriHopLeRepo repo_ds_hop_le;
    private final BoKiemTraQuyen bo_kiem_tra_quyen;
    private final DichVuMatMaBauCu dv_mat_ma;
    private final BoGhiNhatKyKiemToan bo_nhat_ky;

    public DichVuDanhSachHopLe(
            BoQuanLyGiaoDich ql_giao_dich,
            CuocBauCuRepo repo_bau_cu,
            DsCuTriHopLeRepo repo_ds_hop_le,
            BoKiemTraQuyen bo_kiem_tra_quyen,
            DichVuMatMaBauCu dv_mat_ma,
            BoGhiNhatKyKiemToan bo_nhat_ky
    ) {
        this.ql_giao_dich = Objects.requireNonNull(ql_giao_dich);
        this.repo_bau_cu = Objects.requireNonNull(repo_bau_cu);
        this.repo_ds_hop_le = Objects.requireNonNull(repo_ds_hop_le);
        this.bo_kiem_tra_quyen = Objects.requireNonNull(bo_kiem_tra_quyen);
        this.dv_mat_ma = Objects.requireNonNull(dv_mat_ma);
        this.bo_nhat_ky = Objects.requireNonNull(bo_nhat_ky);
    }

    public KetQuaNhapDanhSachHopLe nhapDanhSachCuTriHopLe(
            long id_admin,
            long id_bau_cu,
            String loai_nguon_raw,
            String ma_tham_chieu_nguon,
            List<String> ds_id_tho
    ) {
        if (loai_nguon_raw == null || !TAP_NGUON_HOP_LE.contains(loai_nguon_raw.trim().toUpperCase())) {
            throw new IllegalArgumentException("loai_nguon chỉ chấp nhận FILE_IMPORT hoặc AUTHORITY_API");
        }
        if (ds_id_tho == null || ds_id_tho.isEmpty()) {
            throw new IllegalArgumentException("Danh sách CCCD/ID đầu vào không được rỗng");
        }
        String loai_nguon_chuan = loai_nguon_raw.trim().toUpperCase();

        Set<String> tap_id_sach = new LinkedHashSet<>();
        for (String id_raw : ds_id_tho) {
            if (id_raw != null && !id_raw.isBlank()) {
                tap_id_sach.add(id_raw.trim().replaceAll("\\s+", "").toUpperCase());
            }
        }
        if (tap_id_sach.isEmpty()) {
            throw new IllegalArgumentException("Không có mã CCCD/ID hợp lệ nào trong dữ liệu đầu vào");
        }

        return ql_giao_dich.thucThiTrongGiaoDich(phien_gd -> {
            bo_kiem_tra_quyen.kiemTraQuyen(phien_gd, id_admin, QuyenHeThong.NHAP_DS_CU_TRI_HOP_LE);

            CuocBauCu bc = repo_bau_cu.khoaVaTimTheoId(phien_gd, id_bau_cu)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy cuộc bầu cử id=" + id_bau_cu));
            if (!"CREATED".equals(bc.tt_bau_cu()) && !"OPEN".equals(bc.tt_bau_cu())) {
                throw new IllegalStateException("Chỉ được nhập danh sách cử tri khi cuộc bầu cử đang CREATED hoặc OPEN");
            }

            List<String> ds_hash = new ArrayList<>(tap_id_sach.size());
            for (String id_sach : tap_id_sach) {
                ds_hash.add(dv_mat_ma.bamDanhTinhTheoKy(bc.key_bau_cu(), id_sach));
            }

            int sl_them_moi = repo_ds_hop_le.themHangLoatBoQuaTrung(
                    phien_gd, id_bau_cu, ds_hash, loai_nguon_chuan, ma_tham_chieu_nguon, id_admin
            );

            bo_nhat_ky.ghiSuKien(
                    phien_gd,
                    id_bau_cu,
                    "WHITELIST_IMPORTED",
                    "id_bau_cu=" + id_bau_cu + "|nguon=" + loai_nguon_chuan
                            + "|doc_vao=" + tap_id_sach.size() + "|them_moi=" + sl_them_moi
            );

            return new KetQuaNhapDanhSachHopLe(
                    id_bau_cu,
                    loai_nguon_chuan,
                    ma_tham_chieu_nguon,
                    tap_id_sach.size(),
                    sl_them_moi
            );
        });
    }

    public List<String> tachDanhSachIdTuVanBan(String noi_dung_tho) {
        if (noi_dung_tho == null || noi_dung_tho.isBlank()) {
            return List.of();
        }
        List<String> ds_kq = new ArrayList<>();
        for (String phan : noi_dung_tho.split("[,;\\r\\n]+")) {
            String sach = phan.trim();
            if (!sach.isEmpty() && !sach.startsWith("#")) {
                ds_kq.add(sach);
            }
        }
        return ds_kq;
    }

    public long demSoCuTriHopLe(long id_bau_cu) {
        return ql_giao_dich.thucThiChiDoc(phien_gd -> repo_ds_hop_le.demTheoBauCu(phien_gd, id_bau_cu));
    }
}
