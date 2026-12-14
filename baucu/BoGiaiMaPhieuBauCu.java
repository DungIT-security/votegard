package baucu;

import baucu.DuLieuKiemPhieu.PhieuDaGiaiMa;
import database.entity.PhieuBauMaHoa;

import java.util.List;

/**
 * <<boundary>> Giao diện giải mã danh sách lá phiếu mã hóa trong quy trình kiểm phiếu (UC5A).
 */
public interface BoGiaiMaPhieuBauCu {

    List<PhieuDaGiaiMa> giaiMaDanhSachPhieu(
            long id_bau_cu,
            String key_bau_cu,
            List<PhieuBauMaHoa> ds_phieu_ma_hoa
    );
}
