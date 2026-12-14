package database.bonho;

import database.BoQuanLyGiaoDich;
import database.PhienGiaoDich;
import database.entity.CuTriHopLe;
import database.entity.CuocBauCu;
import database.entity.DangKyCuTri;
import database.entity.KetQuaKiemPhieu;
import database.entity.NguoiDung;
import database.entity.NhatKyKiemToan;
import database.entity.PhieuBauMaHoa;
import database.entity.TokenDaDung;
import database.entity.UngCuVien;

import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

/**
 * <<repository>> Kho dữ liệu bộ nhớ mô phỏng đầy đủ 9 bảng và ràng buộc của MySQL 8.0
 * để chạy trực tiếp giao diện Swing hoặc kiểm thử khi chưa kết nối MySQL Server.
 */
public final class KhoDuLieuBoNho implements BoQuanLyGiaoDich {

    final ReentrantLock khoa_giao_dich = new ReentrantLock();

    final AtomicLong seq_nguoi_dung = new AtomicLong(0);
    final AtomicLong seq_bau_cu = new AtomicLong(0);
    final AtomicLong seq_dang_ky = new AtomicLong(0);
    final AtomicLong seq_ds_hop_le = new AtomicLong(0);
    final AtomicLong seq_ung_cu_vien = new AtomicLong(0);
    final AtomicLong seq_phieu = new AtomicLong(0);
    final AtomicLong seq_nhat_ky = new AtomicLong(0);
    final AtomicLong seq_ket_qua = new AtomicLong(0);

    final Map<Long, NguoiDung> bang_nguoi_dung = new LinkedHashMap<>();
    final Map<Long, CuocBauCu> bang_cuoc_bau_cu = new LinkedHashMap<>();
    final Map<Long, DangKyCuTri> bang_dang_ky = new LinkedHashMap<>();
    final Map<Long, CuTriHopLe> bang_ds_hop_le = new LinkedHashMap<>();
    final Map<Long, UngCuVien> bang_ung_cu_vien = new LinkedHashMap<>();
    final Map<Long, PhieuBauMaHoa> bang_phieu_ma_hoa = new LinkedHashMap<>();
    final Map<String, TokenDaDung> bang_token_da_dung = new LinkedHashMap<>();
    final Map<Long, NhatKyKiemToan> bang_nhat_ky = new LinkedHashMap<>();
    final Map<Long, KetQuaKiemPhieu> bang_ket_qua = new LinkedHashMap<>();

    private static final PhienGiaoDich PHIEN_BO_NHO = new PhienGiaoDich() {
        @Override
        public Connection layKetNoiJdbc() {
            return null;
        }
    };

    @Override
    public <T> T thucThiTrongGiaoDich(TacVuGiaoDich<T> tac_vu) {
        khoa_giao_dich.lock();
        Map<Long, NguoiDung> sao_nd = new LinkedHashMap<>(bang_nguoi_dung);
        Map<Long, CuocBauCu> sao_bc = new LinkedHashMap<>(bang_cuoc_bau_cu);
        Map<Long, DangKyCuTri> sao_dk = new LinkedHashMap<>(bang_dang_ky);
        Map<Long, CuTriHopLe> sao_wl = new LinkedHashMap<>(bang_ds_hop_le);
        Map<Long, UngCuVien> sao_ucv = new LinkedHashMap<>(bang_ung_cu_vien);
        Map<Long, PhieuBauMaHoa> sao_phieu = new LinkedHashMap<>(bang_phieu_ma_hoa);
        Map<String, TokenDaDung> sao_tok = new LinkedHashMap<>(bang_token_da_dung);
        Map<Long, NhatKyKiemToan> sao_nk = new LinkedHashMap<>(bang_nhat_ky);
        Map<Long, KetQuaKiemPhieu> sao_kq = new LinkedHashMap<>(bang_ket_qua);
        try {
            return tac_vu.thucHien(PHIEN_BO_NHO);
        } catch (RuntimeException ex_rt) {
            khoiPhuc(sao_nd, sao_bc, sao_dk, sao_wl, sao_ucv, sao_phieu, sao_tok, sao_nk, sao_kq);
            throw ex_rt;
        } catch (Exception ex_ck) {
            khoiPhuc(sao_nd, sao_bc, sao_dk, sao_wl, sao_ucv, sao_phieu, sao_tok, sao_nk, sao_kq);
            throw new IllegalStateException("Lỗi khi thực thi giao dịch bộ nhớ", ex_ck);
        } finally {
            khoa_giao_dich.unlock();
        }
    }

    @Override
    public <T> T thucThiChiDoc(TacVuGiaoDich<T> tac_vu) {
        khoa_giao_dich.lock();
        try {
            return tac_vu.thucHien(PHIEN_BO_NHO);
        } catch (RuntimeException ex_rt) {
            throw ex_rt;
        } catch (Exception ex_ck) {
            throw new IllegalStateException("Lỗi khi truy vấn dữ liệu bộ nhớ", ex_ck);
        } finally {
            khoa_giao_dich.unlock();
        }
    }

    /**
     * Phục vụ kịch bản kiểm thử phát hiện sửa đổi trái phép bản ghi kiểm toán.
     */
    public void giaMaoSuKienNhatKyDeKiemThu(long id_nhat_ky, String loai_su_kien_gia) {
        khoa_giao_dich.lock();
        try {
            NhatKyKiemToan ban_ghi = bang_nhat_ky.get(id_nhat_ky);
            if (ban_ghi != null) {
                bang_nhat_ky.put(id_nhat_ky, new NhatKyKiemToan(
                        ban_ghi.id_nhat_ky(),
                        ban_ghi.id_bau_cu(),
                        loai_su_kien_gia,
                        ban_ghi.hash_du_lieu(),
                        ban_ghi.hash_truoc(),
                        ban_ghi.hash_hien_tai(),
                        ban_ghi.t_tao()
                ));
            }
        } finally {
            khoa_giao_dich.unlock();
        }
    }

    private void khoiPhuc(
            Map<Long, NguoiDung> sao_nd,
            Map<Long, CuocBauCu> sao_bc,
            Map<Long, DangKyCuTri> sao_dk,
            Map<Long, CuTriHopLe> sao_wl,
            Map<Long, UngCuVien> sao_ucv,
            Map<Long, PhieuBauMaHoa> sao_phieu,
            Map<String, TokenDaDung> sao_tok,
            Map<Long, NhatKyKiemToan> sao_nk,
            Map<Long, KetQuaKiemPhieu> sao_kq
    ) {
        bang_nguoi_dung.clear(); bang_nguoi_dung.putAll(sao_nd);
        bang_cuoc_bau_cu.clear(); bang_cuoc_bau_cu.putAll(sao_bc);
        bang_dang_ky.clear(); bang_dang_ky.putAll(sao_dk);
        bang_ds_hop_le.clear(); bang_ds_hop_le.putAll(sao_wl);
        bang_ung_cu_vien.clear(); bang_ung_cu_vien.putAll(sao_ucv);
        bang_phieu_ma_hoa.clear(); bang_phieu_ma_hoa.putAll(sao_phieu);
        bang_token_da_dung.clear(); bang_token_da_dung.putAll(sao_tok);
        bang_nhat_ky.clear(); bang_nhat_ky.putAll(sao_nk);
        bang_ket_qua.clear(); bang_ket_qua.putAll(sao_kq);
    }
}
