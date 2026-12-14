package database.jdbc;

import database.PhienGiaoDich;
import database.entity.DongKetQua;
import database.entity.KetQuaKiemPhieu;
import database.repo.KetQuaKiemPhieuRepo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * <<repository>> Triển khai JDBC MySQL 8.0 cho bảng `ket_qua_kiem_phieu`.
 */
public class KetQuaKiemPhieuJdbc implements KetQuaKiemPhieuRepo {

    @Override
    public KetQuaKiemPhieu luuHoacCapNhat(
            PhienGiaoDich phien_gd,
            long id_bau_cu,
            long id_ung_cu_vien,
            long sl_phieu_bau,
            Instant t_kiem_phieu
    ) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_chen = """
                INSERT INTO ket_qua_kiem_phieu (id_bau_cu, id_ung_cu_vien, sl_phieu_bau, t_kiem_phieu)
                VALUES (?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    sl_phieu_bau = VALUES(sl_phieu_bau),
                    t_kiem_phieu = VALUES(t_kiem_phieu)
                """;
        try (PreparedStatement ps_chen = conn_db.prepareStatement(sql_chen, Statement.RETURN_GENERATED_KEYS)) {
            ps_chen.setLong(1, id_bau_cu);
            ps_chen.setLong(2, id_ung_cu_vien);
            ps_chen.setLong(3, sl_phieu_bau);
            TienIchJdbc.datInstant(ps_chen, 4, t_kiem_phieu);
            ps_chen.executeUpdate();

            long id_kq = 0L;
            try (ResultSet rs_khoa = ps_chen.getGeneratedKeys()) {
                if (rs_khoa.next()) {
                    id_kq = rs_khoa.getLong(1);
                }
            }
            return new KetQuaKiemPhieu(id_kq, id_bau_cu, id_ung_cu_vien, sl_phieu_bau, t_kiem_phieu);
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi lưu kết quả kiểm phiếu", ex_sql);
        }
    }

    @Override
    public List<DongKetQua> layKetQuaChiTietTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu) {
        Connection conn_db = TienIchJdbc.layKetNoi(phien_gd);
        String sql_truy_van = """
                SELECT kq.id_ket_qua, kq.id_bau_cu, kq.id_ung_cu_vien,
                       ucv.ma_ung_cu_vien, ucv.ten_ho_va_ten,
                       kq.sl_phieu_bau, kq.t_kiem_phieu
                FROM ket_qua_kiem_phieu kq
                JOIN ung_cu_vien ucv ON kq.id_ung_cu_vien = ucv.id_ung_cu_vien
                WHERE kq.id_bau_cu = ?
                ORDER BY kq.sl_phieu_bau DESC, ucv.sl_thu_tu ASC
                """;
        try (PreparedStatement ps_tim = conn_db.prepareStatement(sql_truy_van)) {
            ps_tim.setLong(1, id_bau_cu);
            List<DongKetQua> ds_kq = new ArrayList<>();
            try (ResultSet rs_kq = ps_tim.executeQuery()) {
                while (rs_kq.next()) {
                    ds_kq.add(new DongKetQua(
                            rs_kq.getLong("id_ket_qua"),
                            rs_kq.getLong("id_bau_cu"),
                            rs_kq.getLong("id_ung_cu_vien"),
                            rs_kq.getString("ma_ung_cu_vien"),
                            rs_kq.getString("ten_ho_va_ten"),
                            rs_kq.getLong("sl_phieu_bau"),
                            TienIchJdbc.layInstant(rs_kq, "t_kiem_phieu")
                    ));
                }
            }
            return ds_kq;
        } catch (SQLException ex_sql) {
            throw TienIchJdbc.chuyenDoiLoiSql("Lỗi CSDL khi truy vấn kết quả kiểm phiếu", ex_sql);
        }
    }
}
