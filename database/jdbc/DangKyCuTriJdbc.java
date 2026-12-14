package database.jdbc;

import database.PhienGiaoDich;
import database.entity.DangKyCuTri;
import database.repo.DangKyCuTriRepo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.Optional;

/**
 * <<repository>> Triển khai JDBC MySQL 8.0 cho bảng `dang_ky_cu_tri`.
 */
public class DangKyCuTriJdbc implements DangKyCuTriRepo {

    @Override
    public Optional<DangKyCuTri> khoaVaTimTheoBauCuVaNguoiDung(PhienGiaoDich phien_gd, long id_bau_cu, long id_nguoi_dung) {
        String sql_truy_van = """
                SELECT id_dang_ky, id_bau_cu, id_nguoi_dung, hash_danh_tinh, tt_dang_ky,
                       t_nhan_token, t_nop_phieu, t_tao, t_cap_nhat
                FROM dang_ky_cu_tri
                WHERE id_bau_cu = ? AND id_nguoi_dung = ?
                FOR UPDATE
                """;
        return truyVanTheoHaiId(phien_gd, sql_truy_van, id_bau_cu, id_nguoi_dung);
    }

    @Override
    public Optional<DangKyCuTri> khoaVaTimTheoBauCuVaHashDanhTinh(PhienGiaoDich phien_gd, long id_bau_cu, String hash_danh_tinh) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_truy_van = """
                SELECT id_dang_ky, id_bau_cu, id_nguoi_dung, hash_danh_tinh, tt_dang_ky,
                       t_nhan_token, t_nop_phieu, t_tao, t_cap_nhat
                FROM dang_ky_cu_tri
                WHERE id_bau_cu = ? AND hash_danh_tinh = ?
                FOR UPDATE
                """;
        try (PreparedStatement ps_tim = conn_db.prepareStatement(sql_truy_van)) {
            ps_tim.setLong(1, id_bau_cu);
            ps_tim.setString(2, hash_danh_tinh);
            try (ResultSet rs_kq = ps_tim.executeQuery()) {
                return rs_kq.next() ? Optional.of(anhXa(rs_kq)) : Optional.empty();
            }
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi kiểm tra đăng ký cử tri theo hash danh tính", ex_sql);
        }
    }

    @Override
    public Optional<DangKyCuTri> timTheoBauCuVaNguoiDung(PhienGiaoDich phien_gd, long id_bau_cu, long id_nguoi_dung) {
        String sql_truy_van = """
                SELECT id_dang_ky, id_bau_cu, id_nguoi_dung, hash_danh_tinh, tt_dang_ky,
                       t_nhan_token, t_nop_phieu, t_tao, t_cap_nhat
                FROM dang_ky_cu_tri
                WHERE id_bau_cu = ? AND id_nguoi_dung = ?
                LIMIT 1
                """;
        return truyVanTheoHaiId(phien_gd, sql_truy_van, id_bau_cu, id_nguoi_dung);
    }

    @Override
    public DangKyCuTri themMoi(
            PhienGiaoDich phien_gd,
            long id_bau_cu,
            long id_nguoi_dung,
            String hash_danh_tinh,
            String tt_dang_ky,
            Instant t_nhan_token
    ) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_chen = """
                INSERT INTO dang_ky_cu_tri (
                    id_bau_cu, id_nguoi_dung, hash_danh_tinh, tt_dang_ky, t_nhan_token
                ) VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps_chen = conn_db.prepareStatement(sql_chen, Statement.RETURN_GENERATED_KEYS)) {
            ps_chen.setLong(1, id_bau_cu);
            ps_chen.setLong(2, id_nguoi_dung);
            ps_chen.setString(3, hash_danh_tinh);
            ps_chen.setString(4, tt_dang_ky);
            TienIchJdbc.datInstant(ps_chen, 5, t_nhan_token);
            ps_chen.executeUpdate();

            try (ResultSet rs_khoa = ps_chen.getGeneratedKeys()) {
                if (!rs_khoa.next()) {
                    throw new SQLException("Không lấy được id_dang_ky mới");
                }
                Instant t_hien_tai = Instant.now();
                return new DangKyCuTri(
                        rs_khoa.getLong(1), id_bau_cu, id_nguoi_dung, hash_danh_tinh,
                        tt_dang_ky, t_nhan_token, null, t_hien_tai, t_hien_tai
                );
            }
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Tài khoản hoặc mã định danh này đã đăng ký trong kỳ bầu cử", ex_sql);
        }
    }

    @Override
    public void capNhatDaCapToken(PhienGiaoDich phien_gd, long id_dang_ky, String hash_danh_tinh, Instant t_nhan_token) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_cn = """
                UPDATE dang_ky_cu_tri
                SET hash_danh_tinh = ?, tt_dang_ky = 'TOKEN_ISSUED', t_nhan_token = ?
                WHERE id_dang_ky = ?
                """;
        try (PreparedStatement ps_cn = conn_db.prepareStatement(sql_cn)) {
            ps_cn.setString(1, hash_danh_tinh);
            TienIchJdbc.datInstant(ps_cn, 2, t_nhan_token);
            ps_cn.setLong(3, id_dang_ky);
            ps_cn.executeUpdate();
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi cập nhật trạng thái cấp token", ex_sql);
        }
    }

    @Override
    public void capNhatDaNopPhieu(PhienGiaoDich phien_gd, long id_dang_ky, Instant t_nop_phieu) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_cn = "UPDATE dang_ky_cu_tri SET tt_dang_ky = 'BALLOT_CAST', t_nop_phieu = ? WHERE id_dang_ky = ?";
        try (PreparedStatement ps_cn = conn_db.prepareStatement(sql_cn)) {
            TienIchJdbc.datInstant(ps_cn, 1, t_nop_phieu);
            ps_cn.setLong(2, id_dang_ky);
            ps_cn.executeUpdate();
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi cập nhật trạng thái đã bỏ phiếu", ex_sql);
        }
    }

    @Override
    public long demTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_dem = "SELECT COUNT(*) FROM dang_ky_cu_tri WHERE id_bau_cu = ?";
        try (PreparedStatement ps_dem = conn_db.prepareStatement(sql_dem)) {
            ps_dem.setLong(1, id_bau_cu);
            try (ResultSet rs_kq = ps_dem.executeQuery()) {
                return rs_kq.next() ? rs_kq.getLong(1) : 0L;
            }
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi đếm đăng ký cử tri", ex_sql);
        }
    }

    private Optional<DangKyCuTri> truyVanTheoHaiId(PhienGiaoDich phien_gd, String sql_truy_van, long id_bau_cu, long id_nguoi_dung) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        try (PreparedStatement ps_tim = conn_db.prepareStatement(sql_truy_van)) {
            ps_tim.setLong(1, id_bau_cu);
            ps_tim.setLong(2, id_nguoi_dung);
            try (ResultSet rs_kq = ps_tim.executeQuery()) {
                return rs_kq.next() ? Optional.of(anhXa(rs_kq)) : Optional.empty();
            }
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi truy vấn đăng ký cử tri", ex_sql);
        }
    }

    private DangKyCuTri anhXa(ResultSet rs_kq) throws SQLException {
        return new DangKyCuTri(
                rs_kq.getLong("id_dang_ky"),
                rs_kq.getLong("id_bau_cu"),
                rs_kq.getLong("id_nguoi_dung"),
                rs_kq.getString("hash_danh_tinh"),
                rs_kq.getString("tt_dang_ky"),
                TienIchJdbc.layInstant(rs_kq, "t_nhan_token"),
                TienIchJdbc.layInstant(rs_kq, "t_nop_phieu"),
                TienIchJdbc.layInstant(rs_kq, "t_tao"),
                TienIchJdbc.layInstant(rs_kq, "t_cap_nhat")
        );
    }
}
