package account;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * <<account>> Ánh xạ vai_tro ('VOTER', 'ADMIN', 'AUDITOR') sang tập quyền chi tiết.
 */
public final class BoPhanQuyenVaiTro {

    private static final Map<String, Set<QuyenHeThong>> BANG_QUYEN_THEO_VAI_TRO = Map.of(
            "VOTER", Collections.unmodifiableSet(EnumSet.of(
                    QuyenHeThong.XAC_THUC_ID_BAU_CU,
                    QuyenHeThong.BO_PHIEU_AN_DANH,
                    QuyenHeThong.TRA_CUU_BIEN_NHAN,
                    QuyenHeThong.XEM_KET_QUA_BAU_CU
            )),
            "ADMIN", Collections.unmodifiableSet(EnumSet.of(
                    QuyenHeThong.XEM_DANH_SACH_NGUOI_DUNG,
                    QuyenHeThong.CAP_NHAT_VAI_TRO,
                    QuyenHeThong.CAP_NHAT_TRANG_THAI_HOAT_DONG,
                    QuyenHeThong.TAO_CUOC_BAU_CU,
                    QuyenHeThong.MO_DONG_CUOC_BAU_CU,
                    QuyenHeThong.NHAP_DS_CU_TRI_HOP_LE,
                    QuyenHeThong.THAM_GIA_KIEM_PHIEU,
                    QuyenHeThong.XEM_KET_QUA_BAU_CU,
                    QuyenHeThong.XEM_NHAT_KY_KIEM_TOAN,
                    QuyenHeThong.KIEM_CHUNG_NHAT_KY,
                    QuyenHeThong.TRA_CUU_BIEN_NHAN
            )),
            "AUDITOR", Collections.unmodifiableSet(EnumSet.of(
                    QuyenHeThong.XEM_NHAT_KY_KIEM_TOAN,
                    QuyenHeThong.KIEM_CHUNG_NHAT_KY,
                    QuyenHeThong.THAM_GIA_KIEM_PHIEU,
                    QuyenHeThong.XEM_KET_QUA_BAU_CU,
                    QuyenHeThong.TRA_CUU_BIEN_NHAN
            ))
    );

    private BoPhanQuyenVaiTro() {}

    public static Set<QuyenHeThong> layTapQuyen(String vai_tro) {
        if (vai_tro == null) {
            return Collections.emptySet();
        }
        return BANG_QUYEN_THEO_VAI_TRO.getOrDefault(vai_tro.trim().toUpperCase(), Collections.emptySet());
    }

    public static boolean coQuyen(String vai_tro, QuyenHeThong quyen_can_kiem_tra) {
        return layTapQuyen(vai_tro).contains(quyen_can_kiem_tra);
    }
}
