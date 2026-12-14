package database.bonho;

import database.PhienGiaoDich;
import database.entity.NguoiDung;
import database.repo.NguoiDungRepo;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * <<repository>> Triển khai bộ nhớ cho bảng `nguoi_dung`.
 */
public class NguoiDungBoNho implements NguoiDungRepo {

    private final KhoDuLieuBoNho kho_du_lieu;

    public NguoiDungBoNho(KhoDuLieuBoNho kho_du_lieu) {
        this.kho_du_lieu = kho_du_lieu;
    }

    @Override
    public NguoiDung themMoi(
            PhienGiaoDich phien_gd,
            String ten_dang_nhap,
            String email,
            String hash_mk,
            String ten_ho_va_ten,
            String vai_tro,
            boolean tt_hoat_dong
    ) {
        boolean trung = kho_du_lieu.bang_nguoi_dung.values().stream()
                .anyMatch(nd -> nd.email().equalsIgnoreCase(email) || nd.ten_dang_nhap().equalsIgnoreCase(ten_dang_nhap));
        if (trung) {
            throw new IllegalStateException("Email này đã được đăng ký tài khoản");
        }
        long id_moi = kho_du_lieu.seq_nguoi_dung.incrementAndGet();
        Instant t_now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        NguoiDung nd_moi = new NguoiDung(id_moi, ten_dang_nhap, email, hash_mk, ten_ho_va_ten, vai_tro, tt_hoat_dong, t_now, t_now);
        kho_du_lieu.bang_nguoi_dung.put(id_moi, nd_moi);
        return nd_moi;
    }

    @Override
    public Optional<NguoiDung> timTheoEmail(PhienGiaoDich phien_gd, String email) {
        return kho_du_lieu.bang_nguoi_dung.values().stream()
                .filter(nd -> nd.email().equalsIgnoreCase(email))
                .findFirst();
    }

    @Override
    public Optional<NguoiDung> timTheoId(PhienGiaoDich phien_gd, long id_nguoi_dung) {
        return Optional.ofNullable(kho_du_lieu.bang_nguoi_dung.get(id_nguoi_dung));
    }

    @Override
    public Optional<NguoiDung> khoaVaTimTheoId(PhienGiaoDich phien_gd, long id_nguoi_dung) {
        return timTheoId(phien_gd, id_nguoi_dung);
    }

    @Override
    public List<NguoiDung> timDanhSach(PhienGiaoDich phien_gd, String loc_vai_tro, Boolean loc_tt_hoat_dong) {
        return kho_du_lieu.bang_nguoi_dung.values().stream()
                .filter(nd -> loc_vai_tro == null || loc_vai_tro.isBlank() || nd.vai_tro().equalsIgnoreCase(loc_vai_tro))
                .filter(nd -> loc_tt_hoat_dong == null || nd.tt_hoat_dong() == loc_tt_hoat_dong)
                .sorted(Comparator.comparingLong(NguoiDung::id_nguoi_dung))
                .toList();
    }

    @Override
    public void capNhatVaiTro(PhienGiaoDich phien_gd, long id_nguoi_dung, String vai_tro_moi) {
        NguoiDung nd_cu = kho_du_lieu.bang_nguoi_dung.get(id_nguoi_dung);
        if (nd_cu != null) {
            kho_du_lieu.bang_nguoi_dung.put(id_nguoi_dung, new NguoiDung(
                    nd_cu.id_nguoi_dung(), nd_cu.ten_dang_nhap(), nd_cu.email(), nd_cu.hash_mk(),
                    nd_cu.ten_ho_va_ten(), vai_tro_moi, nd_cu.tt_hoat_dong(),
                    nd_cu.t_tao(), Instant.now().truncatedTo(ChronoUnit.MICROS)
            ));
        }
    }

    @Override
    public void capNhatTrangThaiHoatDong(PhienGiaoDich phien_gd, long id_nguoi_dung, boolean tt_hoat_dong_moi) {
        NguoiDung nd_cu = kho_du_lieu.bang_nguoi_dung.get(id_nguoi_dung);
        if (nd_cu != null) {
            kho_du_lieu.bang_nguoi_dung.put(id_nguoi_dung, new NguoiDung(
                    nd_cu.id_nguoi_dung(), nd_cu.ten_dang_nhap(), nd_cu.email(), nd_cu.hash_mk(),
                    nd_cu.ten_ho_va_ten(), nd_cu.vai_tro(), tt_hoat_dong_moi,
                    nd_cu.t_tao(), Instant.now().truncatedTo(ChronoUnit.MICROS)
            ));
        }
    }

    @Override
    public long demAdminHoatDongKhacKhoaHang(PhienGiaoDich phien_gd, long id_admin_loai_tru) {
        return kho_du_lieu.bang_nguoi_dung.values().stream()
                .filter(nd -> "ADMIN".equals(nd.vai_tro()) && nd.tt_hoat_dong() && nd.id_nguoi_dung() != id_admin_loai_tru)
                .count();
    }
}
