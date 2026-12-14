package baucu;

import account.BoKiemTraQuyen;
import account.QuyenHeThong;
import baucu.DuLieuBoPhieu.*;
import database.BoQuanLyGiaoDich;
import database.entity.CuocBauCu;
import database.entity.DangKyCuTri;
import database.entity.PhieuBauMaHoa;
import database.entity.UngCuVien;
import database.repo.CuocBauCuRepo;
import database.repo.DangKyCuTriRepo;
import database.repo.DsCuTriHopLeRepo;
import database.repo.PhieuBauMaHoaRepo;
import database.repo.TokenDaDungRepo;
import database.repo.UngCuVienRepo;
import security.BoGhiNhatKyKiemToan;
import security.DichVuMatMaBauCu;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.Optional;

/**
 * <<control>> Xử lý UC4:
 * - UC4A: Xác thực CCCD/ID với danh sách hợp lệ & cấp token ẩn danh tách danh tính
 * - UC4B: Mã hóa & nộp phiếu bầu ẩn danh + chống phát lại (`token_da_dung`)
 * - UC4C: Tra cứu biên nhận xác minh phiếu bầu (`hash_bien_nhan`)
 */
public class DichVuBoPhieuAnDanh {

    private final BoQuanLyGiaoDich ql_giao_dich;
    private final CuocBauCuRepo repo_bau_cu;
    private final DsCuTriHopLeRepo repo_ds_hop_le;
    private final DangKyCuTriRepo repo_dang_ky;
    private final UngCuVienRepo repo_ung_cu_vien;
    private final PhieuBauMaHoaRepo repo_phieu;
    private final TokenDaDungRepo repo_token_da_dung;
    private final BoKiemTraQuyen bo_kiem_tra_quyen;
    private final DichVuMatMaBauCu dv_mat_ma;
    private final BoGhiNhatKyKiemToan bo_nhat_ky;

    public DichVuBoPhieuAnDanh(
            BoQuanLyGiaoDich ql_giao_dich,
            CuocBauCuRepo repo_bau_cu,
            DsCuTriHopLeRepo repo_ds_hop_le,
            DangKyCuTriRepo repo_dang_ky,
            UngCuVienRepo repo_ung_cu_vien,
            PhieuBauMaHoaRepo repo_phieu,
            TokenDaDungRepo repo_token_da_dung,
            BoKiemTraQuyen bo_kiem_tra_quyen,
            DichVuMatMaBauCu dv_mat_ma,
            BoGhiNhatKyKiemToan bo_nhat_ky
    ) {
        this.ql_giao_dich = Objects.requireNonNull(ql_giao_dich);
        this.repo_bau_cu = Objects.requireNonNull(repo_bau_cu);
        this.repo_ds_hop_le = Objects.requireNonNull(repo_ds_hop_le);
        this.repo_dang_ky = Objects.requireNonNull(repo_dang_ky);
        this.repo_ung_cu_vien = Objects.requireNonNull(repo_ung_cu_vien);
        this.repo_phieu = Objects.requireNonNull(repo_phieu);
        this.repo_token_da_dung = Objects.requireNonNull(repo_token_da_dung);
        this.bo_kiem_tra_quyen = Objects.requireNonNull(bo_kiem_tra_quyen);
        this.dv_mat_ma = Objects.requireNonNull(dv_mat_ma);
        this.bo_nhat_ky = Objects.requireNonNull(bo_nhat_ky);
    }

    public KetQuaCapTokenAnDanh xacThucVaCapTokenAnDanh(long id_nguoi_dung, long id_bau_cu, String id_cu_tri) {
        if (id_cu_tri == null || id_cu_tri.isBlank()) {
            throw new IllegalArgumentException("Mã định danh cử tri (CCCD/ID) không được để trống");
        }

        return ql_giao_dich.thucThiTrongGiaoDich(phien_gd -> {
            bo_kiem_tra_quyen.kiemTraQuyen(phien_gd, id_nguoi_dung, QuyenHeThong.XAC_THUC_ID_BAU_CU);

            CuocBauCu bc = repo_bau_cu.khoaVaTimTheoId(phien_gd, id_bau_cu)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy cuộc bầu cử id=" + id_bau_cu));
            kiemTraKyDangMo(bc);

            String hash_danh_tinh = dv_mat_ma.bamDanhTinhTheoKy(bc.key_bau_cu(), id_cu_tri);
            if (!repo_ds_hop_le.tonTaiHashDanhTinh(phien_gd, id_bau_cu, hash_danh_tinh)) {
                throw new SecurityException("Mã định danh (" + bc.loai_id_yeu_cau() + ") không nằm trong danh sách cử tri hợp lệ");
            }

            Optional<DangKyCuTri> dk_theo_hash = repo_dang_ky.khoaVaTimTheoBauCuVaHashDanhTinh(phien_gd, id_bau_cu, hash_danh_tinh);
            if (dk_theo_hash.isPresent() && dk_theo_hash.get().id_nguoi_dung() != id_nguoi_dung) {
                throw new IllegalStateException("Mã định danh này đã được xác thực bởi một tài khoản khác trong kỳ");
            }

            Instant t_nhan_token = Instant.now().truncatedTo(ChronoUnit.MICROS);
            Optional<DangKyCuTri> dk_hien_tai = repo_dang_ky.khoaVaTimTheoBauCuVaNguoiDung(phien_gd, id_bau_cu, id_nguoi_dung);

            long id_dang_ky;
            if (dk_hien_tai.isEmpty()) {
                DangKyCuTri dk_moi = repo_dang_ky.themMoi(
                        phien_gd, id_bau_cu, id_nguoi_dung, hash_danh_tinh, "TOKEN_ISSUED", t_nhan_token
                );
                id_dang_ky = dk_moi.id_dang_ky();
            } else {
                DangKyCuTri dk = dk_hien_tai.get();
                if (!"UNCLAIMED".equals(dk.tt_dang_ky())) {
                    throw new IllegalStateException("Tài khoản đã được cấp token hoặc đã hoàn tất bỏ phiếu trong kỳ này");
                }
                repo_dang_ky.capNhatDaCapToken(phien_gd, dk.id_dang_ky(), hash_danh_tinh, t_nhan_token);
                id_dang_ky = dk.id_dang_ky();
            }

            String token_an_danh = dv_mat_ma.phatHanhTokenAnDanh(id_bau_cu, bc.key_bau_cu());
            bo_nhat_ky.ghiSuKien(
                    phien_gd,
                    id_bau_cu,
                    "ID_VERIFIED",
                    "id_bau_cu=" + id_bau_cu + "|hash_dt=" + hash_danh_tinh.substring(0, 12) + "|tt=TOKEN_ISSUED"
            );

            return new KetQuaCapTokenAnDanh(id_dang_ky, id_bau_cu, token_an_danh, "TOKEN_ISSUED");
        });
    }

    public KetQuaNopPhieu nopPhieuBauAnDanh(
            long id_nguoi_dung,
            long id_bau_cu,
            String token_an_danh,
            String nd_phieu_ma_hoa
    ) {
        if (token_an_danh == null || token_an_danh.isBlank()) {
            throw new IllegalArgumentException("Token ẩn danh không được để trống");
        }
        if (nd_phieu_ma_hoa == null || nd_phieu_ma_hoa.isBlank()) {
            throw new IllegalArgumentException("Nội dung phiếu bầu mã hóa không được để trống");
        }
        String token_sach = token_an_danh.trim();
        String nd_ma_hoa_sach = nd_phieu_ma_hoa.trim();

        return ql_giao_dich.thucThiTrongGiaoDich(phien_gd -> {
            bo_kiem_tra_quyen.kiemTraQuyen(phien_gd, id_nguoi_dung, QuyenHeThong.BO_PHIEU_AN_DANH);

            CuocBauCu bc = repo_bau_cu.khoaVaTimTheoId(phien_gd, id_bau_cu)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy cuộc bầu cử id=" + id_bau_cu));
            kiemTraKyDangMo(bc);

            if (!dv_mat_ma.xacThucTokenAnDanh(id_bau_cu, bc.key_bau_cu(), token_sach)) {
                throw new SecurityException("Token ẩn danh không hợp lệ hoặc không thuộc kỳ bầu cử này");
            }

            DangKyCuTri dk = repo_dang_ky.khoaVaTimTheoBauCuVaNguoiDung(phien_gd, id_bau_cu, id_nguoi_dung)
                    .orElseThrow(() -> new SecurityException("Bạn chưa xác thực danh tính để nhận token cho kỳ bầu cử này"));
            if ("BALLOT_CAST".equals(dk.tt_dang_ky())) {
                throw new IllegalStateException("Tài khoản của bạn đã hoàn tất bỏ phiếu trong kỳ này");
            }
            if (!"TOKEN_ISSUED".equals(dk.tt_dang_ky())) {
                throw new IllegalStateException("Trạng thái đăng ký không hợp lệ để nộp phiếu: " + dk.tt_dang_ky());
            }

            Instant t_khoi_tron = dv_mat_ma.lamTronKhung15Phut(Instant.now());
            String hash_token = dv_mat_ma.sha256Hex(token_sach);
            String hash_bien_nhan = dv_mat_ma.tinhHashBienNhan(id_bau_cu, hash_token, nd_ma_hoa_sach, t_khoi_tron);

            // Chống phát lại trước khi ghi phiếu
            repo_token_da_dung.luuTokenDaDung(phien_gd, hash_token, id_bau_cu, t_khoi_tron);

            // Ghi phiếu tách biệt hoàn toàn khỏi danh tính
            PhieuBauMaHoa phieu_luu = repo_phieu.themMoi(
                    phien_gd, id_bau_cu, token_sach, nd_ma_hoa_sach, hash_bien_nhan, t_khoi_tron
            );

            // Ghi mốc t_khoi_tron để chống tương quan thời gian thực
            repo_dang_ky.capNhatDaNopPhieu(phien_gd, dk.id_dang_ky(), t_khoi_tron);

            bo_nhat_ky.ghiSuKien(
                    phien_gd,
                    id_bau_cu,
                    "BALLOT_CAST",
                    "id_bau_cu=" + id_bau_cu + "|bien_nhan=" + hash_bien_nhan + "|khoi=" + t_khoi_tron
            );

            return new KetQuaNopPhieu(
                    phieu_luu.id_phieu(),
                    id_bau_cu,
                    hash_bien_nhan,
                    t_khoi_tron
            );
        });
    }

    public KetQuaNopPhieu maHoaVaNopPhieu(
            long id_nguoi_dung,
            long id_bau_cu,
            String token_an_danh,
            long id_ung_cu_vien
    ) {
        String nd_ma_hoa = ql_giao_dich.thucThiChiDoc(phien_gd -> {
            CuocBauCu bc = repo_bau_cu.timTheoId(phien_gd, id_bau_cu)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy cuộc bầu cử id=" + id_bau_cu));
            boolean ucv_hop_le = repo_ung_cu_vien.layTheoBauCu(phien_gd, id_bau_cu).stream()
                    .map(UngCuVien::id_ung_cu_vien)
                    .anyMatch(id_ucv -> id_ucv == id_ung_cu_vien);
            if (!ucv_hop_le) {
                throw new IllegalArgumentException("Ứng cử viên được chọn không thuộc kỳ bầu cử này");
            }
            return dv_mat_ma.maHoaPhieuBau(id_bau_cu, bc.key_bau_cu(), id_ung_cu_vien);
        });
        return nopPhieuBauAnDanh(id_nguoi_dung, id_bau_cu, token_an_danh, nd_ma_hoa);
    }

    public KetQuaTraCuuBienNhan traCuuBienNhan(String hash_bien_nhan_raw) {
        if (hash_bien_nhan_raw == null || hash_bien_nhan_raw.isBlank()) {
            throw new IllegalArgumentException("Mã biên nhận không được để trống");
        }
        String hash_sach = hash_bien_nhan_raw.trim().toLowerCase();
        return ql_giao_dich.thucThiChiDoc(phien_gd -> repo_phieu.timTheoHashBienNhan(phien_gd, hash_sach)
                .map(p -> new KetQuaTraCuuBienNhan(
                        true,
                        p.id_bau_cu(),
                        p.hash_bien_nhan(),
                        p.t_khoi_tron(),
                        "Biên nhận hợp lệ: lá phiếu mã hóa đã được ghi nhận trong hòm phiếu ẩn danh"
                ))
                .orElse(new KetQuaTraCuuBienNhan(
                        false,
                        0L,
                        hash_sach,
                        null,
                        "Không tìm thấy biên nhận này trong hòm phiếu"
                )));
    }

    public TrangThaiDangKyCuTri layTrangThaiCuTriTrongKy(long id_nguoi_dung, long id_bau_cu) {
        return ql_giao_dich.thucThiChiDoc(phien_gd -> repo_dang_ky.timTheoBauCuVaNguoiDung(phien_gd, id_bau_cu, id_nguoi_dung)
                .map(dk -> new TrangThaiDangKyCuTri(
                        dk.id_bau_cu(),
                        dk.id_nguoi_dung(),
                        dk.tt_dang_ky(),
                        dk.t_nhan_token(),
                        dk.t_nop_phieu()
                ))
                .orElse(new TrangThaiDangKyCuTri(id_bau_cu, id_nguoi_dung, "UNCLAIMED", null, null)));
    }

    private void kiemTraKyDangMo(CuocBauCu bc) {
        if (!"OPEN".equals(bc.tt_bau_cu())) {
            throw new IllegalStateException("Cuộc bầu cử hiện không ở trạng thái OPEN (hiện tại: " + bc.tt_bau_cu() + ")");
        }
        if (bc.t_ket_thuc() != null && Instant.now().isAfter(bc.t_ket_thuc())) {
            throw new IllegalStateException("Cuộc bầu cử đã hết thời gian bỏ phiếu");
        }
    }
}
