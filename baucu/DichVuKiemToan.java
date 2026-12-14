package baucu;

import account.BoKiemTraQuyen;
import account.QuyenHeThong;
import baucu.DuLieuKiemPhieu.KetQuaKiemChungNhatKy;
import database.BoQuanLyGiaoDich;
import database.entity.NhatKyKiemToan;
import database.repo.NhatKyKiemToanRepo;
import security.BoGhiNhatKyKiemToan;

import java.util.List;
import java.util.Objects;

/**
 * <<control>> Xử lý UC5B (tách riêng từ UC5): Tra cứu nhật ký kiểm toán và
 * kiểm chứng toàn vẹn chuỗi băm từ bản ghi Genesis.
 */
public class DichVuKiemToan {

    private final BoQuanLyGiaoDich ql_giao_dich;
    private final NhatKyKiemToanRepo repo_nhat_ky;
    private final BoKiemTraQuyen bo_kiem_tra_quyen;
    private final BoGhiNhatKyKiemToan bo_nhat_ky;

    public DichVuKiemToan(
            BoQuanLyGiaoDich ql_giao_dich,
            NhatKyKiemToanRepo repo_nhat_ky,
            BoKiemTraQuyen bo_kiem_tra_quyen,
            BoGhiNhatKyKiemToan bo_nhat_ky
    ) {
        this.ql_giao_dich = Objects.requireNonNull(ql_giao_dich);
        this.repo_nhat_ky = Objects.requireNonNull(repo_nhat_ky);
        this.bo_kiem_tra_quyen = Objects.requireNonNull(bo_kiem_tra_quyen);
        this.bo_nhat_ky = Objects.requireNonNull(bo_nhat_ky);
    }

    public List<NhatKyKiemToan> layDanhSachNhatKy(long id_nguoi_xem, Long id_bau_cu_loc) {
        return ql_giao_dich.thucThiChiDoc(phien_gd -> {
            bo_kiem_tra_quyen.kiemTraQuyen(phien_gd, id_nguoi_xem, QuyenHeThong.XEM_NHAT_KY_KIEM_TOAN);
            if (id_bau_cu_loc == null) {
                return repo_nhat_ky.layTatCaTheoThuTu(phien_gd);
            }
            return repo_nhat_ky.layTheoBauCu(phien_gd, id_bau_cu_loc);
        });
    }

    public KetQuaKiemChungNhatKy kiemChungChuoiNhatKy() {
        return ql_giao_dich.thucThiChiDoc(phien_gd -> {
            List<NhatKyKiemToan> ds_ban_ghi = repo_nhat_ky.layTatCaTheoThuTu(phien_gd);
            String hash_truoc_ky_vong = BoGhiNhatKyKiemToan.HASH_GENESIS;
            int sl_da_kiem = 0;

            for (NhatKyKiemToan ban_ghi : ds_ban_ghi) {
                sl_da_kiem++;
                if (!hash_truoc_ky_vong.equalsIgnoreCase(ban_ghi.hash_truoc())) {
                    return new KetQuaKiemChungNhatKy(
                            false,
                            sl_da_kiem,
                            ban_ghi.id_nhat_ky(),
                            "Đứt gãy liên kết hash_truoc tại bản ghi id_nhat_ky=" + ban_ghi.id_nhat_ky()
                    );
                }

                String hash_tinh_lai = bo_nhat_ky.tinhHashMatXich(
                        ban_ghi.hash_truoc(),
                        ban_ghi.loai_su_kien(),
                        ban_ghi.hash_du_lieu(),
                        ban_ghi.t_tao()
                );
                if (!hash_tinh_lai.equalsIgnoreCase(ban_ghi.hash_hien_tai())) {
                    return new KetQuaKiemChungNhatKy(
                            false,
                            sl_da_kiem,
                            ban_ghi.id_nhat_ky(),
                            "Dữ liệu bị biến đổi hoặc hash_hien_tai không khớp tại id_nhat_ky=" + ban_ghi.id_nhat_ky()
                    );
                }
                hash_truoc_ky_vong = ban_ghi.hash_hien_tai();
            }

            return new KetQuaKiemChungNhatKy(
                    true,
                    sl_da_kiem,
                    null,
                    "Chuỗi nhật ký kiểm toán toàn vẹn (" + sl_da_kiem + " bản ghi)"
            );
        });
    }
}
