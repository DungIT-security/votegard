package database;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.Objects;
import java.util.logging.Logger;

/**
 * <<config>> Tạo DataSource chuẩn JDBC cho MySQL 8.0 không phụ thuộc cứng vào lớp vendor khi biên dịch.
 */
public final class NguonDuLieuJdbc implements DataSource {

    private final CauHinhCSDL cau_hinh;
    private PrintWriter luong_log;
    private int thoi_gian_cho_giay = 5;

    public NguonDuLieuJdbc(CauHinhCSDL cau_hinh) {
        this.cau_hinh = Objects.requireNonNull(cau_hinh, "cau_hinh không được null");
    }

    public static boolean kiemTraSanSangDriverMySQL() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return true;
        } catch (ClassNotFoundException ex) {
            return false;
        }
    }

    @Override
    public Connection getConnection() throws SQLException {
        return getConnection(cau_hinh.ten_nguoi_dung(), cau_hinh.mat_khau());
    }

    @Override
    public Connection getConnection(String ten_nguoi_dung, String mat_khau) throws SQLException {
        try {
            Class.forName(cau_hinh.ten_driver());
        } catch (ClassNotFoundException ex_driver) {
            throw new SQLException("Không tìm thấy JDBC Driver: " + cau_hinh.ten_driver(), ex_driver);
        }
        DriverManager.setLoginTimeout(thoi_gian_cho_giay);
        return DriverManager.getConnection(cau_hinh.url_jdbc(), ten_nguoi_dung, mat_khau);
    }

    @Override
    public PrintWriter getLogWriter() {
        return luong_log;
    }

    @Override
    public void setLogWriter(PrintWriter out) {
        this.luong_log = out;
    }

    @Override
    public void setLoginTimeout(int giay) {
        this.thoi_gian_cho_giay = giay;
    }

    @Override
    public int getLoginTimeout() {
        return thoi_gian_cho_giay;
    }

    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        throw new SQLFeatureNotSupportedException("Không hỗ trợ getParentLogger");
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (iface.isInstance(this)) {
            return iface.cast(this);
        }
        throw new SQLException("Không hỗ trợ unwrap sang " + iface.getName());
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) {
        return iface.isInstance(this);
    }
}
