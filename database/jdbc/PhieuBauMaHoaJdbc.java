package database.jdbc;

import database.PhienGiaoDich;
import database.entity.PhieuBauMaHoa;
import database.repo.PhieuBauMaHoaRepo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * <<repository>> Triển khai JDBC MySQL 8.0 cho bảng `phieu_bau_ma_hoa`.
 */
public class PhieuBauMaHoaJdbc implements PhieuBauMaHoaRepo {

    @Override
    public PhieuBauMaHoa themMoi(
            PhienGiaoDich phien_gd,
            long id_bau_cu,
            String token_an_danh,
            String nd_phieu_ma_hoa,
            String hash_bien_nhan,
            Instant t_khoi_tron
    ) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_chen = """
                INSERT INTO phieu_bau_ma_hoa (
                    id_bau_cu, token_an_danh, nd_phieu_ma_hoa, hash_bien_nhan, t_khoi_tron
                ) VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps_chen = conn_db.prepareStatement(sql_chen, Statement.RETURN_GENERATED_KEYS)) {
            ps_chen.setLong(1, id_bau_cu);
            ps_chen.setString(2, token_an_danh);
            ps_chen.setString(3, nd_phieu_ma_hoa);
            ps_chen.setString(4, hash_bien_nhan);
            TienIchJdbc.datInstant(ps_chen, 5, t_khoi_tron);
            ps_chen.executeUpdate();

            try (ResultSet rs_khoa = ps_chen.getGeneratedKeys()) {
                if (!rs_khoa.next()) {
                    throw new SQLException("Không lấy được id_phieu mới");
                }
                return new PhieuBauMaHoa(
                        rs_khoa.getLong(1), id_bau_cu, token_an_danh,
                        nd_phieu_ma_hoa, hash_bien_nhan, t_khoi_tron, Instant.now()
                );
            }
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Token ẩn danh hoặc biên nhận đã tồn tại trong hòm phiếu", ex_sql);
        }
    }

    @Override
    public List<PhieuBauMaHoa> layTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_truy_van = """
                SELECT id_phieu, id_bau_cu, token_an_danh, nd_phieu_ma_hoa, hash_bien_nhan, t_khoi_tron, t_tao
                FROM phieu_bau_ma_hoa
                WHERE id_bau_cu = ?
                ORDER BY id_phieu ASC
                """;
        try (PreparedStatement ps_tim = conn_db.prepareStatement(sql_truy_van)) {
            ps_tim.setLong(1, id_bau_cu);
            List<PhieuBauMaHoa> ds_kq = new ArrayList<>();
            try (ResultSet rs_kq = ps_tim.executeQuery()) {
                while (rs_kq.next()) {
                    ds_kq.add(anhXa(rs_kq));
                }
            }
            return ds_kq;
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi đọc danh sách phiếu mã hóa", ex_sql);
        }
    }

    @Override
    public Optional<PhieuBauMaHoa> timTheoHashBienNhan(PhienGiaoDich phien_gd, String hash_bien_nhan) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_truy_van = """
                SELECT id_phieu, id_bau_cu, token_an_danh, nd_phieu_ma_hoa, hash_bien_nhan, t_khoi_tron, t_tao
                FROM phieu_bau_ma_hoa
                WHERE hash_bien_nhan = ?
                LIMIT 1
                """;
        try (PreparedStatement ps_tim = conn_db.prepareStatement(sql_truy_van)) {
            ps_tim.setString(1, hash_bien_nhan);
            try (ResultSet rs_kq = ps_tim.executeQuery()) {
                return rs_kq.next() ? Optional.of(anhXa(rs_kq)) : Optional.empty();
            }
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi tra cứu biên nhận phiếu bầu", ex_sql);
        }
    }

    @Override
    public long demTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_dem = "SELECT COUNT(*) FROM phieu_bau_ma_hoa WHERE id_bau_cu = ?";
        try (PreparedStatement ps_dem = conn_db.prepareStatement(sql_dem)) {
            ps_dem.setLong(1, id_bau_cu);
            try (ResultSet rs_kq = ps_dem.executeQuery()) {
                return rs_kq.next() ? rs_kq.getLong(1) : 0L;
            }
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi đếm phiếu bầu", ex_sql);
        }
    }

    private PhieuBauMaHoa anhXa(ResultSet rs_kq) throws SQLException {
        return new PhieuBauMaHoa(
                rs_kq.getLong("id_phieu"),
                rs_kq.getLong("id_bau_cu"),
                rs_kq.getString("token_an_danh"),
                rs_kq.getString("nd_phieu_ma_hoa"),
                rs_kq.getString("hash_bien_nhan"),
                TienIchJdbc.layInstant(rs_kq, "t_khoi_tron"),
                TienIchJdbc.layInstant(rs_kq, "t_tao")
        );
    }
}
