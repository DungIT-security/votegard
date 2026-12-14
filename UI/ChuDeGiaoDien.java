package UI;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

/**
 * <<UI>> Hệ thống màu sắc, kiểu chữ và thành phần chuẩn cho VoteGuard Java Swing.
 */
public final class ChuDeGiaoDien {

    public static final Color NEN_CHINH = new Color(243, 246, 251);
    public static final Color NEN_THE = Color.WHITE;
    public static final Color NEN_TIEU_DE = new Color(15, 23, 42);
    public static final Color NEN_THANH_BEN = new Color(30, 41, 59);

    public static final Color MAU_CHU_CHINH = new Color(15, 23, 42);
    public static final Color MAU_CHU_PHU = new Color(71, 85, 105);
    public static final Color MAU_CHU_NHAT = new Color(148, 163, 184);

    public static final Color MAU_CHU_DAO = new Color(37, 99, 235);
    public static final Color MAU_CHU_DAO_DAM = new Color(29, 78, 216);
    public static final Color MAU_THANH_CONG = new Color(22, 163, 74);
    public static final Color NEN_THANH_CONG = new Color(220, 252, 231);
    public static final Color MAU_CANH_BAO = new Color(217, 119, 6);
    public static final Color NEN_CANH_BAO = new Color(254, 243, 199);
    public static final Color MAU_LOI = new Color(220, 38, 38);
    public static final Color NEN_LOI = new Color(254, 226, 226);
    public static final Color VIEN_NHE = new Color(226, 232, 240);

    public static final Font FONT_TIEU_DE_LON = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_TIEU_DE_VUA = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_THUONG = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_DAM = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_NHO = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_MA = new Font("Consolas", Font.PLAIN, 12);

    private ChuDeGiaoDien() {}

    public static void caiDatGiaoDienHeThong() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Giữ LookAndFeel mặc định nếu hệ điều hành không hỗ trợ
        }
        UIManager.put("Label.font", FONT_THUONG);
        UIManager.put("Button.font", FONT_DAM);
        UIManager.put("TextField.font", FONT_THUONG);
        UIManager.put("PasswordField.font", FONT_THUONG);
        UIManager.put("TextArea.font", FONT_THUONG);
        UIManager.put("ComboBox.font", FONT_THUONG);
        UIManager.put("Table.font", FONT_THUONG);
        UIManager.put("TableHeader.font", FONT_DAM);
        UIManager.put("TabbedPane.font", FONT_DAM);
    }

    public static Border vienThe(int dem_trong) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(VIEN_NHE, 1, true),
                BorderFactory.createEmptyBorder(dem_trong, dem_trong, dem_trong, dem_trong)
        );
    }

    public static JPanel taoThe(String tieu_de) {
        JPanel pnl_the = new JPanel(new BorderLayout(10, 10));
        pnl_the.setBackground(NEN_THE);
        pnl_the.setBorder(vienThe(14));
        if (tieu_de != null && !tieu_de.isBlank()) {
            JLabel lbl_tieu_de = new JLabel(tieu_de);
            lbl_tieu_de.setFont(FONT_TIEU_DE_VUA);
            lbl_tieu_de.setForeground(MAU_CHU_CHINH);
            lbl_tieu_de.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
            pnl_the.add(lbl_tieu_de, BorderLayout.NORTH);
        }
        return pnl_the;
    }

    public static JButton taoNutChinh(String nhan) {
        JButton btn = new JButton(nhan);
        btn.setFont(FONT_DAM);
        btn.setBackground(MAU_CHU_DAO);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return btn;
    }

    public static JButton taoNutPhu(String nhan) {
        JButton btn = new JButton(nhan);
        btn.setFont(FONT_DAM);
        btn.setBackground(new Color(241, 245, 249));
        btn.setForeground(MAU_CHU_CHINH);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(VIEN_NHE, 1),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)
        ));
        return btn;
    }

    public static JButton taoNutNguyHiem(String nhan) {
        JButton btn = taoNutChinh(nhan);
        btn.setBackground(MAU_LOI);
        return btn;
    }

    public static JButton taoNutThanhCong(String nhan) {
        JButton btn = taoNutChinh(nhan);
        btn.setBackground(MAU_THANH_CONG);
        return btn;
    }

    public static JTextField taoONhap(int so_cot) {
        JTextField txt = new JTextField(so_cot);
        chuanHoaONhap(txt);
        return txt;
    }

    public static JPasswordField taoOMatKhau(int so_cot) {
        JPasswordField txt = new JPasswordField(so_cot);
        chuanHoaONhap(txt);
        return txt;
    }

    public static void chuanHoaONhap(JComponent comp) {
        comp.setFont(FONT_THUONG);
        comp.setPreferredSize(new Dimension(comp.getPreferredSize().width, 32));
        comp.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
    }

    public static JLabel taoNhanDam(String noi_dung) {
        JLabel lbl = new JLabel(noi_dung);
        lbl.setFont(FONT_DAM);
        lbl.setForeground(MAU_CHU_CHINH);
        return lbl;
    }
}
