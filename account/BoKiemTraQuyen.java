package account;

import database.PhienGiaoDich;
import database.entity.NguoiDung;
import database.repo.NguoiDungRepo;

import java.util.Objects;

/**
 * <<account>> Thành phần dùng chung kiểm tra tài khoản hoạt động và phân quyền RBAC.
 */
public final class BoKiemTraQuyen {

    private final NguoiDungRepo repo_nguoi_dung;

    public BoKiemTraQuyen(NguoiDungRepo repo_nguoi_dung) {
        this.repo_nguoi_dung = Objects.requireNonNull(repo_nguoi_dung, "repo_nguoi_dung không được null");
    }

    public NguoiDung kiemTraQuyen(PhienGiaoDich phien_gd, long id_nguoi_dung, QuyenHeThong quyen_yeu_cau) {
        NguoiDung nd = repo_nguoi_dung.timTheoId(phien_gd, id_nguoi_dung)
                .orElseThrow(() -> new SecurityException("Tài khoản thực hiện thao tác không tồn tại"));
        if (!nd.tt_hoat_dong()) {
            throw new SecurityException("Tài khoản đang bị vô hiệu hóa");
        }
        if (!BoPhanQuyenVaiTro.coQuyen(nd.vai_tro(), quyen_yeu_cau)) {
            throw new SecurityException("Không đủ quyền thực hiện chức năng: " + quyen_yeu_cau);
        }
        return nd;
    }
}
