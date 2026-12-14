package database.jdbc;

import database.PhienGiaoDich;
import database.entity.NhatKyKiemToan;
import database.repo.NhatKyKiemToanRepo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * <<repository>> Triển khai JDBC MySQL 8.0 cho bảng `nhat_ky_kiem_toan`.
 */
public class NhatKyKiemToanJdbc implements NhatKyKiemToanRepo {

    @Override
    public Optional<String> khoaVaLayHashCuoiCung(PhienGiaoDich phien_gd) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_truy_van = "SELECT hash_hien_tai FROM nhat_ky_kiem_toan ORDER BY id_nhat_ky DESC LIMIT 1 FOR UPDATE";
        try (PreparedStatement ps_tim = conn_db.prepareStatement(sql_truy_van);
             ResultSet rs_kq = ps_tim.executeQuery()) {
            return rs_kq.next() ? Optional.ofNullable(rs_kq.getString("hash_hien_tai")) : Optional.empty();
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi khóa đọc bản ghi kiểm toán cuối cùng", ex_sql);
        }
    }

    @Override
    public NhatKyKiemToan themMoi(
            PhienGiaoDich phien_gd,
            Long id_bau_cu,
            String loai_su_kien,
            String hash_du_lieu,
            String hash_truoc,
            String hash_hien_tai,
            Instant t_tao
    ) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_chen = """
                INSERT INTO nhat_ky_kiem_toan (id_bau_cu, loai_su_kien, hash_du_lieu, hash_truoc, hash_hien_tai, t_tao)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps_chen = conn_db.prepareStatement(sql_chen, Statement.RETURN_GENERATED_KEYS)) {
            if (id_bau_cu != null) {
                ps_chen.setLong(1, id_bau_cu);
            } else {
                ps_chen.setNull(1, Types.BIGINT);
            }
            ps_chen.setString(2, loai_su_kien);
            ps_chen.setString(3, hash_du_lieu);
            ps_chen.setString(4, hash_truoc);
            ps_chen.setString(5, hash_hien_tai);
            TienIchJdbc.datInstant(ps_chen, 6, t_tao);
            ps_chen.executeUpdate();

            try (ResultSet rs_khoa = ps_chen.getGeneratedKeys()) {
                long id_moi = rs_khoa.next() ? rs_khoa.getLong(1) : 0L;
                return new NhatKyKiemToan(id_moi, id_bau_cu, loai_su_kien, hash_du_lieu, hash_truoc, hash_hien_tai, t_tao);
            }
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi ghi nhật ký kiểm toán", ex_sql);
        }
    }

    @Override
    public List<NhatKyKiemToan> layTatCaTheoThuTu(PhienGiaoDich phien_gd) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_truy_van = """
                SELECT id_nhat_ky, id_bau_cu, loai_su_kien, hash_du_lieu, hash_truoc, hash_hien_tai, t_tao
                FROM nhat_ky_kiem_toan
                ORDER BY id_nhat_ky ASC
                """;
        try (PreparedStatement ps_tim = conn_db.prepareStatement(sql_truy_van);
             ResultSet rs_kq = ps_tim.executeQuery()) {
            List<NhatKyKiemToan> ds_kq = new ArrayList<>();
            while (rs_kq.next()) {
                ds_kq.add(anhXa(rs_kq));
            }
            return ds_kq;
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi đọc chuỗi nhật ký kiểm toán", ex_sql);
        }
    }

    @Override
    public List<NhatKyKiemToan> layTheoBauCu(PhienGiaoDich phien_gd, Long id_bau_cu) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_truy_van = """
                SELECT id_nhat_ky, id_bau_cu, loai_su_kien, hash_du_lieu, hash_truoc, hash_hien_tai, t_tao
                FROM nhat_ky_kiem_toan
                WHERE (? IS NULL AND id_bau_cu IS NULL) OR id_bau_cu = ?
                ORDER BY id_nhat_ky DESC
                """;
        try (PreparedStatement ps_tim = conn_db.prepareStatement(sql_truy_van)) {
            if (id_bau_cu == null) {
                ps_tim.setNull(1, Types.BIGINT);
                ps_tim.setNull(2, Types.BIGINT);
            } else {
                ps_tim.setLong(1, id_bau_cu);
                ps_tim.setLong(2, id_bau_cu);
            }
            List<NhatKyKiemToan> ds_kq = new ArrayList<>();
            try (ResultSet rs_kq = ps_tim.executeQuery()) {
                while (rs_kq.next()) {
                    ds_kq.add(anhXa(rs_kq));
                }
            }
            return ds_kq;
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi lọc nhật ký kiểm toán", ex_sql);
        }
    }

    private NhatKyKiemToan anhXa(ResultSet rs_kq) throws SQLException {
        return new NhatKyKiemToan(
                rs_kq.getLong("id_nhat_ky"),
                TienIchJdbc.layLongNullable(rs_kq, "id_bau_cu"),
                rs_kq.getString("loai_su_kien"),
                rs_kq.getString("hash_du_lieu"),
                rs_kq.getString("hash_truoc"),
                rs_kq.getString("hash_hien_tai"),
                TienIchJdbc.layInstant(rs_kq, "t_tao")
        );
    }
}
