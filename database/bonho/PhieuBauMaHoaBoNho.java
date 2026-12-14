package database.bonho;

import database.PhienGiaoDich;
import database.entity.PhieuBauMaHoa;
import database.repo.PhieuBauMaHoaRepo;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * <<repository>> Triển khai bộ nhớ cho bảng `phieu_bau_ma_hoa`.
 */
public class PhieuBauMaHoaBoNho implements PhieuBauMaHoaRepo {

    private final KhoDuLieuBoNho kho_du_lieu;

    public PhieuBauMaHoaBoNho(KhoDuLieuBoNho kho_du_lieu) {
        this.kho_du_lieu = kho_du_lieu;
    }

    @Override
    public PhieuBauMaHoa themMoi(
            PhienGiaoDich phien_gd,
            long id_bau_cu,
            String token_an_danh,
            String nd_phieu_ma_hoa,
            String hash_bien_nhan,
            Instant t_khoi_tron
    ) {
        boolean trung = kho_du_lieu.bang_phieu_ma_hoa.values().stream()
                .anyMatch(p -> p.token_an_danh().equals(token_an_danh) || p.hash_bien_nhan().equals(hash_bien_nhan));
        if (trung) {
            throw new IllegalStateException("Token ẩn danh hoặc biên nhận đã tồn tại trong hòm phiếu");
        }
        long id_moi = kho_du_lieu.seq_phieu.incrementAndGet();
        Instant t_now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        PhieuBauMaHoa phieu_moi = new PhieuBauMaHoa(id_moi, id_bau_cu, token_an_danh, nd_phieu_ma_hoa, hash_bien_nhan, t_khoi_tron, t_now);
        kho_du_lieu.bang_phieu_ma_hoa.put(id_moi, phieu_moi);
        return phieu_moi;
    }

    @Override
    public List<PhieuBauMaHoa> layTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu) {
        return kho_du_lieu.bang_phieu_ma_hoa.values().stream()
                .filter(p -> p.id_bau_cu() == id_bau_cu)
                .sorted(Comparator.comparingLong(PhieuBauMaHoa::id_phieu))
                .toList();
    }

    @Override
    public Optional<PhieuBauMaHoa> timTheoHashBienNhan(PhienGiaoDich phien_gd, String hash_bien_nhan) {
        return kho_du_lieu.bang_phieu_ma_hoa.values().stream()
                .filter(p -> p.hash_bien_nhan().equalsIgnoreCase(hash_bien_nhan))
                .findFirst();
    }

    @Override
    public long demTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu) {
        return kho_du_lieu.bang_phieu_ma_hoa.values().stream()
                .filter(p -> p.id_bau_cu() == id_bau_cu)
                .count();
    }
}
