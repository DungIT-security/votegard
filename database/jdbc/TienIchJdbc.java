package database.jdbc;

import database.BoQuanLyGiaoDichJdbc;
import database.PhienGiaoDich;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * <<repository>> Tiện ích dùng chung cho các lớp JDBC MySQL 8.0.
 */
final class TienIchJdbc {

    private TienIchJdbc() {}

    static Connection layKetNoi(PhienGiaoDich phien_gd) {
        Connection conn_db = phien_gd != null ? phien_gd.layKetNoiJdbc() : null;
        if (conn_db == null) {
            throw new IllegalStateException("PhienGiaoDich không chứa JDBC Connection hợp lệ");
        }
        return conn_db;
    }

    static Instant layInstant(ResultSet rs_kq, String ten_cot) throws SQLException {
        Timestamp ts_gia_tri = rs_kq.getTimestamp(ten_cot, BoQuanLyGiaoDichJdbc.lichUtc());
        return ts_gia_tri != null ? ts_gia_tri.toInstant().truncatedTo(ChronoUnit.MICROS) : null;
    }

    static void datInstant(PreparedStatement ps_lenh, int vi_tri, Instant thoi_diem) throws SQLException {
        if (thoi_diem == null) {
            ps_lenh.setNull(vi_tri, Types.TIMESTAMP);
        } else {
            Instant thoi_diem_micro = thoi_diem.truncatedTo(ChronoUnit.MICROS);
            ps_lenh.setTimestamp(vi_tri, Timestamp.from(thoi_diem_micro), BoQuanLyGiaoDichJdbc.lichUtc());
        }
    }

    static Long layLongNullable(ResultSet rs_kq, String ten_cot) throws SQLException {
        long gia_tri = rs_kq.getLong(ten_cot);
        return rs_kq.wasNull() ? null : gia_tri;
    }

    static RuntimeException chuyenDoiLoiSql(String thong_bao, SQLException ex_sql) {
        if (ex_sql instanceof SQLIntegrityConstraintViolationException
                || "23000".equals(ex_sql.getSQLState())) {
            return new IllegalStateException(thong_bao + " (vi phạm ràng buộc dữ liệu/trùng lặp)", ex_sql);
        }
        return new IllegalStateException(thong_bao, ex_sql);
    }
}
