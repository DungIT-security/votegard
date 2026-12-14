package database.jdbc;

import database.PhienGiaoDich;
import database.entity.NguoiDung;
import database.repo.NguoiDungRepo;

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
 * <<repository>> Triển khai JDBC MySQL 8.0 cho bảng `nguoi_dung`.
 */
public class NguoiDungJdbc implements NguoiDungRepo {

    @FunctionalInterface
    private interface BoGanThamSo {
        void gan(PreparedStatement ps_lenh) throws SQLException;
    }

    @Override
    public NguoiDung themMoi(
            PhienGiaoDich phien_gd,
            String ten_dang_nhap,
            String email,
            String hash_mk,
            String ten_ho_va_ten,
            String vai_tro,
            boolean tt_hoat_dong
    ) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_chen = """
                INSERT INTO nguoi_dung (
                    ten_dang_nhap, email, hash_mk, ten_ho_va_ten, vai_tro, tt_hoat_dong
                ) VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps_chen = conn_db.prepareStatement(sql_chen, Statement.RETURN_GENERATED_KEYS)) {
            ps_chen.setString(1, ten_dang_nhap);
            ps_chen.setString(2, email);
            ps_chen.setString(3, hash_mk);
            ps_chen.setString(4, ten_ho_va_ten);
            ps_chen.setString(5, vai_tro);
            ps_chen.setBoolean(6, tt_hoat_dong);
            ps_chen.executeUpdate();

            try (ResultSet rs_khoa = ps_chen.getGeneratedKeys()) {
                if (!rs_khoa.next()) {
                    throw new SQLException("Không lấy được id_nguoi_dung sau khi thêm mới");
                }
                long id_moi = rs_khoa.getLong(1);
                Instant t_hien_tai = Instant.now();
                return new NguoiDung(
                        id_moi, ten_dang_nhap, email, hash_mk, ten_ho_va_ten,
                        vai_tro, tt_hoat_dong, t_hien_tai, t_hien_tai
                );
            }
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Email hoặc tên đăng nhập này đã tồn tại", ex_sql);
        }
    }

    @Override
    public Optional<NguoiDung> timTheoEmail(PhienGiaoDich phien_gd, String email) {
        String sql_truy_van = """
                SELECT id_nguoi_dung, ten_dang_nhap, email, hash_mk, ten_ho_va_ten, vai_tro, tt_hoat_dong, t_tao, t_cap_nhat
                FROM nguoi_dung
                WHERE email = ?
                LIMIT 1
                """;
        return truyVanMotBanGhi(phien_gd, sql_truy_van, ps_lenh -> ps_lenh.setString(1, email));
    }

    @Override
    public Optional<NguoiDung> timTheoId(PhienGiaoDich phien_gd, long id_nguoi_dung) {
        String sql_truy_van = """
                SELECT id_nguoi_dung, ten_dang_nhap, email, hash_mk, ten_ho_va_ten, vai_tro, tt_hoat_dong, t_tao, t_cap_nhat
                FROM nguoi_dung
                WHERE id_nguoi_dung = ?
                LIMIT 1
                """;
        return truyVanMotBanGhi(phien_gd, sql_truy_van, ps_lenh -> ps_lenh.setLong(1, id_nguoi_dung));
    }

    @Override
    public Optional<NguoiDung> khoaVaTimTheoId(PhienGiaoDich phien_gd, long id_nguoi_dung) {
        String sql_truy_van = """
                SELECT id_nguoi_dung, ten_dang_nhap, email, hash_mk, ten_ho_va_ten, vai_tro, tt_hoat_dong, t_tao, t_cap_nhat
                FROM nguoi_dung
                WHERE id_nguoi_dung = ?
                FOR UPDATE
                """;
        return truyVanMotBanGhi(phien_gd, sql_truy_van, ps_lenh -> ps_lenh.setLong(1, id_nguoi_dung));
    }

    @Override
    public List<NguoiDung> timDanhSach(PhienGiaoDich phien_gd, String loc_vai_tro, Boolean loc_tt_hoat_dong) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        StringBuilder sb_sql = new StringBuilder("""
                SELECT id_nguoi_dung, ten_dang_nhap, email, hash_mk, ten_ho_va_ten, vai_tro, tt_hoat_dong, t_tao, t_cap_nhat
                FROM nguoi_dung
                WHERE 1 = 1
                """);
        List<Object> ds_tham_so = new ArrayList<>();
        if (loc_vai_tro != null && !loc_vai_tro.isBlank()) {
            sb_sql.append(" AND vai_tro = ?");
            ds_tham_so.add(loc_vai_tro);
        }
        if (loc_tt_hoat_dong != null) {
            sb_sql.append(" AND tt_hoat_dong = ?");
            ds_tham_so.add(loc_tt_hoat_dong);
        }
        sb_sql.append(" ORDER BY id_nguoi_dung ASC");

        try (PreparedStatement ps_tim = conn_db.prepareStatement(sb_sql.toString())) {
            for (int chi_so = 0; chi_so < ds_tham_so.size(); chi_so++) {
                ps_tim.setObject(chi_so + 1, ds_tham_so.get(chi_so));
            }
            List<NguoiDung> ds_kq = new ArrayList<>();
            try (ResultSet rs_kq = ps_tim.executeQuery()) {
                while (rs_kq.next()) {
                    ds_kq.add(anhXa(rs_kq));
                }
            }
            return ds_kq;
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi truy vấn danh sách người dùng", ex_sql);
        }
    }

    @Override
    public void capNhatVaiTro(PhienGiaoDich phien_gd, long id_nguoi_dung, String vai_tro_moi) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_cn = "UPDATE nguoi_dung SET vai_tro = ? WHERE id_nguoi_dung = ?";
        try (PreparedStatement ps_cn = conn_db.prepareStatement(sql_cn)) {
            ps_cn.setString(1, vai_tro_moi);
            ps_cn.setLong(2, id_nguoi_dung);
            ps_cn.executeUpdate();
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi cập nhật vai trò người dùng", ex_sql);
        }
    }

    @Override
    public void capNhatTrangThaiHoatDong(PhienGiaoDich phien_gd, long id_nguoi_dung, boolean tt_hoat_dong_moi) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_cn = "UPDATE nguoi_dung SET tt_hoat_dong = ? WHERE id_nguoi_dung = ?";
        try (PreparedStatement ps_cn = conn_db.prepareStatement(sql_cn)) {
            ps_cn.setBoolean(1, tt_hoat_dong_moi);
            ps_cn.setLong(2, id_nguoi_dung);
            ps_cn.executeUpdate();
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi cập nhật trạng thái hoạt động", ex_sql);
        }
    }

    @Override
    public long demAdminHoatDongKhacKhoaHang(PhienGiaoDich phien_gd, long id_admin_loai_tru) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_dem = """
                SELECT COUNT(*)
                FROM nguoi_dung
                WHERE vai_tro = 'ADMIN' AND tt_hoat_dong = TRUE AND id_nguoi_dung <> ?
                FOR UPDATE
                """;
        try (PreparedStatement ps_dem = conn_db.prepareStatement(sql_dem)) {
            ps_dem.setLong(1, id_admin_loai_tru);
            try (ResultSet rs_kq = ps_dem.executeQuery()) {
                return rs_kq.next() ? rs_kq.getLong(1) : 0L;
            }
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi kiểm tra số lượng Admin hoạt động", ex_sql);
        }
    }

    private Optional<NguoiDung> truyVanMotBanGhi(PhienGiaoDich phien_gd, String sql_truy_van, BoGanThamSo bo_gan) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        try (PreparedStatement ps_tim = conn_db.prepareStatement(sql_truy_van)) {
            bo_gan.gan(ps_tim);
            try (ResultSet rs_kq = ps_tim.executeQuery()) {
                return rs_kq.next() ? Optional.of(anhXa(rs_kq)) : Optional.empty();
            }
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi truy vấn bảng nguoi_dung", ex_sql);
        }
    }

    private NguoiDung anhXa(ResultSet rs_kq) throws SQLException {
        return new NguoiDung(
                rs_kq.getLong("id_nguoi_dung"),
                rs_kq.getString("ten_dang_nhap"),
                rs_kq.getString("email"),
                rs_kq.getString("hash_mk"),
                rs_kq.getString("ten_ho_va_ten"),
                rs_kq.getString("vai_tro"),
                rs_kq.getBoolean("tt_hoat_dong"),
                TienIchJdbc.layInstant(rs_kq, "t_tao"),
                TienIchJdbc.layInstant(rs_kq, "t_cap_nhat")
        );
    }
}
