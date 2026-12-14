package UI;

import account.DichVuQuanTriNguoiDung.ThongTinQuyenNguoiDung;
import account.DieuKhienQuanTriNguoiDung.PhanHoiQuanTri;
import account.ThongTinTaiKhoan;
import baucu.DieuKhienDanhSachHopLe.PhanHoiDanhSachHopLe;
import baucu.DieuKhienQuanLyBauCu.PhanHoiBauCu;
import baucu.DuLieuBauCu.*;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * <<UI>> Bảng điều khiển Quản trị (ADMIN — UC2, UC3A, UC3B):
 * - Tab 1: Quản trị người dùng (`vai_tro`, `tt_hoat_dong`)
 * - Tab 2: Tạo kỳ bầu cử, thêm ứng cử viên, chuyển trạng thái vòng đời (`CREATED -> OPEN -> CLOSED`)
 * - Tab 3: Nhập danh sách cử tri hợp lệ từ File (`FILE_IMPORT`) hoặc API cơ quan (`AUTHORITY_API`)
 */
public class ManHinhQuanTri extends JPanel {

    private final BoDichVuHeThong bo_dich_vu;
    private final KhungChinhVoteGuard khung_chinh;
    private ThongTinTaiKhoan tai_khoan;

    // Tab 1: Quản trị người dùng (UC2)
    private final DefaultTableModel model_nguoi_dung = new DefaultTableModel(
            new Object[]{"ID", "Email", "Họ và tên", "Vai trò", "Trạng thái"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tbl_nguoi_dung = new JTable(model_nguoi_dung);
    private final JComboBox<String> cbo_loc_vai_tro = new JComboBox<>(new String[]{"TẤT CẢ", "VOTER", "ADMIN", "AUDITOR"});
    private final JComboBox<String> cbo_vai_tro_moi = new JComboBox<>(new String[]{"VOTER", "ADMIN", "AUDITOR"});

    // Tab 2: Quản lý cuộc bầu cử & Ứng cử viên (UC3A)
    private final DefaultTableModel model_bau_cu = new DefaultTableModel(
            new Object[]{"ID", "Tiêu đề", "Loại ID", "Ngưỡng (k/n)", "Trạng thái"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tbl_bau_cu = new JTable(model_bau_cu);
    private final DefaultTableModel model_ucv = new DefaultTableModel(
            new Object[]{"ID", "Mã UCV", "Họ tên", "Chức vụ", "Thứ tự"}, 0
    ) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tbl_ucv = new JTable(model_ucv);
    private final JLabel lbl_thong_ke_ky = new JLabel("Chọn 01 cuộc bầu cử để xem thống kê chi tiết.");

    private final JTextField txt_bc_tieu_de = ChuDeGiaoDien.taoONhap(20);
    private final JTextField txt_bc_mo_ta = ChuDeGiaoDien.taoONhap(20);
    private final JComboBox<String> cbo_bc_loai_id = new JComboBox<>(new String[]{"CCCD", "MSSV", "EMPLOYEE_ID"});
    private final JSpinner spn_nguong_k = new JSpinner(new SpinnerNumberModel(3, 2, 20, 1));
    private final JSpinner spn_manh_n = new JSpinner(new SpinnerNumberModel(5, 2, 30, 1));
    private final JSpinner spn_so_ngay = new JSpinner(new SpinnerNumberModel(7, 1, 365, 1));

    private final JTextField txt_ucv_ma = ChuDeGiaoDien.taoONhap(8);
    private final JTextField txt_ucv_ten = ChuDeGiaoDien.taoONhap(16);
    private final JTextField txt_ucv_chuc_vu = ChuDeGiaoDien.taoONhap(12);
    private final JTextField txt_ucv_chuong_trinh = ChuDeGiaoDien.taoONhap(16);

    // Tab 3: Nhập danh sách cử tri hợp lệ (UC3B)
    private final JComboBox<String> cbo_wl_ky = new JComboBox<>();
    private final JComboBox<String> cbo_wl_nguon = new JComboBox<>(new String[]{"FILE_IMPORT", "AUTHORITY_API"});
    private final JTextField txt_wl_tham_chieu = ChuDeGiaoDien.taoONhap(20);
    private final JTextArea txt_wl_danh_sach = new JTextArea(8, 36);
    private final JLabel lbl_wl_ket_qua = new JLabel(" ");

    public ManHinhQuanTri(BoDichVuHeThong bo_dich_vu, KhungChinhVoteGuard khung_chinh) {
        this.bo_dich_vu = bo_dich_vu;
        this.khung_chinh = khung_chinh;
        setOpaque(false);
        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("1. Quản trị Người dùng (UC2)", taoTabNguoiDung());
        tabs.addTab("2. Cuộc bầu cử & Ứng cử viên (UC3A)", taoTabBauCu());
        tabs.addTab("3. Nhập Danh sách Cử tri Hợp lệ (UC3B)", taoTabWhitelist());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel taoTabNguoiDung() {
        JPanel pnl = new JPanel(new BorderLayout(10, 10));
        pnl.setBackground(ChuDeGiaoDien.NEN_THE);
        pnl.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel pnl_top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pnl_top.setOpaque(false);
        pnl_top.add(ChuDeGiaoDien.taoNhanDam("Lọc vai trò:"));
        pnl_top.add(cbo_loc_vai_tro);
        JButton btn_tai = ChuDeGiaoDien.taoNutPhu("Tải danh sách");
        btn_tai.addActionListener(e -> taiDanhSachNguoiDung());
        pnl_top.add(btn_tai);

        pnl_top.add(ChuDeGiaoDien.taoNhanDam(" | Vai trò mới:"));
        pnl_top.add(cbo_vai_tro_moi);
        JButton btn_doi_vt = ChuDeGiaoDien.taoNutChinh("Cập nhật vai trò");
        btn_doi_vt.addActionListener(e -> thucHienDoiVaiTro());
        pnl_top.add(btn_doi_vt);

        JButton btn_mo_khoa = ChuDeGiaoDien.taoNutThanhCong("Mở khóa");
        btn_mo_khoa.addActionListener(e -> thucHienDoiTrangThai(true));
        JButton btn_khoa = ChuDeGiaoDien.taoNutNguyHiem("Khóa tài khoản");
        btn_khoa.addActionListener(e -> thucHienDoiTrangThai(false));
        pnl_top.add(btn_mo_khoa);
        pnl_top.add(btn_khoa);

        tbl_nguoi_dung.setRowHeight(26);
        pnl.add(pnl_top, BorderLayout.NORTH);
        pnl.add(new JScrollPane(tbl_nguoi_dung), BorderLayout.CENTER);
        return pnl;
    }

    private JPanel taoTabBauCu() {
        JPanel pnl = new JPanel(new GridLayout(1, 2, 12, 12));
        pnl.setBackground(ChuDeGiaoDien.NEN_CHINH);
        pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Cột trái: Tạo mới + Danh sách kỳ + Chuyển trạng thái
        JPanel pnl_trai = new JPanel(new BorderLayout(8, 8));
        pnl_trai.setOpaque(false);

        JPanel pnl_form_tao = ChuDeGiaoDien.taoThe("Tạo cuộc bầu cử mới (tự sinh key_bau_cu)");
        JPanel pnl_luoi = new JPanel(new GridBagLayout());
        pnl_luoi.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        pnl_luoi.add(ChuDeGiaoDien.taoNhanDam("Tiêu đề:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        pnl_luoi.add(txt_bc_tieu_de, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        pnl_luoi.add(ChuDeGiaoDien.taoNhanDam("Mô tả:"), gbc);
        gbc.gridx = 1;
        pnl_luoi.add(txt_bc_mo_ta, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        pnl_luoi.add(ChuDeGiaoDien.taoNhanDam("Loại ID & Thời hạn:"), gbc);
        JPanel pnl_dong = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pnl_dong.setOpaque(false);
        pnl_dong.add(cbo_bc_loai_id);
        pnl_dong.add(new JLabel("k:"));
        pnl_dong.add(spn_nguong_k);
        pnl_dong.add(new JLabel("n:"));
        pnl_dong.add(spn_manh_n);
        pnl_dong.add(new JLabel("Số ngày:"));
        pnl_dong.add(spn_so_ngay);
        gbc.gridx = 1;
        pnl_luoi.add(pnl_dong, gbc);

        JButton btn_tao_bc = ChuDeGiaoDien.taoNutChinh("Tạo cuộc bầu cử (CREATED)");
        btn_tao_bc.addActionListener(e -> thucHienTaoBauCu());
        gbc.gridx = 1; gbc.gridy = 3;
        pnl_luoi.add(btn_tao_bc, gbc);
        pnl_form_tao.add(pnl_luoi, BorderLayout.CENTER);

        JPanel pnl_ds_bc = ChuDeGiaoDien.taoThe("Danh sách & Vòng đời cuộc bầu cử");
        tbl_bau_cu.setRowHeight(25);
        tbl_bau_cu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                taiChiTietBauCuDangChon();
            }
        });
        pnl_ds_bc.add(new JScrollPane(tbl_bau_cu), BorderLayout.CENTER);

        JPanel pnl_nut_tt = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pnl_nut_tt.setOpaque(false);
        JButton btn_mo_ky = ChuDeGiaoDien.taoNutThanhCong("Mở bỏ phiếu (OPEN)");
        btn_mo_ky.addActionListener(e -> thucHienChuyenTrangThai("OPEN"));
        JButton btn_dong_ky = ChuDeGiaoDien.taoNutNguyHiem("Đóng bỏ phiếu (CLOSED)");
        btn_dong_ky.addActionListener(e -> thucHienChuyenTrangThai("CLOSED"));
        JButton btn_tai_lai = ChuDeGiaoDien.taoNutPhu("Làm mới");
        btn_tai_lai.addActionListener(e -> taiDanhSachBauCu());
        pnl_nut_tt.add(btn_mo_ky);
        pnl_nut_tt.add(btn_dong_ky);
        pnl_nut_tt.add(btn_tai_lai);

        JPanel pnl_duoi_trai = new JPanel(new BorderLayout(4, 4));
        pnl_duoi_trai.setOpaque(false);
        lbl_thong_ke_ky.setFont(ChuDeGiaoDien.FONT_NHO);
        lbl_thong_ke_ky.setForeground(ChuDeGiaoDien.MAU_CHU_DAO);
        pnl_duoi_trai.add(lbl_thong_ke_ky, BorderLayout.NORTH);
        pnl_duoi_trai.add(pnl_nut_tt, BorderLayout.SOUTH);
        pnl_ds_bc.add(pnl_duoi_trai, BorderLayout.SOUTH);

        pnl_trai.add(pnl_form_tao, BorderLayout.NORTH);
        pnl_trai.add(pnl_ds_bc, BorderLayout.CENTER);

        // Cột phải: Quản lý ứng cử viên của kỳ đang chọn
        JPanel pnl_phai = ChuDeGiaoDien.taoThe("Ứng cử viên của kỳ đang chọn (chỉ thêm khi CREATED)");
        JPanel pnl_form_ucv = new JPanel(new GridLayout(5, 2, 6, 6));
        pnl_form_ucv.setOpaque(false);
        pnl_form_ucv.add(ChuDeGiaoDien.taoNhanDam("Mã UCV:"));
        pnl_form_ucv.add(txt_ucv_ma);
        pnl_form_ucv.add(ChuDeGiaoDien.taoNhanDam("Họ và tên:"));
        pnl_form_ucv.add(txt_ucv_ten);
        pnl_form_ucv.add(ChuDeGiaoDien.taoNhanDam("Nhóm chức vụ:"));
        pnl_form_ucv.add(txt_ucv_chuc_vu);
        pnl_form_ucv.add(ChuDeGiaoDien.taoNhanDam("Chương trình:"));
        pnl_form_ucv.add(txt_ucv_chuong_trinh);
        pnl_form_ucv.add(new JLabel());
        JButton btn_them_ucv = ChuDeGiaoDien.taoNutChinh("Thêm ứng cử viên");
        btn_them_ucv.addActionListener(e -> thucHienThemUngCuVien());
        pnl_form_ucv.add(btn_them_ucv);

        tbl_ucv.setRowHeight(25);
        pnl_phai.add(pnl_form_ucv, BorderLayout.NORTH);
        pnl_phai.add(new JScrollPane(tbl_ucv), BorderLayout.CENTER);

        pnl.add(pnl_trai);
        pnl.add(pnl_phai);
        return pnl;
    }

    private JPanel taoTabWhitelist() {
        JPanel pnl = ChuDeGiaoDien.taoThe("Nhập & Đồng bộ Danh sách Cử tri Hợp lệ (UC3B)");
        JPanel pnl_noi_dung = new JPanel();
        pnl_noi_dung.setOpaque(false);
        pnl_noi_dung.setLayout(new BoxLayout(pnl_noi_dung, BoxLayout.Y_AXIS));

        JPanel pnl_hang1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        pnl_hang1.setOpaque(false);
        pnl_hang1.add(ChuDeGiaoDien.taoNhanDam("Chọn kỳ bầu cử:"));
        cbo_wl_ky.setPreferredSize(new java.awt.Dimension(320, 32));
        pnl_hang1.add(cbo_wl_ky);
        pnl_hang1.add(ChuDeGiaoDien.taoNhanDam("Nguồn:"));
        pnl_hang1.add(cbo_wl_nguon);
        pnl_noi_dung.add(pnl_hang1);

        JPanel pnl_hang2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        pnl_hang2.setOpaque(false);
        pnl_hang2.add(ChuDeGiaoDien.taoNhanDam("Mã tham chiếu nguồn (tên file / mã API):"));
        txt_wl_tham_chieu.setText("API_CONG_DAN_2026");
        pnl_hang2.add(txt_wl_tham_chieu);
        JButton btn_chon_file = ChuDeGiaoDien.taoNutPhu("Chọn File CSV/TXT...");
        btn_chon_file.addActionListener(e -> chonFileDanhSachId());
        pnl_hang2.add(btn_chon_file);
        pnl_noi_dung.add(pnl_hang2);

        txt_wl_danh_sach.setFont(ChuDeGiaoDien.FONT_MA);
        txt_wl_danh_sach.setText("079200001004\n079200001005\n079200001006");
        JScrollPane cuon_wl = new JScrollPane(txt_wl_danh_sach);
        cuon_wl.setBorder(BorderFactory.createTitledBorder("Danh sách CCCD/MSSV thô (phân tách theo dòng hoặc dấu phẩy; hệ thống sẽ băm HMAC trước khi lưu)"));
        pnl_noi_dung.add(cuon_wl);

        JPanel pnl_hang3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        pnl_hang3.setOpaque(false);
        JButton btn_nhap_wl = ChuDeGiaoDien.taoNutThanhCong("Băm theo khóa kỳ & Nhập vào ds_cu_tri_hop_le");
        btn_nhap_wl.addActionListener(e -> thucHienNhapWhitelist());
        pnl_hang3.add(btn_nhap_wl);
        lbl_wl_ket_qua.setFont(ChuDeGiaoDien.FONT_DAM);
        pnl_hang3.add(lbl_wl_ket_qua);
        pnl_noi_dung.add(pnl_hang3);

        pnl.add(pnl_noi_dung, BorderLayout.CENTER);
        return pnl;
    }

    public void taiDuLieu(ThongTinTaiKhoan tai_khoan_dn) {
        this.tai_khoan = tai_khoan_dn;
        taiDanhSachNguoiDung();
        taiDanhSachBauCu();
    }

    private void taiDanhSachNguoiDung() {
        if (tai_khoan == null) return;
        String loc = (String) cbo_loc_vai_tro.getSelectedItem();
        String vai_tro_loc = "TẤT CẢ".equals(loc) ? null : loc;

        new SwingWorker<PhanHoiQuanTri<List<ThongTinQuyenNguoiDung>>, Void>() {
            @Override
            protected PhanHoiQuanTri<List<ThongTinQuyenNguoiDung>> doInBackground() {
                return bo_dich_vu.dk_quan_tri.xuLyLayDanhSach(tai_khoan.id_nguoi_dung(), vai_tro_loc, null);
            }

            @Override
            protected void done() {
                try {
                    var ph = get();
                    model_nguoi_dung.setRowCount(0);
                    if (ph.thanh_cong() && ph.du_lieu() != null) {
                        for (ThongTinQuyenNguoiDung item : ph.du_lieu()) {
                            var tk = item.tai_khoan();
                            model_nguoi_dung.addRow(new Object[]{
                                    tk.id_nguoi_dung(), tk.email(), tk.ten_ho_va_ten(),
                                    tk.vai_tro(), tk.tt_hoat_dong() ? "HOẠT ĐỘNG" : "BỊ KHÓA"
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

    private void thucHienDoiVaiTro() {
        int dong = tbl_nguoi_dung.getSelectedRow();
        if (dong < 0 || tai_khoan == null) {
            khung_chinh.hienThiLoi(400, "Vui lòng chọn 01 tài khoản trong bảng.");
            return;
        }
        long id_muc_tieu = ((Number) model_nguoi_dung.getValueAt(dong, 0)).longValue();
        String vai_tro_moi = (String) cbo_vai_tro_moi.getSelectedItem();

        khung_chinh.hienThiDangXuLy("Đang cập nhật vai trò người dùng #" + id_muc_tieu + "...");
        new SwingWorker<PhanHoiQuanTri<ThongTinQuyenNguoiDung>, Void>() {
            @Override
            protected PhanHoiQuanTri<ThongTinQuyenNguoiDung> doInBackground() {
                return bo_dich_vu.dk_quan_tri.xuLyDoiVaiTro(tai_khoan.id_nguoi_dung(), id_muc_tieu, vai_tro_moi);
            }

            @Override
            protected void done() {
                try {
                    var ph = get();
                    if (ph.thanh_cong()) {
                        khung_chinh.hienThiThanhCong(ph.thong_bao());
                        taiDanhSachNguoiDung();
                    } else {
                        khung_chinh.hienThiLoi(ph.ma_trang_thai(), ph.thong_bao());
                    }
                } catch (Exception ex) {
                    khung_chinh.hienThiLoi(500, ex.getMessage());
                }
            }
        }.execute();
    }

    private void thucHienDoiTrangThai(boolean tt_moi) {
        int dong = tbl_nguoi_dung.getSelectedRow();
        if (dong < 0 || tai_khoan == null) {
            khung_chinh.hienThiLoi(400, "Vui lòng chọn 01 tài khoản trong bảng.");
            return;
        }
        long id_muc_tieu = ((Number) model_nguoi_dung.getValueAt(dong, 0)).longValue();
        khung_chinh.hienThiDangXuLy("Đang cập nhật trạng thái hoạt động...");
        new SwingWorker<PhanHoiQuanTri<ThongTinQuyenNguoiDung>, Void>() {
            @Override
            protected PhanHoiQuanTri<ThongTinQuyenNguoiDung> doInBackground() {
                return bo_dich_vu.dk_quan_tri.xuLyDoiTrangThaiHoatDong(tai_khoan.id_nguoi_dung(), id_muc_tieu, tt_moi);
            }

            @Override
            protected void done() {
                try {
                    var ph = get();
                    if (ph.thanh_cong()) {
                        khung_chinh.hienThiThanhCong(ph.thong_bao());
                        taiDanhSachNguoiDung();
                    } else {
                        khung_chinh.hienThiLoi(ph.ma_trang_thai(), ph.thong_bao());
                    }
                } catch (Exception ex) {
                    khung_chinh.hienThiLoi(500, ex.getMessage());
                }
            }
        }.execute();
    }

    private void taiDanhSachBauCu() {
        List<ThongTinBauCu> ds_bc = bo_dich_vu.dv_quan_ly_bau_cu.layDanhSachCuocBauCu(null);
        model_bau_cu.setRowCount(0);
        cbo_wl_ky.removeAllItems();
        for (ThongTinBauCu bc : ds_bc) {
            model_bau_cu.addRow(new Object[]{
                    bc.id_bau_cu(), bc.ten_tieu_de(), bc.loai_id_yeu_cau(),
                    bc.sl_nguong_k() + "/" + bc.sl_manh_n(), bc.tt_bau_cu()
            });
            if ("CREATED".equals(bc.tt_bau_cu()) || "OPEN".equals(bc.tt_bau_cu())) {
                cbo_wl_ky.addItem(bc.id_bau_cu() + " - " + bc.ten_tieu_de() + " (" + bc.tt_bau_cu() + ")");
            }
        }
        if (model_bau_cu.getRowCount() > 0) {
            tbl_bau_cu.setRowSelectionInterval(0, 0);
            taiChiTietBauCuDangChon();
        }
    }

    private Long layIdBauCuDangChon() {
        int dong = tbl_bau_cu.getSelectedRow();
        if (dong < 0) return null;
        return ((Number) model_bau_cu.getValueAt(dong, 0)).longValue();
    }

    private void taiChiTietBauCuDangChon() {
        Long id_bc = layIdBauCuDangChon();
        model_ucv.setRowCount(0);
        if (id_bc == null) {
            lbl_thong_ke_ky.setText("Chọn 01 cuộc bầu cử để xem thống kê.");
            return;
        }
        for (ThongTinUngCuVien ucv : bo_dich_vu.dv_quan_ly_bau_cu.layDanhSachUngCuVien(id_bc)) {
            model_ucv.addRow(new Object[]{
                    ucv.id_ung_cu_vien(), ucv.ma_ung_cu_vien(), ucv.ten_ho_va_ten(),
                    ucv.nhom_chuc_vu(), ucv.sl_thu_tu()
            });
        }
        ThongKeBauCu tk = bo_dich_vu.dv_quan_ly_bau_cu.layThongKeBauCu(id_bc);
        lbl_thong_ke_ky.setText(String.format(
                "Kỳ #%d | Ứng cử viên: %d | Cử tri hợp lệ: %d | Đã xác thực: %d | Phiếu trong hòm: %d",
                tk.id_bau_cu(), tk.sl_ung_cu_vien(), tk.sl_cu_tri_hop_le(), tk.sl_da_dang_ky(), tk.sl_phieu_da_nop()
        ));
    }

    private void thucHienTaoBauCu() {
        if (tai_khoan == null) return;
        int k = (Integer) spn_nguong_k.getValue();
        int n = (Integer) spn_manh_n.getValue();
        int so_ngay = (Integer) spn_so_ngay.getValue();
        Instant t_bat_dau = Instant.now().minus(5, ChronoUnit.MINUTES);
        Instant t_ket_thuc = Instant.now().plus(so_ngay, ChronoUnit.DAYS);

        YeuCauTaoBauCu yeu_cau = new YeuCauTaoBauCu(
                txt_bc_tieu_de.getText(),
                txt_bc_mo_ta.getText(),
                (String) cbo_bc_loai_id.getSelectedItem(),
                bo_dich_vu.dv_mat_ma.taoKhoaCongKhaiMau("KYMU"),
                bo_dich_vu.dv_mat_ma.taoKhoaCongKhaiMau("PHIEU"),
                k, n, t_bat_dau, t_ket_thuc
        );

        khung_chinh.hienThiDangXuLy("Đang tạo cuộc bầu cử và sinh key_bau_cu riêng...");
        new SwingWorker<PhanHoiBauCu<ThongTinBauCu>, Void>() {
            @Override
            protected PhanHoiBauCu<ThongTinBauCu> doInBackground() {
                return bo_dich_vu.dk_quan_ly_bau_cu.xuLyTaoBauCu(tai_khoan.id_nguoi_dung(), yeu_cau);
            }

            @Override
            protected void done() {
                try {
                    var ph = get();
                    if (ph.thanh_cong()) {
                        txt_bc_tieu_de.setText("");
                        txt_bc_mo_ta.setText("");
                        khung_chinh.hienThiThanhCong(ph.thong_bao());
                        taiDanhSachBauCu();
                    } else {
                        khung_chinh.hienThiLoi(ph.ma_trang_thai(), ph.thong_bao());
                    }
                } catch (Exception ex) {
                    khung_chinh.hienThiLoi(500, ex.getMessage());
                }
            }
        }.execute();
    }

    private void thucHienThemUngCuVien() {
        Long id_bc = layIdBauCuDangChon();
        if (id_bc == null || tai_khoan == null) {
            khung_chinh.hienThiLoi(400, "Vui lòng chọn 01 cuộc bầu cử ở trạng thái CREATED.");
            return;
        }
        int thu_tu = model_ucv.getRowCount() + 1;
        List<UngCuVienDauVao> ds = List.of(new UngCuVienDauVao(
                txt_ucv_ma.getText(),
                txt_ucv_ten.getText(),
                txt_ucv_chuc_vu.getText(),
                txt_ucv_chuong_trinh.getText(),
                thu_tu
        ));

        khung_chinh.hienThiDangXuLy("Đang thêm ứng cử viên...");
        new SwingWorker<PhanHoiBauCu<List<ThongTinUngCuVien>>, Void>() {
            @Override
            protected PhanHoiBauCu<List<ThongTinUngCuVien>> doInBackground() {
                return bo_dich_vu.dk_quan_ly_bau_cu.xuLyThemUngCuVien(tai_khoan.id_nguoi_dung(), id_bc, ds);
            }

            @Override
            protected void done() {
                try {
                    var ph = get();
                    if (ph.thanh_cong()) {
                        txt_ucv_ma.setText("");
                        txt_ucv_ten.setText("");
                        txt_ucv_chuc_vu.setText("");
                        txt_ucv_chuong_trinh.setText("");
                        khung_chinh.hienThiThanhCong(ph.thong_bao());
                        taiChiTietBauCuDangChon();
                    } else {
                        khung_chinh.hienThiLoi(ph.ma_trang_thai(), ph.thong_bao());
                    }
                } catch (Exception ex) {
                    khung_chinh.hienThiLoi(500, ex.getMessage());
                }
            }
        }.execute();
    }

    private void thucHienChuyenTrangThai(String tt_moi) {
        Long id_bc = layIdBauCuDangChon();
        if (id_bc == null || tai_khoan == null) {
            khung_chinh.hienThiLoi(400, "Vui lòng chọn 01 cuộc bầu cử.");
            return;
        }
        khung_chinh.hienThiDangXuLy("Đang chuyển trạng thái kỳ #" + id_bc + " sang " + tt_moi + "...");
        new SwingWorker<PhanHoiBauCu<String>, Void>() {
            @Override
            protected PhanHoiBauCu<String> doInBackground() {
                return bo_dich_vu.dk_quan_ly_bau_cu.xuLyChuyenTrangThai(tai_khoan.id_nguoi_dung(), id_bc, tt_moi);
            }

            @Override
            protected void done() {
                try {
                    var ph = get();
                    if (ph.thanh_cong()) {
                        khung_chinh.hienThiThanhCong("Đã chuyển kỳ #" + id_bc + " sang " + ph.du_lieu());
                        taiDanhSachBauCu();
                    } else {
                        khung_chinh.hienThiLoi(ph.ma_trang_thai(), ph.thong_bao());
                    }
                } catch (Exception ex) {
                    khung_chinh.hienThiLoi(500, ex.getMessage());
                }
            }
        }.execute();
    }

    private void chonFileDanhSachId() {
        JFileChooser bo_chon = new JFileChooser();
        bo_chon.setFileFilter(new FileNameExtensionFilter("CSV / TXT Files", "csv", "txt"));
        if (bo_chon.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File tep = bo_chon.getSelectedFile();
            try {
                String noi_dung = Files.readString(tep.toPath(), StandardCharsets.UTF_8);
                cbo_wl_nguon.setSelectedItem("FILE_IMPORT");
                txt_wl_tham_chieu.setText(tep.getName());
                txt_wl_danh_sach.setText(noi_dung);
                khung_chinh.hienThiThanhCong("Đã đọc nội dung từ file " + tep.getName());
            } catch (Exception ex) {
                khung_chinh.hienThiLoi(400, "Không đọc được file: " + ex.getMessage());
            }
        }
    }

    private void thucHienNhapWhitelist() {
        Object muc_chon = cbo_wl_ky.getSelectedItem();
        if (muc_chon == null || tai_khoan == null) {
            khung_chinh.hienThiLoi(400, "Không có kỳ bầu cử nào đang CREATED hoặc OPEN để nhập danh sách.");
            return;
        }
        long id_bc = Long.parseLong(muc_chon.toString().split(" - ")[0].trim());
        String loai_nguon = (String) cbo_wl_nguon.getSelectedItem();
        String ma_tham_chieu = txt_wl_tham_chieu.getText();
        List<String> ds_id = bo_dich_vu.dv_danh_sach_hop_le.tachDanhSachIdTuVanBan(txt_wl_danh_sach.getText());

        khung_chinh.hienThiDangXuLy("Đang băm HMAC danh sách cử tri theo khóa riêng của kỳ #" + id_bc + "...");
        new SwingWorker<PhanHoiDanhSachHopLe, Void>() {
            @Override
            protected PhanHoiDanhSachHopLe doInBackground() {
                return bo_dich_vu.dk_danh_sach_hop_le.xuLyNhapDanhSachHopLe(
                        tai_khoan.id_nguoi_dung(), id_bc, loai_nguon, ma_tham_chieu, ds_id
                );
            }

            @Override
            protected void done() {
                try {
                    var ph = get();
                    if (ph.thanh_cong() && ph.du_lieu() != null) {
                        var kq = ph.du_lieu();
                        lbl_wl_ket_qua.setForeground(ChuDeGiaoDien.MAU_THANH_CONG);
                        lbl_wl_ket_qua.setText(String.format(
                                "Đã đọc: %d | Thêm mới: %d (Tổng hợp lệ kỳ #%d: %d)",
                                kq.sl_doc_vao(), kq.sl_them_moi(), kq.id_bau_cu(),
                                bo_dich_vu.dv_danh_sach_hop_le.demSoCuTriHopLe(kq.id_bau_cu())
                        ));
                        khung_chinh.hienThiThanhCong(ph.thong_bao());
                        taiDanhSachBauCu();
                    } else {
                        lbl_wl_ket_qua.setForeground(ChuDeGiaoDien.MAU_LOI);
                        lbl_wl_ket_qua.setText(ph.thong_bao());
                        khung_chinh.hienThiLoi(ph.ma_trang_thai(), ph.thong_bao());
                    }
                } catch (Exception ex) {
                    khung_chinh.hienThiLoi(500, ex.getMessage());
                }
            }
        }.execute();
    }
}
