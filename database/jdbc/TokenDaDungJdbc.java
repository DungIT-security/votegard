package database.jdbc;

import database.PhienGiaoDich;
import database.repo.TokenDaDungRepo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * <<repository>> Triển khai JDBC MySQL 8.0 cho bảng `token_da_dung`.
 */
public class TokenDaDungJdbc implements TokenDaDungRepo {

    @Override
    public void luuTokenDaDung(PhienGiaoDich phien_gd, String hash_token, long id_bau_cu, Instant t_khoi_su_dung) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_chen = """
                INSERT INTO token_da_dung (hash_token, id_bau_cu, t_khoi_su_dung)
                VALUES (?, ?, ?)
                """;
        try (PreparedStatement ps_chen = conn_db.prepareStatement(sql_chen)) {
            ps_chen.setString(1, hash_token);
            ps_chen.setLong(2, id_bau_cu);
            TienIchJdbc.datInstant(ps_chen, 3, t_khoi_su_dung);
            ps_chen.executeUpdate();
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Token ẩn danh này đã được sử dụng trước đó (chống phát lại)", ex_sql);
        }
    }

    @Override
    public Set<String> layTapHashTokenTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_truy_van = "SELECT hash_token FROM token_da_dung WHERE id_bau_cu = ?";
        Set<String> tap_token = new HashSet<>();
        try (PreparedStatement ps_tim = conn_db.prepareStatement(sql_truy_van)) {
            ps_tim.setLong(1, id_bau_cu);
            try (ResultSet rs_kq = ps_tim.executeQuery()) {
                while (rs_kq.next()) {
                    tap_token.add(rs_kq.getString("hash_token"));
                }
            }
            return tap_token;
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi tải danh sách token đã dùng", ex_sql);
        }
    }
}
