package database.bonho;

import database.PhienGiaoDich;
import database.entity.DangKyCuTri;
import database.repo.DangKyCuTriRepo;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * <<repository>> Triển khai bộ nhớ cho bảng `dang_ky_cu_tri`.
 */
public class DangKyCuTriBoNho implements DangKyCuTriRepo {

    private final KhoDuLieuBoNho kho_du_lieu;

    public DangKyCuTriBoNho(KhoDuLieuBoNho kho_du_lieu) {
        this.kho_du_lieu = kho_du_lieu;
    }

    @Override
    public Optional<DangKyCuTri> khoaVaTimTheoBauCuVaNguoiDung(PhienGiaoDich phien_gd, long id_bau_cu, long id_nguoi_dung) {
        return timTheoBauCuVaNguoiDung(phien_gd, id_bau_cu, id_nguoi_dung);
    }

    @Override
    public Optional<DangKyCuTri> khoaVaTimTheoBauCuVaHashDanhTinh(PhienGiaoDich phien_gd, long id_bau_cu, String hash_danh_tinh) {
        return kho_du_lieu.bang_dang_ky.values().stream()
                .filter(dk -> dk.id_bau_cu() == id_bau_cu && dk.hash_danh_tinh().equals(hash_danh_tinh))
                .findFirst();
    }

    @Override
    public Optional<DangKyCuTri> timTheoBauCuVaNguoiDung(PhienGiaoDich phien_gd, long id_bau_cu, long id_nguoi_dung) {
        return kho_du_lieu.bang_dang_ky.values().stream()
                .filter(dk -> dk.id_bau_cu() == id_bau_cu && dk.id_nguoi_dung() == id_nguoi_dung)
                .findFirst();
    }

    @Override
    public DangKyCuTri themMoi(
            PhienGiaoDich phien_gd,
            long id_bau_cu,
            long id_nguoi_dung,
            String hash_danh_tinh,
            String tt_dang_ky,
            Instant t_nhan_token
    ) {
        boolean trung_nd = timTheoBauCuVaNguoiDung(phien_gd, id_bau_cu, id_nguoi_dung).isPresent();
        boolean trung_hash = khoaVaTimTheoBauCuVaHashDanhTinh(phien_gd, id_bau_cu, hash_danh_tinh).isPresent();
        if (trung_nd || trung_hash) {
            throw new IllegalStateException("Tài khoản hoặc mã định danh này đã đăng ký trong kỳ bầu cử");
        }
        long id_moi = kho_du_lieu.seq_dang_ky.incrementAndGet();
        Instant t_now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        DangKyCuTri dk_moi = new DangKyCuTri(id_moi, id_bau_cu, id_nguoi_dung, hash_danh_tinh, tt_dang_ky, t_nhan_token, null, t_now, t_now);
        kho_du_lieu.bang_dang_ky.put(id_moi, dk_moi);
        return dk_moi;
    }

    @Override
    public void capNhatDaCapToken(PhienGiaoDich phien_gd, long id_dang_ky, String hash_danh_tinh, Instant t_nhan_token) {
        DangKyCuTri dk_cu = kho_du_lieu.bang_dang_ky.get(id_dang_ky);
        if (dk_cu != null) {
            kho_du_lieu.bang_dang_ky.put(id_dang_ky, new DangKyCuTri(
                    dk_cu.id_dang_ky(), dk_cu.id_bau_cu(), dk_cu.id_nguoi_dung(), hash_danh_tinh,
                    "TOKEN_ISSUED", t_nhan_token, dk_cu.t_nop_phieu(),
                    dk_cu.t_tao(), Instant.now().truncatedTo(ChronoUnit.MICROS)
            ));
        }
    }

    @Override
    public void capNhatDaNopPhieu(PhienGiaoDich phien_gd, long id_dang_ky, Instant t_nop_phieu) {
        DangKyCuTri dk_cu = kho_du_lieu.bang_dang_ky.get(id_dang_ky);
        if (dk_cu != null) {
            kho_du_lieu.bang_dang_ky.put(id_dang_ky, new DangKyCuTri(
                    dk_cu.id_dang_ky(), dk_cu.id_bau_cu(), dk_cu.id_nguoi_dung(), dk_cu.hash_danh_tinh(),
                    "BALLOT_CAST", dk_cu.t_nhan_token(), t_nop_phieu,
                    dk_cu.t_tao(), Instant.now().truncatedTo(ChronoUnit.MICROS)
            ));
        }
    }

    @Override
    public long demTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu) {
        return kho_du_lieu.bang_dang_ky.values().stream()
                .filter(dk -> dk.id_bau_cu() == id_bau_cu)
                .count();
    }
}
