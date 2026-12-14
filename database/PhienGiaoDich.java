package database;

import java.sql.Connection;

/**
 * <<config>> Đại diện cho một phiên giao dịch dữ liệu (JDBC Connection hoặc phiên bộ nhớ).
 */
public interface PhienGiaoDich {
    Connection layKetNoiJdbc();
}
