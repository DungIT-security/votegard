package baucu;

import baucu.DuLieuKiemPhieu.PhieuDaGiaiMa;
import database.entity.PhieuBauMaHoa;
import security.DichVuMatMaBauCu;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * <<control>> Triển khai giải mã lá phiếu AES-256-GCM sử dụng `DichVuMatMaBauCu`.
 */
public class BoGiaiMaPhieuMacDinh implements BoGiaiMaPhieuBauCu {

    private final DichVuMatMaBauCu dv_mat_ma;

    public BoGiaiMaPhieuMacDinh(DichVuMatMaBauCu dv_mat_ma) {
        this.dv_mat_ma = Objects.requireNonNull(dv_mat_ma, "dv_mat_ma không được null");
    }

    @Override
    public List<PhieuDaGiaiMa> giaiMaDanhSachPhieu(
            long id_bau_cu,
            String key_bau_cu,
            List<PhieuBauMaHoa> ds_phieu_ma_hoa
    ) {
        List<PhieuDaGiaiMa> ds_giai_ma = new ArrayList<>(ds_phieu_ma_hoa.size());
        for (PhieuBauMaHoa phieu : ds_phieu_ma_hoa) {
            long id_ucv = dv_mat_ma.giaiMaPhieuBau(id_bau_cu, key_bau_cu, phieu.nd_phieu_ma_hoa());
            ds_giai_ma.add(new PhieuDaGiaiMa(phieu.id_phieu(), id_ucv));
        }
        return ds_giai_ma;
    }
}
