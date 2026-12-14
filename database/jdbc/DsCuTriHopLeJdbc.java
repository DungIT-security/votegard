package database.jdbc;

import database.PhienGiaoDich;
import database.entity.CuTriHopLe;
import database.repo.DsCuTriHopLeRepo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * <<repository>> Triển khai JDBC MySQL 8.0 cho bảng `ds_cu_tri_hop_le`.
 */
public class DsCuTriHopLeJdbc implements DsCuTriHopLeRepo {

    @Override
    public int themHangLoatBoQuaTrung(
            PhienGiaoDich phien_gd,
            long id_bau_cu,
            List<String> ds_hash_danh_tinh,
            String loai_nguon,
            String ma_tham_chieu_nguon,
            Long id_nguoi_nhap
    ) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_chen = """
                INSERT IGNORE INTO ds_cu_tri_hop_le (
                    id_bau_cu, hash_danh_tinh, loai_nguon, ma_tham_chieu_nguon, id_nguoi_nhap
                ) VALUES (?, ?, ?, ?, ?)
                """;
        int sl_them_moi = 0;
        try (PreparedStatement ps_chen = conn_db.prepareStatement(sql_chen)) {
            for (String hash_dt : ds_hash_danh_tinh) {
                ps_chen.setLong(1, id_bau_cu);
                ps_chen.setString(2, hash_dt);
                ps_chen.setString(3, loai_nguon);
                ps_chen.setString(4, ma_tham_chieu_nguon);
                if (id_nguoi_nhap != null) {
                    ps_chen.setLong(5, id_nguoi_nhap);
                } else {
                    ps_chen.setNull(5, Types.BIGINT);
                }
                ps_chen.addBatch();
            }
            int[] mang_kq = ps_chen.executeBatch();
            for (int so_dong : mang_kq) {
                if (so_dong > 0) {
                    sl_them_moi += so_dong;
                }
            }
            return sl_them_moi;
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi nhập danh sách cử tri hợp lệ", ex_sql);
        }
    }

    @Override
    public boolean tonTaiHashDanhTinh(PhienGiaoDich phien_gd, long id_bau_cu, String hash_danh_tinh) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_kt = "SELECT 1 FROM ds_cu_tri_hop_le WHERE id_bau_cu = ? AND hash_danh_tinh = ? LIMIT 1";
        try (PreparedStatement ps_kt = conn_db.prepareStatement(sql_kt)) {
            ps_kt.setLong(1, id_bau_cu);
            ps_kt.setString(2, hash_danh_tinh);
            try (ResultSet rs_kq = ps_kt.executeQuery()) {
                return rs_kq.next();
            }
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi kiểm tra danh sách cử tri hợp lệ", ex_sql);
        }
    }

    @Override
    public long demTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_dem = "SELECT COUNT(*) FROM ds_cu_tri_hop_le WHERE id_bau_cu = ?";
        try (PreparedStatement ps_dem = conn_db.prepareStatement(sql_dem)) {
            ps_dem.setLong(1, id_bau_cu);
            try (ResultSet rs_kq = ps_dem.executeQuery()) {
                return rs_kq.next() ? rs_kq.getLong(1) : 0L;
            }
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi đếm danh sách cử tri hợp lệ", ex_sql);
        }
    }

    @Override
    public List<CuTriHopLe> layTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_truy_van = """
                SELECT id_ds_hop_le, id_bau_cu, hash_danh_tinh, loai_nguon, ma_tham_chieu_nguon, id_nguoi_nhap, t_tao
                FROM ds_cu_tri_hop_le
                WHERE id_bau_cu = ?
                ORDER BY id_ds_hop_le ASC
                """;
        try (PreparedStatement ps_tim = conn_db.prepareStatement(sql_truy_van)) {
            ps_tim.setLong(1, id_bau_cu);
            List<CuTriHopLe> ds_kq = new ArrayList<>();
            try (ResultSet rs_kq = ps_tim.executeQuery()) {
                while (rs_kq.next()) {
                    ds_kq.add(new CuTriHopLe(
                            rs_kq.getLong("id_ds_hop_le"),
                            rs_kq.getLong("id_bau_cu"),
                            rs_kq.getString("hash_danh_tinh"),
                            rs_kq.getString("loai_nguon"),
                            rs_kq.getString("ma_tham_chieu_nguon"),
                            TienIchJdbc.layLongNullable(rs_kq, "id_nguoi_nhap"),
                            TienIchJdbc.layInstant(rs_kq, "t_tao")
                    ));
                }
            }
            return ds_kq;
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi đọc danh sách cử tri hợp lệ", ex_sql);
        }
    }
}
