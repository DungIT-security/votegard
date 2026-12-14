package UI;

import account.ThongTinTaiKhoan;
import baucu.DieuKhienKiemPhieu.PhanHoiKiemPhieu;
import baucu.DieuKhienKiemToan.PhanHoiKiemToan;
import baucu.DuLieuBauCu.ThongTinBauCu;
import baucu.DuLieuKiemPhieu.BaoCaoKiemPhieu;
import baucu.DuLieuKiemPhieu.KetQuaKiemChungNhatKy;
import database.entity.DongKetQua;
import database.entity.NhatKyKiemToan;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.List;

/**
 * <<UI>> Màn hình Kiểm phiếu & Kiểm toán (Auditor / Admin — UC5A & UC5B):
 * - Kích hoạt kiểm phiếu khi kỳ ở trạng thái CLOSED
 * - Xem bảng kết quả (`ket_qua_kiem_phieu`) kèm biểu đồ thanh ngang trực quan
 * - Xem nhật ký kiểm toán & kiểm chứng toàn vẹn chuỗi băm (`nhat_ky_kiem_toan`)
 */
public class ManHinhKiemPhieuKiemToan extends JPanel {

    private record MucKy(ThongTinBauCu thong_tin) {
        @Override
        public String toString() {
            return "#" + thong_tin.id_bau_cu() + " - " + thong_tin.ten_tieu_de()
                    + " [" + thong_tin.tt_bau_cu() + "]";
        }
    }

    private static final class BieuDoKetQuaPanel extends JPanel {
        private List<DongKetQua> ds_dong = List.of();

        BieuDoKetQuaPanel() {
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createTitledBorder("Biểu đồ tỷ lệ phiếu bầu"));
            setPreferredSize(new Dimension(380, 260));
        }

        void capNhatDuLieu(List<DongKetQua> ds_moi) {
            this.ds_dong = ds_moi != null ? ds_moi : List.of();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (ds_dong.isEmpty()) {
                g2.setColor(ChuDeGiaoDien.MAU_CHU_PHU);
                g2.setFont(ChuDeGiaoDien.FONT_THUONG);
                g2.drawString("Chưa có dữ liệu kết quả kiểm phiếu.", 24, 52);
                g2.dispose();
                return;
            }

            long tong_phieu = ds_dong.stream().mapToLong(DongKetQua::sl_phieu_bau).sum();
            long max_phieu = ds_dong.stream().mapToLong(DongKetQua::sl_phieu_bau).max().orElse(1L);
            if (max_phieu <= 0) max_phieu = 1L;

            int y = 42;
            int rong_toi_da = Math.max(80, getWidth() - 180);
            Color[] bang_mau = {
                    new Color(37, 99, 235),
                    new Color(16, 185, 129),
                    new Color(245, 158, 11),
                    new Color(139, 92, 246)
            };

            for (int i = 0; i < ds_dong.size(); i++) {
                DongKetQua d = ds_dong.get(i);
                double ty_le = tong_phieu > 0 ? (d.sl_phieu_bau() * 100.0 / tong_phieu) : 0.0;
                int chieu_rong_thanh = (int) Math.round((d.sl_phieu_bau() * 1.0 / max_phieu) * rong_toi_da);

                g2.setColor(ChuDeGiaoDien.MAU_CHU_CHINH);
                g2.setFont(ChuDeGiaoDien.FONT_DAM);
                g2.drawString(d.ma_ung_cu_vien() + " - " + d.ten_ho_va_ten(), 18, y);

                y += 8;
                g2.setColor(new Color(241, 245, 249));
                g2.fillRoundRect(18, y, rong_toi_da, 20, 8, 8);

                g2.setColor(bang_mau[i % bang_mau.length]);
                if (chieu_rong_thanh > 0) {
                    g2.fillRoundRect(18, y, Math.max(8, chieu_rong_thanh), 20, 8, 8);
                }

                g2.setColor(ChuDeGiaoDien.MAU_CHU_CHINH);
                g2.setFont(ChuDeGiaoDien.FONT_NHO);
                g2.drawString(String.format("%d phiếu (%.1f%%)", d.sl_phieu_bau(), ty_le),
                        18 + rong_toi_da + 10, y + 15);
                y += 42;
            }
            g2.dispose();
        }
    }

    private final BoDichVuHeThong bo_dich_vu;
    private final KhungChinhVoteGuard khung_chinh;
    private ThongTinTaiKhoan tai_khoan;

    private final JComboBox<MucKy> cbo_ky_bau_cu = new JComboBox<>();
    private final JButton btn_kiem_phieu = ChuDeGiaoDien.taoNutThanhCong("Kích hoạt Kiểm phiếu (CLOSED -> TALLIED)");
    private final JLabel lbl_tom_tat_kiem_phieu = new JLabel("Chọn kỳ bầu cử để xem kết quả.");

    private final DefaultTableModel model_ket_qua = new DefaultTableModel(
            new Object[]{"Mã UCV", "Họ và tên", "Số phiếu bầu", "Thời điểm kiểm phiếu"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tbl_ket_qua = new JTable(model_ket_qua);
    private final BieuDoKetQuaPanel pnl_bieu_do = new BieuDoKetQuaPanel();

    private final DefaultTableModel model_nhat_ky = new DefaultTableModel(
            new Object[]{"ID", "Kỳ", "Sự kiện", "Hash dữ liệu", "Hash trước", "Hash hiện tại", "Thời điểm"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tbl_nhat_ky = new JTable(model_nhat_ky);
    private final JButton btn_tai_nhat_ky = ChuDeGiaoDien.taoNutPhu("Tải nhật ký kiểm toán");
    private final JButton btn_kiem_chung = ChuDeGiaoDien.taoNutChinh("Kiểm chứng Toàn vẹn Chuỗi Băm (UC5B)");
    private final JLabel lbl_ket_qua_kiem_chung = new JLabel("Chưa kiểm chứng chuỗi băm.");

    private final JTabbedPane tab_uc5 = new JTabbedPane();

    public ManHinhKiemPhieuKiemToan(BoDichVuHeThong bo_dich_vu, KhungChinhVoteGuard khung_chinh) {
        this.bo_dich_vu = bo_dich_vu;
        this.khung_chinh = khung_chinh;
        setOpaque(false);
        setLayout(new BorderLayout(10, 10));

        tab_uc5.addTab("Kết quả & Kiểm phiếu (UC5A)", taoTabKiemPhieu());
        tab_uc5.addTab("Nhật ký & Kiểm chứng Chuỗi Băm (UC5B)", taoTabKiemToan());
        add(tab_uc5, BorderLayout.CENTER);
    }

    private JPanel taoTabKiemPhieu() {
        JPanel pnl = new JPanel(new BorderLayout(10, 10));
        pnl.setBackground(ChuDeGiaoDien.NEN_THE);
        pnl.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel pnl_top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pnl_top.setOpaque(false);
        pnl_top.add(ChuDeGiaoDien.taoNhanDam("Kỳ bầu cử:"));
        cbo_ky_bau_cu.setPreferredSize(new Dimension(340, 32));
        cbo_ky_bau_cu.addActionListener(e -> taiKetQuaKyDangChon());
        pnl_top.add(cbo_ky_bau_cu);

        JButton btn_tai_lai = ChuDeGiaoDien.taoNutPhu("Làm mới");
        btn_tai_lai.addActionListener(e -> taiDuLieu(tai_khoan));
        pnl_top.add(btn_tai_lai);

        btn_kiem_phieu.addActionListener(e -> thucHienKiemPhieu());
        pnl_top.add(btn_kiem_phieu);

        JPanel pnl_giua = new JPanel(new GridLayout(1, 2, 12, 12));
        pnl_giua.setOpaque(false);
        tbl_ket_qua.setRowHeight(26);
        pnl_giua.add(new JScrollPane(tbl_ket_qua));
        pnl_giua.add(pnl_bieu_do);

        lbl_tom_tat_kiem_phieu.setFont(ChuDeGiaoDien.FONT_DAM);
        lbl_tom_tat_kiem_phieu.setForeground(ChuDeGiaoDien.MAU_CHU_DAO);

        pnl.add(pnl_top, BorderLayout.NORTH);
        pnl.add(pnl_giua, BorderLayout.CENTER);
        pnl.add(lbl_tom_tat_kiem_phieu, BorderLayout.SOUTH);
        return pnl;
    }

    private JPanel taoTabKiemToan() {
        JPanel pnl = new JPanel(new BorderLayout(10, 10));
        pnl.setBackground(ChuDeGiaoDien.NEN_THE);
        pnl.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel pnl_top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pnl_top.setOpaque(false);
        btn_tai_nhat_ky.addActionListener(e -> taiNhatKyKiemToan());
        btn_kiem_chung.addActionListener(e -> thucHienKiemChungChuoi());
        pnl_top.add(btn_tai_nhat_ky);
        pnl_top.add(btn_kiem_chung);

        lbl_ket_qua_kiem_chung.setFont(ChuDeGiaoDien.FONT_DAM);
        lbl_ket_qua_kiem_chung.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        pnl_top.add(lbl_ket_qua_kiem_chung);

        tbl_nhat_ky.setRowHeight(25);
        tbl_nhat_ky.setFont(ChuDeGiaoDien.FONT_MA);
        pnl.add(pnl_top, BorderLayout.NORTH);
        pnl.add(new JScrollPane(tbl_nhat_ky), BorderLayout.CENTER);
        return pnl;
    }

    public void taiDuLieu(ThongTinTaiKhoan tai_khoan_dn) {
        this.tai_khoan = tai_khoan_dn;
        cbo_ky_bau_cu.removeAllItems();
        for (ThongTinBauCu bc : bo_dich_vu.dv_quan_ly_bau_cu.layDanhSachCuocBauCu(null)) {
            cbo_ky_bau_cu.addItem(new MucKy(bc));
        }

        boolean la_kiem_toan_hoac_admin = tai_khoan_dn != null
                && ("ADMIN".equalsIgnoreCase(tai_khoan_dn.vai_tro())
                || "AUDITOR".equalsIgnoreCase(tai_khoan_dn.vai_tro()));
        btn_kiem_phieu.setVisible(la_kiem_toan_hoac_admin);
        btn_tai_nhat_ky.setEnabled(la_kiem_toan_hoac_admin);
        btn_kiem_chung.setEnabled(la_kiem_toan_hoac_admin);

        taiKetQuaKyDangChon();
        if (la_kiem_toan_hoac_admin) {
            taiNhatKyKiemToan();
        } else {
            model_nhat_ky.setRowCount(0);
            lbl_ket_qua_kiem_chung.setText("Chỉ ADMIN hoặc AUDITOR mới có quyền xem nhật ký kiểm toán.");
            lbl_ket_qua_kiem_chung.setForeground(ChuDeGiaoDien.MAU_CANH_BAO);
        }
    }

    private void taiKetQuaKyDangChon() {
        MucKy muc = (MucKy) cbo_ky_bau_cu.getSelectedItem();
        model_ket_qua.setRowCount(0);
        if (muc == null) {
            pnl_bieu_do.capNhatDuLieu(List.of());
            return;
        }
        ThongTinBauCu bc = muc.thong_tin();
        btn_kiem_phieu.setEnabled("CLOSED".equals(bc.tt_bau_cu()));

        List<DongKetQua> ds_kq = bo_dich_vu.dv_kiem_phieu.layKetQuaKiemPhieu(bc.id_bau_cu());
        long tong = 0;
        for (DongKetQua dong : ds_kq) {
            tong += dong.sl_phieu_bau();
            model_ket_qua.addRow(new Object[]{
                    dong.ma_ung_cu_vien(), dong.ten_ho_va_ten(),
                    dong.sl_phieu_bau(), dong.t_kiem_phieu()
            });
        }
        pnl_bieu_do.capNhatDuLieu(ds_kq);
        lbl_tom_tat_kiem_phieu.setText(String.format(
                "Kỳ #%d (%s) | Trạng thái: %s | Tổng số phiếu đã kiểm: %d",
                bc.id_bau_cu(), bc.ten_tieu_de(), bc.tt_bau_cu(), tong
        ));
    }

    private void thucHienKiemPhieu() {
        MucKy muc = (MucKy) cbo_ky_bau_cu.getSelectedItem();
        if (muc == null || tai_khoan == null) return;
        long id_bc = muc.thong_tin().id_bau_cu();

        btn_kiem_phieu.setEnabled(false);
        khung_chinh.hienThiDangXuLy("Đang đối chiếu token_da_dung, giải mã phiếu AES-256-GCM và tổng hợp kết quả...");

        new SwingWorker<PhanHoiKiemPhieu<BaoCaoKiemPhieu>, Void>() {
            @Override
            protected PhanHoiKiemPhieu<BaoCaoKiemPhieu> doInBackground() {
                return bo_dich_vu.dk_kiem_phieu.xuLyKiemPhieu(tai_khoan.id_nguoi_dung(), id_bc);
            }

            @Override
            protected void done() {
                try {
                    var ph = get();
                    if (ph.thanh_cong() && ph.du_lieu() != null) {
                        khung_chinh.hienThiThanhCong(
                                "Kiểm phiếu hoàn tất (" + ph.du_lieu().sl_phieu_hop_le() + "/" + ph.du_lieu().sl_phieu_da_ma_hoa() + " phiếu hợp lệ)"
                        );
                        taiDuLieu(tai_khoan);
                    } else {
                        khung_chinh.hienThiLoi(ph.ma_trang_thai(), ph.thong_bao());
                        taiKetQuaKyDangChon();
                    }
                } catch (Exception ex) {
                    khung_chinh.hienThiLoi(500, ex.getMessage());
                }
            }
        }.execute();
    }

    private void taiNhatKyKiemToan() {
        if (tai_khoan == null) return;
        new SwingWorker<PhanHoiKiemToan<List<NhatKyKiemToan>>, Void>() {
            @Override
            protected PhanHoiKiemToan<List<NhatKyKiemToan>> doInBackground() {
                return bo_dich_vu.dk_kiem_toan.xuLyLayNhatKy(tai_khoan.id_nguoi_dung(), null);
            }

            @Override
            protected void done() {
                try {
                    var ph = get();
                    model_nhat_ky.setRowCount(0);
                    if (ph.thanh_cong() && ph.du_lieu() != null) {
                        for (NhatKyKiemToan nk : ph.du_lieu()) {
                            model_nhat_ky.addRow(new Object[]{
                                    nk.id_nhat_ky(),
                                    nk.id_bau_cu() != null ? "#" + nk.id_bau_cu() : "HỆ THỐNG",
                                    nk.loai_su_kien(),
                                    rutGonHex(nk.hash_du_lieu()),
                                    rutGonHex(nk.hash_truoc()),
                                    rutGonHex(nk.hash_hien_tai()),
                                    nk.t_tao()
                            });
                        }
                    } else {
                        khung_chinh.hienThiLoi(ph.ma_trang_thai(), ph.thong_bao());
                    }
                } catch (Exception ex) {
                    khung_chinh.hienThiLoi(500, ex.getMessage());
                }
            }
        }.execute();
    }

    private void thucHienKiemChungChuoi() {
        khung_chinh.hienThiDangXuLy("Đang tính lại SHA-256 cho toàn bộ chuỗi nhat_ky_kiem_toan từ Genesis...");
        new SwingWorker<PhanHoiKiemToan<KetQuaKiemChungNhatKy>, Void>() {
            @Override
            protected PhanHoiKiemToan<KetQuaKiemChungNhatKy> doInBackground() {
                return bo_dich_vu.dk_kiem_toan.xuLyKiemChungChuoi();
            }

            @Override
            protected void done() {
                try {
                    var ph = get();
                    KetQuaKiemChungNhatKy kq = ph.du_lieu();
                    if (kq != null && kq.chuoi_hop_le()) {
                        lbl_ket_qua_kiem_chung.setForeground(ChuDeGiaoDien.MAU_THANH_CONG);
                        lbl_ket_qua_kiem_chung.setText("TOÀN VẸN: " + kq.thong_diep());
                        khung_chinh.hienThiThanhCong(kq.thong_diep());
                    } else {
                        String tb = kq != null ? kq.thong_diep() : ph.thong_bao();
                        lbl_ket_qua_kiem_chung.setForeground(ChuDeGiaoDien.MAU_LOI);
                        lbl_ket_qua_kiem_chung.setText("CẢNH BÁO SAI LỆCH: " + tb);
                        khung_chinh.hienThiLoi(409, tb);
                    }
                } catch (Exception ex) {
                    khung_chinh.hienThiLoi(500, ex.getMessage());
                }
            }
        }.execute();
    }

    private String rutGonHex(String chuoi_hex) {
        if (chuoi_hex == null || chuoi_hex.length() <= 16) return chuoi_hex;
        return chuoi_hex.substring(0, 12) + "..." + chuoi_hex.substring(chuoi_hex.length() - 6);
    }
}
