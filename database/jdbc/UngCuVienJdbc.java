package database.jdbc;

import database.PhienGiaoDich;
import database.entity.UngCuVien;
import database.repo.UngCuVienRepo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * <<repository>> Triển khai JDBC MySQL 8.0 cho bảng `ung_cu_vien`.
 */
public class UngCuVienJdbc implements UngCuVienRepo {

    @Override
    public UngCuVien themMoi(
            PhienGiaoDich phien_gd,
            long id_bau_cu,
            String ma_ung_cu_vien,
            String ten_ho_va_ten,
            String nhom_chuc_vu,
            String mo_ta_chuong_trinh,
            int sl_thu_tu
    ) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_chen = """
                INSERT INTO ung_cu_vien (
                    id_bau_cu, ma_ung_cu_vien, ten_ho_va_ten, nhom_chuc_vu, mo_ta_chuong_trinh, sl_thu_tu
                ) VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps_chen = conn_db.prepareStatement(sql_chen, Statement.RETURN_GENERATED_KEYS)) {
            ps_chen.setLong(1, id_bau_cu);
            ps_chen.setString(2, ma_ung_cu_vien);
            ps_chen.setString(3, ten_ho_va_ten);
            ps_chen.setString(4, nhom_chuc_vu);
            ps_chen.setString(5, mo_ta_chuong_trinh);
            ps_chen.setInt(6, sl_thu_tu);
            ps_chen.executeUpdate();

            try (ResultSet rs_khoa = ps_chen.getGeneratedKeys()) {
                if (!rs_khoa.next()) {
                    throw new SQLException("Không lấy được id_ung_cu_vien mới");
                }
                return new UngCuVien(
                        rs_khoa.getLong(1), id_bau_cu, ma_ung_cu_vien, ten_ho_va_ten,
                        nhom_chuc_vu, mo_ta_chuong_trinh, sl_thu_tu, Instant.now()
                );
            }
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Trùng mã ứng cử viên trong cùng cuộc bầu cử", ex_sql);
        }
    }

    @Override
    public List<UngCuVien> layTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_truy_van = """
                SELECT id_ung_cu_vien, id_bau_cu, ma_ung_cu_vien, ten_ho_va_ten,
                       nhom_chuc_vu, mo_ta_chuong_trinh, sl_thu_tu, t_tao
                FROM ung_cu_vien
                WHERE id_bau_cu = ?
                ORDER BY sl_thu_tu ASC, id_ung_cu_vien ASC
                """;
        try (PreparedStatement ps_tim = conn_db.prepareStatement(sql_truy_van)) {
            ps_tim.setLong(1, id_bau_cu);
            List<UngCuVien> ds_kq = new ArrayList<>();
            try (ResultSet rs_kq = ps_tim.executeQuery()) {
                while (rs_kq.next()) {
                    ds_kq.add(new UngCuVien(
                            rs_kq.getLong("id_ung_cu_vien"),
                            rs_kq.getLong("id_bau_cu"),
                            rs_kq.getString("ma_ung_cu_vien"),
                            rs_kq.getString("ten_ho_va_ten"),
                            rs_kq.getString("nhom_chuc_vu"),
                            rs_kq.getString("mo_ta_chuong_trinh"),
                            rs_kq.getInt("sl_thu_tu"),
                            TienIchJdbc.layInstant(rs_kq, "t_tao")
                    ));
                }
            }
            return ds_kq;
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi lấy danh sách ứng cử viên", ex_sql);
        }
    }

    @Override
    public long demTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_dem = "SELECT COUNT(*) FROM ung_cu_vien WHERE id_bau_cu = ?";
        try (PreparedStatement ps_dem = conn_db.prepareStatement(sql_dem)) {
            ps_dem.setLong(1, id_bau_cu);
            try (ResultSet rs_kq = ps_dem.executeQuery()) {
                return rs_kq.next() ? rs_kq.getLong(1) : 0L;
            }
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi đếm ứng cử viên", ex_sql);
        }
    }
}
