package UI;

import account.ThongTinTaiKhoan;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.Objects;

/**
 * <<UI>> Cửa sổ chính (JFrame) của hệ thống VoteGuard:
 * Điều hướng phân vai trò, hiển thị trạng thái (Đang xử lý / Thành công / Lỗi / Không đủ quyền)
 * và bảo vệ truy cập màn hình theo quyền RBAC.
 */
public class KhungChinhVoteGuard extends JFrame {

    public static final String MAN_XAC_THUC = "XAC_THUC";
    public static final String MAN_CU_TRI = "CU_TRI";
    public static final String MAN_QUAN_TRI = "QUAN_TRI";
    public static final String MAN_KIEM_PHIEU = "KIEM_PHIEU";
    public static final String MAN_KHONG_DU_QUYEN = "KHONG_DU_QUYEN";

    private final BoDichVuHeThong bo_dich_vu;
    private ThongTinTaiKhoan tai_khoan_hien_tai;

    private final CardLayout bo_cuc_the = new CardLayout();
    private final JPanel pnl_noi_dung_chinh = new JPanel(bo_cuc_the);

    private final JLabel lbl_thong_tin_phien = new JLabel("Chưa đăng nhập");
    private final JLabel lbl_vai_tro_badge = new JLabel("KHÁCH");
    private final JLabel lbl_che_do_db = new JLabel();

    private final JButton btn_nav_cu_tri = ChuDeGiaoDien.taoNutPhu("Không gian Cử tri (UC4)");
    private final JButton btn_nav_quan_tri = ChuDeGiaoDien.taoNutPhu("Quản trị & Bầu cử (UC2-3)");
    private final JButton btn_nav_kiem_phieu = ChuDeGiaoDien.taoNutPhu("Kiểm phiếu & Kiểm toán (UC5)");
    private final JButton btn_dang_xuat = ChuDeGiaoDien.taoNutNguyHiem("Đăng xuất");

    private final JPanel pnl_trang_thai = new JPanel(new BorderLayout(10, 0));
    private final JLabel lbl_trang_thai = new JLabel("Sẵn sàng.");
    private final JProgressBar thanh_tien_trinh = new JProgressBar();

    private final ManHinhXacThuc mh_xac_thuc;
    private final ManHinhCuTri mh_cu_tri;
    private final ManHinhQuanTri mh_quan_tri;
    private final ManHinhKiemPhieuKiemToan mh_kiem_phieu;

    public KhungChinhVoteGuard(BoDichVuHeThong bo_dich_vu) {
        this.bo_dich_vu = Objects.requireNonNull(bo_dich_vu, "bo_dich_vu không được null");
        setTitle("VoteGuard - Hệ thống Bỏ phiếu Điện tử Ẩn danh (Java Swing + MySQL 8.0)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 760));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        this.mh_xac_thuc = new ManHinhXacThuc(bo_dich_vu, this);
        this.mh_cu_tri = new ManHinhCuTri(bo_dich_vu, this);
        this.mh_quan_tri = new ManHinhQuanTri(bo_dich_vu, this);
        this.mh_kiem_phieu = new ManHinhKiemPhieuKiemToan(bo_dich_vu, this);

        khoiTaoThanhTieuDe();
        khoiTaoThanhTrangThai();
        khoiTaoKhuVucChinh();
        capNhatGiaoDienTheoPhien();
    }

    private void khoiTaoThanhTieuDe() {
        JPanel pnl_header = new JPanel(new BorderLayout(12, 8));
        pnl_header.setBackground(ChuDeGiaoDien.NEN_TIEU_DE);
        pnl_header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JPanel pnl_trai = new JPanel();
        pnl_trai.setOpaque(false);
        pnl_trai.setLayout(new BoxLayout(pnl_trai, BoxLayout.Y_AXIS));
        JLabel lbl_logo = new JLabel("VOTEGUARD | BỎ PHIẾU ĐIỆN TỬ ẨN DANH");
        lbl_logo.setFont(ChuDeGiaoDien.FONT_TIEU_DE_LON);
        lbl_logo.setForeground(Color.WHITE);
        lbl_che_do_db.setText("Nguồn dữ liệu: " + bo_dich_vu.mo_ta_ket_noi);
        lbl_che_do_db.setFont(ChuDeGiaoDien.FONT_NHO);
        lbl_che_do_db.setForeground(ChuDeGiaoDien.MAU_CHU_NHAT);
        pnl_trai.add(lbl_logo);
        pnl_trai.add(Box.createVerticalStrut(2));
        pnl_trai.add(lbl_che_do_db);

        JPanel pnl_phai = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        pnl_phai.setOpaque(false);

        lbl_thong_tin_phien.setForeground(Color.WHITE);
        lbl_thong_tin_phien.setFont(ChuDeGiaoDien.FONT_DAM);

        lbl_vai_tro_badge.setOpaque(true);
        lbl_vai_tro_badge.setBackground(ChuDeGiaoDien.MAU_CHU_DAO);
        lbl_vai_tro_badge.setForeground(Color.WHITE);
        lbl_vai_tro_badge.setFont(ChuDeGiaoDien.FONT_NHO);
        lbl_vai_tro_badge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        btn_nav_cu_tri.addActionListener(e -> moManHinh(MAN_CU_TRI));
        btn_nav_quan_tri.addActionListener(e -> moManHinh(MAN_QUAN_TRI));
        btn_nav_kiem_phieu.addActionListener(e -> moManHinh(MAN_KIEM_PHIEU));
        btn_dang_xuat.addActionListener(e -> dangXuat());

        pnl_phai.add(lbl_thong_tin_phien);
        pnl_phai.add(lbl_vai_tro_badge);
        pnl_phai.add(btn_nav_cu_tri);
        pnl_phai.add(btn_nav_quan_tri);
        pnl_phai.add(btn_nav_kiem_phieu);
        pnl_phai.add(btn_dang_xuat);

        pnl_header.add(pnl_trai, BorderLayout.WEST);
        pnl_header.add(pnl_phai, BorderLayout.EAST);
        add(pnl_header, BorderLayout.NORTH);
    }

    private void khoiTaoKhuVucChinh() {
        pnl_noi_dung_chinh.setBackground(ChuDeGiaoDien.NEN_CHINH);
        pnl_noi_dung_chinh.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        pnl_noi_dung_chinh.add(mh_xac_thuc, MAN_XAC_THUC);
        pnl_noi_dung_chinh.add(mh_cu_tri, MAN_CU_TRI);
        pnl_noi_dung_chinh.add(mh_quan_tri, MAN_QUAN_TRI);
        pnl_noi_dung_chinh.add(mh_kiem_phieu, MAN_KIEM_PHIEU);
        pnl_noi_dung_chinh.add(taoManKhongDuQuyen(), MAN_KHONG_DU_QUYEN);

        add(pnl_noi_dung_chinh, BorderLayout.CENTER);
    }

    private JPanel taoManKhongDuQuyen() {
        JPanel pnl = ChuDeGiaoDien.taoThe("403 - Không đủ quyền truy cập");
        JLabel lbl_tb = new JLabel(
                "<html><div style='text-align:center'>Tài khoản hiện tại không có quyền mở phân hệ này.<br/>"
                        + "Vui lòng đăng nhập bằng tài khoản đúng vai trò (VOTER / ADMIN / AUDITOR).</div></html>",
                SwingConstants.CENTER
        );
        lbl_tb.setFont(ChuDeGiaoDien.FONT_TIEU_DE_VUA);
        lbl_tb.setForeground(ChuDeGiaoDien.MAU_LOI);
        pnl.add(lbl_tb, BorderLayout.CENTER);
        return pnl;
    }

    private void khoiTaoThanhTrangThai() {
        pnl_trang_thai.setBackground(new Color(241, 245, 249));
        pnl_trang_thai.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, ChuDeGiaoDien.VIEN_NHE),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        lbl_trang_thai.setFont(ChuDeGiaoDien.FONT_DAM);
        lbl_trang_thai.setForeground(ChuDeGiaoDien.MAU_CHU_PHU);

        thanh_tien_trinh.setIndeterminate(true);
        thanh_tien_trinh.setPreferredSize(new Dimension(160, 14));
        thanh_tien_trinh.setVisible(false);

        pnl_trang_thai.add(lbl_trang_thai, BorderLayout.CENTER);
        pnl_trang_thai.add(thanh_tien_trinh, BorderLayout.EAST);
        add(pnl_trang_thai, BorderLayout.SOUTH);
    }

    public void dangNhapThanhCong(ThongTinTaiKhoan tai_khoan) {
        this.tai_khoan_hien_tai = tai_khoan;
        capNhatGiaoDienTheoPhien();
        String vai_tro = tai_khoan.vai_tro().toUpperCase();
        switch (vai_tro) {
            case "ADMIN" -> moManHinh(MAN_QUAN_TRI);
            case "AUDITOR" -> moManHinh(MAN_KIEM_PHIEU);
            default -> moManHinh(MAN_CU_TRI);
        }
        hienThiThanhCong("Đăng nhập thành công với vai trò " + vai_tro + " (" + tai_khoan.email() + ")");
    }

    public void dangXuat() {
        this.tai_khoan_hien_tai = null;
        mh_cu_tri.datLaiKhiDangXuat();
        capNhatGiaoDienTheoPhien();
        hienThiThongTin("Đã đăng xuất khỏi phiên làm việc.");
    }

    public void moManHinh(String ma_man_hinh) {
        if (tai_khoan_hien_tai == null) {
            bo_cuc_the.show(pnl_noi_dung_chinh, MAN_XAC_THUC);
            return;
        }
        String vai_tro = tai_khoan_hien_tai.vai_tro().toUpperCase();
        if (MAN_QUAN_TRI.equals(ma_man_hinh) && !"ADMIN".equals(vai_tro)) {
            bo_cuc_the.show(pnl_noi_dung_chinh, MAN_KHONG_DU_QUYEN);
            hienThiLoi(403, "Không đủ quyền truy cập bảng điều khiển Quản trị (chỉ dành cho ADMIN).");
            return;
        }
        if (MAN_CU_TRI.equals(ma_man_hinh) && !"VOTER".equals(vai_tro)) {
            bo_cuc_the.show(pnl_noi_dung_chinh, MAN_KHONG_DU_QUYEN);
            hienThiLoi(403, "Không gian bỏ phiếu chỉ dành cho tài khoản vai trò VOTER.");
            return;
        }

        bo_cuc_the.show(pnl_noi_dung_chinh, ma_man_hinh);
        switch (ma_man_hinh) {
            case MAN_CU_TRI -> mh_cu_tri.taiDuLieu(tai_khoan_hien_tai);
            case MAN_QUAN_TRI -> mh_quan_tri.taiDuLieu(tai_khoan_hien_tai);
            case MAN_KIEM_PHIEU -> mh_kiem_phieu.taiDuLieu(tai_khoan_hien_tai);
            default -> {
            }
        }
    }

    private void capNhatGiaoDienTheoPhien() {
        boolean da_dang_nhap = tai_khoan_hien_tai != null;
        btn_dang_xuat.setVisible(da_dang_nhap);

        if (!da_dang_nhap) {
            lbl_thong_tin_phien.setText("Chưa đăng nhập");
            lbl_vai_tro_badge.setText("KHÁCH");
            lbl_vai_tro_badge.setBackground(ChuDeGiaoDien.MAU_CHU_PHU);
            btn_nav_cu_tri.setVisible(false);
            btn_nav_quan_tri.setVisible(false);
            btn_nav_kiem_phieu.setVisible(false);
            bo_cuc_the.show(pnl_noi_dung_chinh, MAN_XAC_THUC);
            return;
        }

        String vai_tro = tai_khoan_hien_tai.vai_tro().toUpperCase();
        lbl_thong_tin_phien.setText(tai_khoan_hien_tai.ten_ho_va_ten() + " (" + tai_khoan_hien_tai.email() + ")");
        lbl_vai_tro_badge.setText(vai_tro);
        lbl_vai_tro_badge.setBackground(switch (vai_tro) {
            case "ADMIN" -> new Color(124, 58, 237);
            case "AUDITOR" -> new Color(14, 116, 144);
            default -> ChuDeGiaoDien.MAU_CHU_DAO;
        });

        btn_nav_cu_tri.setVisible("VOTER".equals(vai_tro));
        btn_nav_quan_tri.setVisible("ADMIN".equals(vai_tro));
        btn_nav_kiem_phieu.setVisible(true);
    }

    public ThongTinTaiKhoan layTaiKhoanHienTai() {
        return tai_khoan_hien_tai;
    }

    public void hienThiDangXuLy(String thong_bao) {
        pnl_trang_thai.setBackground(ChuDeGiaoDien.NEN_CANH_BAO);
        lbl_trang_thai.setForeground(ChuDeGiaoDien.MAU_CANH_BAO);
        lbl_trang_thai.setText("ĐANG XỬ LÝ: " + thong_bao);
        thanh_tien_trinh.setVisible(true);
    }

    public void hienThiThanhCong(String thong_bao) {
        pnl_trang_thai.setBackground(ChuDeGiaoDien.NEN_THANH_CONG);
        lbl_trang_thai.setForeground(ChuDeGiaoDien.MAU_THANH_CONG);
        lbl_trang_thai.setText("THÀNH CÔNG: " + thong_bao);
        thanh_tien_trinh.setVisible(false);
    }

    public void hienThiLoi(int ma_loi, String thong_bao) {
        pnl_trang_thai.setBackground(ChuDeGiaoDien.NEN_LOI);
        lbl_trang_thai.setForeground(ChuDeGiaoDien.MAU_LOI);
        String tien_to = ma_loi == 403 ? "KHÔNG ĐỦ QUYỀN (403)" : "LỖI (" + ma_loi + ")";
        lbl_trang_thai.setText(tien_to + ": " + thong_bao);
        thanh_tien_trinh.setVisible(false);
    }

    public void hienThiThongTin(String thong_bao) {
        pnl_trang_thai.setBackground(new Color(241, 245, 249));
        lbl_trang_thai.setForeground(ChuDeGiaoDien.MAU_CHU_PHU);
        lbl_trang_thai.setText(thong_bao);
        thanh_tien_trinh.setVisible(false);
    }
}
