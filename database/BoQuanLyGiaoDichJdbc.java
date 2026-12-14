package database;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.Objects;
import java.util.TimeZone;

/**
 * <<config>> Triển khai BoQuanLyGiaoDich trên JDBC MySQL 8.0 với commit/rollback an toàn.
 */
public final class BoQuanLyGiaoDichJdbc implements BoQuanLyGiaoDich {

    private final DataSource ds_ket_noi;

    public BoQuanLyGiaoDichJdbc(DataSource ds_ket_noi) {
        this.ds_ket_noi = Objects.requireNonNull(ds_ket_noi, "ds_ket_noi không được null");
    }

    public static Calendar lichUtc() {
        return Calendar.getInstance(TimeZone.getTimeZone("UTC"));
    }

    @Override
    public <T> T thucThiTrongGiaoDich(TacVuGiaoDich<T> tac_vu) {
        try (Connection conn_db = ds_ket_noi.getConnection()) {
            boolean tu_dong_luu_cu = conn_db.getAutoCommit();
            conn_db.setAutoCommit(false);
            try {
                T ket_qua = tac_vu.thucHien(() -> conn_db);
                conn_db.commit();
                return ket_qua;
            } catch (RuntimeException ex_runtime) {
                rollbackAnToan(conn_db, ex_runtime);
                throw ex_runtime;
            } catch (Exception ex_checked) {
                rollbackAnToan(conn_db, ex_checked);
                throw new IllegalStateException("Lỗi khi thực thi giao dịch cơ sở dữ liệu", ex_checked);
            } finally {
                try {
                    conn_db.setAutoCommit(tu_dong_luu_cu);
                } catch (SQLException ignored) {
                    // Bỏ qua khi đóng kết nối
                }
            }
        } catch (SQLException ex_sql) {
            throw new IllegalStateException("Lỗi kết nối cơ sở dữ liệu MySQL", ex_sql);
        }
    }

    @Override
    public <T> T thucThiChiDoc(TacVuGiaoDich<T> tac_vu) {
        try (Connection conn_db = ds_ket_noi.getConnection()) {
            boolean chi_doc_cu = conn_db.isReadOnly();
            conn_db.setReadOnly(true);
            try {
                return tac_vu.thucHien(() -> conn_db);
            } catch (RuntimeException ex_runtime) {
                throw ex_runtime;
            } catch (Exception ex_checked) {
                throw new IllegalStateException("Lỗi khi truy vấn cơ sở dữ liệu", ex_checked);
            } finally {
                try {
                    conn_db.setReadOnly(chi_doc_cu);
                } catch (SQLException ignored) {
                    // Bỏ qua khi đóng kết nối
                }
            }
        } catch (SQLException ex_sql) {
            throw new IllegalStateException("Lỗi kết nối cơ sở dữ liệu MySQL", ex_sql);
        }
    }

    private void rollbackAnToan(Connection conn_db, Throwable ex_goc) {
        try {
            conn_db.rollback();
        } catch (SQLException ex_rb) {
            ex_goc.addSuppressed(ex_rb);
        }
    }
}
