package UI;

import account.DieuKhienXacThuc.PhanHoiXacThuc;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * <<UI>> Cổng Xác thực & Tài khoản (UC1):
 * Đăng nhập / Đăng ký bằng Email & Mật khẩu, hiển thị trạng thái tài khoản rõ ràng.
 */
public class ManHinhXacThuc extends JPanel {

    private final BoDichVuHeThong bo_dich_vu;
    private final KhungChinhVoteGuard khung_chinh;

    private final JTextField txt_dn_email = ChuDeGiaoDien.taoONhap(26);
    private final JPasswordField txt_dn_mk = ChuDeGiaoDien.taoOMatKhau(26);
    private final JButton btn_dang_nhap = ChuDeGiaoDien.taoNutChinh("Đăng nhập hệ thống");
    private final JLabel lbl_phan_hoi_dn = new JLabel(" ");

    private final JTextField txt_dk_ho_ten = ChuDeGiaoDien.taoONhap(26);
    private final JTextField txt_dk_email = ChuDeGiaoDien.taoONhap(26);
    private final JPasswordField txt_dk_mk = ChuDeGiaoDien.taoOMatKhau(26);
    private final JPasswordField txt_dk_nhap_lai = ChuDeGiaoDien.taoOMatKhau(26);
    private final JButton btn_dang_ky = ChuDeGiaoDien.taoNutThanhCong("Tạo tài khoản Cử tri");
    private final JLabel lbl_phan_hoi_dk = new JLabel(" ");

    public ManHinhXacThuc(BoDichVuHeThong bo_dich_vu, KhungChinhVoteGuard khung_chinh) {
        this.bo_dich_vu = bo_dich_vu;
        this.khung_chinh = khung_chinh;
        setOpaque(false);
        setLayout(new GridBagLayout());

        JPanel pnl_the_chinh = ChuDeGiaoDien.taoThe("Cổng Xác thực & Tài khoản VoteGuard (UC1)");
        pnl_the_chinh.setPreferredSize(new java.awt.Dimension(560, 460));

        JTabbedPane tab_xac_thuc = new JTabbedPane();
        tab_xac_thuc.addTab("Đăng nhập", taoTabDangNhap());
        tab_xac_thuc.addTab("Đăng ký tài khoản", taoTabDangKy());

        pnl_the_chinh.add(tab_xac_thuc, BorderLayout.CENTER);
        pnl_the_chinh.add(taoHopTaiKhoanMau(), BorderLayout.SOUTH);

        add(pnl_the_chinh);
    }

    private JPanel taoTabDangNhap() {
        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setBackground(ChuDeGiaoDien.NEN_THE);
        pnl.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.28;
        pnl.add(ChuDeGiaoDien.taoNhanDam("Email đăng nhập:"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.72;
        pnl.add(txt_dn_email, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.28;
        pnl.add(ChuDeGiaoDien.taoNhanDam("Mật khẩu:"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.72;
        pnl.add(txt_dn_mk, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        lbl_phan_hoi_dn.setFont(ChuDeGiaoDien.FONT_DAM);
        pnl.add(lbl_phan_hoi_dn, gbc);

        gbc.gridy = 3;
        JPanel pnl_nut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pnl_nut.setOpaque(false);
        btn_dang_nhap.addActionListener(e -> thucHienDangNhap());
        pnl_nut.add(btn_dang_nhap);
        pnl.add(pnl_nut, gbc);

        return pnl;
    }

    private JPanel taoTabDangKy() {
        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setBackground(ChuDeGiaoDien.NEN_THE);
        pnl.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.30;
        pnl.add(ChuDeGiaoDien.taoNhanDam("Họ và tên:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.70;
        pnl.add(txt_dk_ho_ten, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.30;
        pnl.add(ChuDeGiaoDien.taoNhanDam("Email:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.70;
        pnl.add(txt_dk_email, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.30;
        pnl.add(ChuDeGiaoDien.taoNhanDam("Mật khẩu (>= 8 ký tự):"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.70;
        pnl.add(txt_dk_mk, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.30;
        pnl.add(ChuDeGiaoDien.taoNhanDam("Nhập lại mật khẩu:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.70;
        pnl.add(txt_dk_nhap_lai, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        lbl_phan_hoi_dk.setFont(ChuDeGiaoDien.FONT_DAM);
        pnl.add(lbl_phan_hoi_dk, gbc);

        gbc.gridy = 5;
        JPanel pnl_nut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pnl_nut.setOpaque(false);
        btn_dang_ky.addActionListener(e -> thucHienDangKy());
        pnl_nut.add(btn_dang_ky);
        pnl.add(pnl_nut, gbc);

        return pnl;
    }

    private JPanel taoHopTaiKhoanMau() {
        JPanel pnl_khung = new JPanel();
        pnl_khung.setLayout(new BoxLayout(pnl_khung, BoxLayout.Y_AXIS));
        pnl_khung.setBackground(new java.awt.Color(248, 250, 252));
        pnl_khung.setBorder(ChuDeGiaoDien.vienThe(10));

        JLabel lbl_hd = new JLabel("Tài khoản thử nghiệm nhanh (mật khẩu mặc định đã nạp sẵn):");
        lbl_hd.setFont(ChuDeGiaoDien.FONT_NHO);
        lbl_hd.setForeground(ChuDeGiaoDien.MAU_CHU_PHU);
        pnl_khung.add(lbl_hd);
        pnl_khung.add(Box.createVerticalStrut(6));

        JPanel pnl_nut = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pnl_nut.setOpaque(false);
        pnl_nut.add(taoNutDienNhanh("Admin", "admin@voteguard.vn", "Admin@123"));
        pnl_nut.add(taoNutDienNhanh("Auditor", "auditor@voteguard.vn", "Auditor@123"));
        pnl_nut.add(taoNutDienNhanh("Voter 1", "voter1@voteguard.vn", "Voter@123"));
        pnl_nut.add(taoNutDienNhanh("Voter 2", "voter2@voteguard.vn", "Voter@123"));
        pnl_khung.add(pnl_nut);

        return pnl_khung;
    }

    private JButton taoNutDienNhanh(String nhan, String email, String mat_khau) {
        JButton btn = ChuDeGiaoDien.taoNutPhu(nhan);
        btn.setFont(ChuDeGiaoDien.FONT_NHO);
        btn.addActionListener(e -> {
            txt_dn_email.setText(email);
            txt_dn_mk.setText(mat_khau);
            lbl_phan_hoi_dn.setText("Đã điền thông tin tài khoản " + nhan + ".");
            lbl_phan_hoi_dn.setForeground(ChuDeGiaoDien.MAU_CHU_DAO);
        });
        return btn;
    }

    private void thucHienDangNhap() {
        String email = txt_dn_email.getText();
        String mk = new String(txt_dn_mk.getPassword());

        btn_dang_nhap.setEnabled(false);
        khung_chinh.hienThiDangXuLy("Đang xác thực thông tin đăng nhập...");

        new SwingWorker<PhanHoiXacThuc, Void>() {
            @Override
            protected PhanHoiXacThuc doInBackground() {
                return bo_dich_vu.dk_xac_thuc.xuLyDangNhap(email, mk);
            }

            @Override
            protected void done() {
                btn_dang_nhap.setEnabled(true);
                txt_dn_mk.setText("");
                try {
                    PhanHoiXacThuc ph = get();
                    if (ph.thanh_cong() && ph.du_lieu_tai_khoan() != null) {
                        lbl_phan_hoi_dn.setText("Đăng nhập thành công!");
                        lbl_phan_hoi_dn.setForeground(ChuDeGiaoDien.MAU_THANH_CONG);
                        khung_chinh.dangNhapThanhCong(ph.du_lieu_tai_khoan());
                    } else {
                        lbl_phan_hoi_dn.setText(ph.thong_bao());
                        lbl_phan_hoi_dn.setForeground(ChuDeGiaoDien.MAU_LOI);
                        khung_chinh.hienThiLoi(ph.ma_trang_thai(), ph.thong_bao());
                    }
                } catch (Exception ex) {
                    lbl_phan_hoi_dn.setText("Lỗi hệ thống khi đăng nhập");
                    lbl_phan_hoi_dn.setForeground(ChuDeGiaoDien.MAU_LOI);
                    khung_chinh.hienThiLoi(500, ex.getMessage());
                }
            }
        }.execute();
    }

    private void thucHienDangKy() {
        String ho_ten = txt_dk_ho_ten.getText();
        String email = txt_dk_email.getText();
        String mk = new String(txt_dk_mk.getPassword());
        String nhap_lai = new String(txt_dk_nhap_lai.getPassword());

        if (!mk.equals(nhap_lai)) {
            lbl_phan_hoi_dk.setText("Mật khẩu nhập lại không khớp.");
            lbl_phan_hoi_dk.setForeground(ChuDeGiaoDien.MAU_LOI);
            khung_chinh.hienThiLoi(400, "Mật khẩu nhập lại không khớp.");
            return;
        }

        btn_dang_ky.setEnabled(false);
        khung_chinh.hienThiDangXuLy("Đang đăng ký tài khoản cử tri...");

        new SwingWorker<PhanHoiXacThuc, Void>() {
            @Override
            protected PhanHoiXacThuc doInBackground() {
                return bo_dich_vu.dk_xac_thuc.xuLyDangKy(email, mk, ho_ten);
            }

            @Override
            protected void done() {
                btn_dang_ky.setEnabled(true);
                txt_dk_mk.setText("");
                txt_dk_nhap_lai.setText("");
                try {
                    PhanHoiXacThuc ph = get();
                    if (ph.thanh_cong() && ph.du_lieu_tai_khoan() != null) {
                        lbl_phan_hoi_dk.setText("Đăng ký thành công! Bạn có thể đăng nhập ngay.");
                        lbl_phan_hoi_dk.setForeground(ChuDeGiaoDien.MAU_THANH_CONG);
                        txt_dn_email.setText(ph.du_lieu_tai_khoan().email());
                        khung_chinh.hienThiThanhCong("Đăng ký thành công tài khoản " + ph.du_lieu_tai_khoan().email() + " (vai trò VOTER)");
                    } else {
                        lbl_phan_hoi_dk.setText(ph.thong_bao());
                        lbl_phan_hoi_dk.setForeground(ChuDeGiaoDien.MAU_LOI);
                        khung_chinh.hienThiLoi(ph.ma_trang_thai(), ph.thong_bao());
                    }
                } catch (Exception ex) {
                    lbl_phan_hoi_dk.setText("Lỗi hệ thống khi đăng ký");
                    lbl_phan_hoi_dk.setForeground(ChuDeGiaoDien.MAU_LOI);
                    khung_chinh.hienThiLoi(500, ex.getMessage());
                }
            }
        }.execute();
    }
}
