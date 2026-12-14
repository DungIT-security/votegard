package database.jdbc;

import database.PhienGiaoDich;
import database.entity.CuocBauCu;
import database.repo.CuocBauCuRepo;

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
 * <<repository>> Triển khai JDBC MySQL 8.0 cho bảng `cuoc_bau_cu`.
 */
public class CuocBauCuJdbc implements CuocBauCuRepo {

    @Override
    public CuocBauCu themMoi(
            PhienGiaoDich phien_gd,
            String ten_tieu_de,
            String mo_ta,
            String loai_id_yeu_cau,
            String key_bau_cu,
            String key_cong_khai_ky_mu,
            String key_cong_khai_phieu,
            int sl_nguong_k,
            int sl_manh_n,
            Instant t_bat_dau,
            Instant t_ket_thuc,
            Long id_nguoi_tao
    ) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_chen = """
                INSERT INTO cuoc_bau_cu (
                    ten_tieu_de, mo_ta, loai_id_yeu_cau, key_bau_cu,
                    key_cong_khai_ky_mu, key_cong_khai_phieu,
                    sl_nguong_k, sl_manh_n, t_bat_dau, t_ket_thuc,
                    tt_bau_cu, id_nguoi_tao
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'CREATED', ?)
                """;
        try (PreparedStatement ps_chen = conn_db.prepareStatement(sql_chen, Statement.RETURN_GENERATED_KEYS)) {
            ps_chen.setString(1, ten_tieu_de);
            ps_chen.setString(2, mo_ta);
            ps_chen.setString(3, loai_id_yeu_cau);
            ps_chen.setString(4, key_bau_cu);
            ps_chen.setString(5, key_cong_khai_ky_mu);
            ps_chen.setString(6, key_cong_khai_phieu);
            ps_chen.setInt(7, sl_nguong_k);
            ps_chen.setInt(8, sl_manh_n);
            TienIchJdbc.datInstant(ps_chen, 9, t_bat_dau);
            TienIchJdbc.datInstant(ps_chen, 10, t_ket_thuc);
            if (id_nguoi_tao != null) {
                ps_chen.setLong(11, id_nguoi_tao);
            } else {
                ps_chen.setNull(11, Types.BIGINT);
            }
            ps_chen.executeUpdate();

            try (ResultSet rs_khoa = ps_chen.getGeneratedKeys()) {
                if (!rs_khoa.next()) {
                    throw new SQLException("Không lấy được id_bau_cu sau khi tạo");
                }
                long id_moi = rs_khoa.getLong(1);
                Instant t_hien_tai = Instant.now();
                return new CuocBauCu(
                        id_moi, ten_tieu_de, mo_ta, loai_id_yeu_cau, key_bau_cu,
                        key_cong_khai_ky_mu, key_cong_khai_phieu,
                        sl_nguong_k, sl_manh_n, t_bat_dau, t_ket_thuc,
                        "CREATED", id_nguoi_tao, t_hien_tai, t_hien_tai
                );
            }
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi tạo cuộc bầu cử", ex_sql);
        }
    }

    @Override
    public Optional<CuocBauCu> timTheoId(PhienGiaoDich phien_gd, long id_bau_cu) {
        String sql_truy_van = """
                SELECT id_bau_cu, ten_tieu_de, mo_ta, loai_id_yeu_cau, key_bau_cu,
                       key_cong_khai_ky_mu, key_cong_khai_phieu, sl_nguong_k, sl_manh_n,
                       t_bat_dau, t_ket_thuc, tt_bau_cu, id_nguoi_tao, t_tao, t_cap_nhat
                FROM cuoc_bau_cu
                WHERE id_bau_cu = ?
                LIMIT 1
                """;
        return truyVanTheoId(phien_gd, sql_truy_van, id_bau_cu);
    }

    @Override
    public Optional<CuocBauCu> khoaVaTimTheoId(PhienGiaoDich phien_gd, long id_bau_cu) {
        String sql_truy_van = """
                SELECT id_bau_cu, ten_tieu_de, mo_ta, loai_id_yeu_cau, key_bau_cu,
                       key_cong_khai_ky_mu, key_cong_khai_phieu, sl_nguong_k, sl_manh_n,
                       t_bat_dau, t_ket_thuc, tt_bau_cu, id_nguoi_tao, t_tao, t_cap_nhat
                FROM cuoc_bau_cu
                WHERE id_bau_cu = ?
                FOR UPDATE
                """;
        return truyVanTheoId(phien_gd, sql_truy_van, id_bau_cu);
    }

    @Override
    public List<CuocBauCu> layTatCa(PhienGiaoDich phien_gd, String loc_tt_bau_cu) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        StringBuilder sb_sql = new StringBuilder("""
                SELECT id_bau_cu, ten_tieu_de, mo_ta, loai_id_yeu_cau, key_bau_cu,
                       key_cong_khai_ky_mu, key_cong_khai_phieu, sl_nguong_k, sl_manh_n,
                       t_bat_dau, t_ket_thuc, tt_bau_cu, id_nguoi_tao, t_tao, t_cap_nhat
                FROM cuoc_bau_cu
                """);
        boolean co_loc = loc_tt_bau_cu != null && !loc_tt_bau_cu.isBlank();
        if (co_loc) {
            sb_sql.append(" WHERE tt_bau_cu = ?");
        }
        sb_sql.append(" ORDER BY id_bau_cu DESC");

        try (PreparedStatement ps_tim = conn_db.prepareStatement(sb_sql.toString())) {
            if (co_loc) {
                ps_tim.setString(1, loc_tt_bau_cu.trim().toUpperCase());
            }
            List<CuocBauCu> ds_kq = new ArrayList<>();
            try (ResultSet rs_kq = ps_tim.executeQuery()) {
                while (rs_kq.next()) {
                    ds_kq.add(anhXa(rs_kq));
                }
            }
            return ds_kq;
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi lấy danh sách cuộc bầu cử", ex_sql);
        }
    }

    @Override
    public void capNhatTrangThai(PhienGiaoDich phien_gd, long id_bau_cu, String tt_moi) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_cn = "UPDATE cuoc_bau_cu SET tt_bau_cu = ? WHERE id_bau_cu = ?";
        try (PreparedStatement ps_cn = conn_db.prepareStatement(sql_cn)) {
            ps_cn.setString(1, tt_moi);
            ps_cn.setLong(2, id_bau_cu);
            ps_cn.executeUpdate();
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi cập nhật trạng thái cuộc bầu cử", ex_sql);
        }
    }

    private Optional<CuocBauCu> truyVanTheoId(PhienGiaoDich phien_gd, String sql_truy_van, long id_bau_cu) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        try (PreparedStatement ps_tim = conn_db.prepareStatement(sql_truy_van)) {
            ps_tim.setLong(1, id_bau_cu);
            try (ResultSet rs_kq = ps_tim.executeQuery()) {
                return rs_kq.next() ? Optional.of(anhXa(rs_kq)) : Optional.empty();
            }
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi truy vấn cuộc bầu cử", ex_sql);
        }
    }

    private CuocBauCu anhXa(ResultSet rs_kq) throws SQLException {
        return new CuocBauCu(
                rs_kq.getLong("id_bau_cu"),
                rs_kq.getString("ten_tieu_de"),
                rs_kq.getString("mo_ta"),
                rs_kq.getString("loai_id_yeu_cau"),
                rs_kq.getString("key_bau_cu"),
                rs_kq.getString("key_cong_khai_ky_mu"),
                rs_kq.getString("key_cong_khai_phieu"),
                rs_kq.getInt("sl_nguong_k"),
                rs_kq.getInt("sl_manh_n"),
                TienIchJdbc.layInstant(rs_kq, "t_bat_dau"),
                TienIchJdbc.layInstant(rs_kq, "t_ket_thuc"),
                rs_kq.getString("tt_bau_cu"),
                TienIchJdbc.layLongNullable(rs_kq, "id_nguoi_tao"),
                TienIchJdbc.layInstant(rs_kq, "t_tao"),
                TienIchJdbc.layInstant(rs_kq, "t_cap_nhat")
        );
    }
}
