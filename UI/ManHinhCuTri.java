package UI;

import account.ThongTinTaiKhoan;
import baucu.DieuKhienBoPhieuAnDanh.PhanHoiBoPhieu;
import baucu.DuLieuBauCu.ThongTinBauCu;
import baucu.DuLieuBauCu.ThongTinUngCuVien;
import baucu.DuLieuBoPhieu.KetQuaCapTokenAnDanh;
import baucu.DuLieuBoPhieu.KetQuaNopPhieu;
import baucu.DuLieuBoPhieu.KetQuaTraCuuBienNhan;
import baucu.DuLieuBoPhieu.TrangThaiDangKyCuTri;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * <<UI>> Không gian Cử tri (UC4):
 * - Chọn kỳ bầu cử đang OPEN
 * - Xác thực CCCD/ID theo loại yêu cầu của kỳ -> cấp token ẩn danh
 * - Cảnh báo bảo mật ẩn danh & bỏ phiếu mã hóa AES-256-GCM
 * - Hiển thị biên nhận (`hash_bien_nhan`) & tra cứu kiểm chứng biên nhận
 */
public class ManHinhCuTri extends JPanel {

    private record MucKyBauCu(ThongTinBauCu thong_tin) {
        @Override
        public String toString() {
            return "#" + thong_tin.id_bau_cu() + " - " + thong_tin.ten_tieu_de()
                    + " [" + thong_tin.loai_id_yeu_cau() + "]";
        }
    }

    private final BoDichVuHeThong bo_dich_vu;
    private final KhungChinhVoteGuard khung_chinh;
    private ThongTinTaiKhoan tai_khoan;

    private final JComboBox<MucKyBauCu> cbo_ky_bau_cu = new JComboBox<>();
    private final JButton btn_lam_moi_ky = ChuDeGiaoDien.taoNutPhu("Làm mới");
    private final JLabel lbl_loai_id = ChuDeGiaoDien.taoNhanDam("Mã định danh (CCCD):");
    private final JLabel lbl_trang_thai_dk = new JLabel("Trạng thái: UNCLAIMED");
    private final JTextField txt_id_cu_tri = ChuDeGiaoDien.taoONhap(20);
    private final JButton btn_xac_thuc_id = ChuDeGiaoDien.taoNutChinh("1. Xác thực & Cấp Token ẩn danh");

    private final JTextField txt_token_an_danh = ChuDeGiaoDien.taoONhap(34);
    private final JPanel pnl_danh_sach_ucv = new JPanel();
    private final ButtonGroup nhom_chon_ucv = new ButtonGroup();
    private final List<JRadioButton> ds_radio_ucv = new ArrayList<>();
    private final List<ThongTinUngCuVien> ds_ucv_hien_tai = new ArrayList<>();
    private final JButton btn_nop_phieu = ChuDeGiaoDien.taoNutThanhCong("2. Mã hóa & Nộp phiếu ẩn danh");

    private final JTextArea txt_bien_nhan = new JTextArea(4, 34);
    private final JTextField txt_tra_cuu_bien_nhan = ChuDeGiaoDien.taoONhap(36);
    private final JButton btn_tra_cuu_bien_nhan = ChuDeGiaoDien.taoNutPhu("Kiểm chứng biên nhận");
    private final JLabel lbl_kq_tra_cuu = new JLabel(" ");

    public ManHinhCuTri(BoDichVuHeThong bo_dich_vu, KhungChinhVoteGuard khung_chinh) {
        this.bo_dich_vu = bo_dich_vu;
        this.khung_chinh = khung_chinh;
        setOpaque(false);
        setLayout(new BorderLayout(12, 12));

        add(taoBannerBaoMat(), BorderLayout.NORTH);

        JPanel pnl_giua = new JPanel(new GridLayout(1, 2, 14, 14));
        pnl_giua.setOpaque(false);
        pnl_giua.add(taoTheXacThucVaToken());
        pnl_giua.add(taoTheBoPhieuVaBienNhan());
        add(pnl_giua, BorderLayout.CENTER);
    }

    private JPanel taoBannerBaoMat() {
        JPanel pnl = new JPanel(new BorderLayout(10, 6));
        pnl.setBackground(new Color(239, 246, 255));
        pnl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(147, 197, 253), 1, true),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JLabel lbl_tieu_de = new JLabel("CƠ CHẾ BẢO VỆ ẨN DANH VOTEGUARD (ZERO-FK & TÁCH DANH TÍNH)");
        lbl_tieu_de.setFont(ChuDeGiaoDien.FONT_DAM);
        lbl_tieu_de.setForeground(new Color(30, 64, 175));

        JLabel lbl_nd = new JLabel(
                "<html>CCCD/ID của bạn chỉ được băm HMAC-SHA256 theo khóa riêng của kỳ này để đối chiếu danh sách hợp lệ. "
                        + "Token ẩn danh không gắn với tài khoản và lá phiếu mã hóa AES-256-GCM được lưu ở bảng độc lập (không khóa ngoại tới người dùng, làm tròn khung 15 phút).</html>"
        );
        lbl_nd.setFont(ChuDeGiaoDien.FONT_NHO);
        lbl_nd.setForeground(ChuDeGiaoDien.MAU_CHU_CHINH);

        pnl.add(lbl_tieu_de, BorderLayout.NORTH);
        pnl.add(lbl_nd, BorderLayout.CENTER);
        return pnl;
    }

    private JPanel taoTheXacThucVaToken() {
        JPanel pnl_the = ChuDeGiaoDien.taoThe("Bước 1: Chọn kỳ OPEN & Xác thực danh tính (UC4A)");
        JPanel pnl_noi_dung = new JPanel();
        pnl_noi_dung.setOpaque(false);
        pnl_noi_dung.setLayout(new BoxLayout(pnl_noi_dung, BoxLayout.Y_AXIS));

        JPanel pnl_ky = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pnl_ky.setOpaque(false);
        pnl_ky.add(ChuDeGiaoDien.taoNhanDam("Kỳ bầu cử đang mở:"));
        cbo_ky_bau_cu.setPreferredSize(new java.awt.Dimension(310, 32));
        cbo_ky_bau_cu.addActionListener(e -> capNhatThongTinKyDangChon());
        btn_lam_moi_ky.addActionListener(e -> taiDuLieu(tai_khoan));
        pnl_ky.add(cbo_ky_bau_cu);
        pnl_ky.add(btn_lam_moi_ky);
        pnl_noi_dung.add(pnl_ky);

        JPanel pnl_tt = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pnl_tt.setOpaque(false);
        lbl_trang_thai_dk.setFont(ChuDeGiaoDien.FONT_DAM);
        lbl_trang_thai_dk.setForeground(ChuDeGiaoDien.MAU_CHU_DAO);
        pnl_tt.add(lbl_trang_thai_dk);
        pnl_noi_dung.add(pnl_tt);

        JPanel pnl_nhap_id = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        pnl_nhap_id.setOpaque(false);
        pnl_nhap_id.add(lbl_loai_id);
        pnl_nhap_id.add(txt_id_cu_tri);
        pnl_noi_dung.add(pnl_nhap_id);

        JPanel pnl_nut_xt = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        pnl_nut_xt.setOpaque(false);
        btn_xac_thuc_id.addActionListener(e -> thucHienXacThucId());
        pnl_nut_xt.add(btn_xac_thuc_id);
        pnl_noi_dung.add(pnl_nut_xt);

        pnl_noi_dung.add(Box.createVerticalStrut(10));

        JPanel pnl_token = new JPanel(new BorderLayout(6, 6));
        pnl_token.setBackground(new Color(248, 250, 252));
        pnl_token.setBorder(ChuDeGiaoDien.vienThe(10));
        pnl_token.add(ChuDeGiaoDien.taoNhanDam("Token ẩn danh nhận được (lưu giữ để bỏ phiếu):"), BorderLayout.NORTH);
        txt_token_an_danh.setFont(ChuDeGiaoDien.FONT_MA);
        pnl_token.add(txt_token_an_danh, BorderLayout.CENTER);
        JLabel lbl_goi_y = new JLabel("Mẹo: Sau khi xác thực thành công, token tự điền vào ô này. Bạn cũng có thể tự dán token hợp lệ của kỳ.");
        lbl_goi_y.setFont(ChuDeGiaoDien.FONT_NHO);
        lbl_goi_y.setForeground(ChuDeGiaoDien.MAU_CHU_PHU);
        pnl_token.add(lbl_goi_y, BorderLayout.SOUTH);

        pnl_noi_dung.add(pnl_token);
        pnl_the.add(pnl_noi_dung, BorderLayout.CENTER);
        return pnl_the;
    }

    private JPanel taoTheBoPhieuVaBienNhan() {
        JPanel pnl_the = ChuDeGiaoDien.taoThe("Bước 2: Bỏ phiếu ẩn danh & Kiểm chứng biên nhận (UC4B - UC4C)");
        JPanel pnl_noi_dung = new JPanel(new BorderLayout(8, 10));
        pnl_noi_dung.setOpaque(false);

        pnl_danh_sach_ucv.setLayout(new BoxLayout(pnl_danh_sach_ucv, BoxLayout.Y_AXIS));
        pnl_danh_sach_ucv.setBackground(Color.WHITE);
        JScrollPane cuon_ucv = new JScrollPane(pnl_danh_sach_ucv);
        cuon_ucv.setBorder(BorderFactory.createTitledBorder("Chọn 01 Ứng cử viên"));
        cuon_ucv.setPreferredSize(new java.awt.Dimension(400, 175));
        pnl_noi_dung.add(cuon_ucv, BorderLayout.NORTH);

        JPanel pnl_giua = new JPanel(new BorderLayout(6, 8));
        pnl_giua.setOpaque(false);
        btn_nop_phieu.addActionListener(e -> thucHienNopPhieu());
        pnl_giua.add(btn_nop_phieu, BorderLayout.NORTH);

        txt_bien_nhan.setEditable(false);
        txt_bien_nhan.setLineWrap(true);
        txt_bien_nhan.setWrapStyleWord(true);
        txt_bien_nhan.setFont(ChuDeGiaoDien.FONT_MA);
        txt_bien_nhan.setBackground(new Color(248, 250, 252));
        txt_bien_nhan.setBorder(BorderFactory.createTitledBorder("Biên nhận xác minh lá phiếu (hash_bien_nhan)"));
        pnl_giua.add(new JScrollPane(txt_bien_nhan), BorderLayout.CENTER);
        pnl_noi_dung.add(pnl_giua, BorderLayout.CENTER);

        JPanel pnl_tra_cuu = new JPanel(new BorderLayout(6, 6));
        pnl_tra_cuu.setBackground(new Color(248, 250, 252));
        pnl_tra_cuu.setBorder(ChuDeGiaoDien.vienThe(8));
        JPanel pnl_hang = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pnl_hang.setOpaque(false);
        pnl_hang.add(txt_tra_cuu_bien_nhan);
        btn_tra_cuu_bien_nhan.addActionListener(e -> thucHienTraCuuBienNhan());
        pnl_hang.add(btn_tra_cuu_bien_nhan);
        pnl_tra_cuu.add(ChuDeGiaoDien.taoNhanDam("Kiểm chứng biên nhận trong hòm phiếu công khai:"), BorderLayout.NORTH);
        pnl_tra_cuu.add(pnl_hang, BorderLayout.CENTER);
        lbl_kq_tra_cuu.setFont(ChuDeGiaoDien.FONT_NHO);
        pnl_tra_cuu.add(lbl_kq_tra_cuu, BorderLayout.SOUTH);

        pnl_noi_dung.add(pnl_tra_cuu, BorderLayout.SOUTH);
        pnl_the.add(pnl_noi_dung, BorderLayout.CENTER);
        return pnl_the;
    }

    public void taiDuLieu(ThongTinTaiKhoan tai_khoan_dn) {
        this.tai_khoan = tai_khoan_dn;
        cbo_ky_bau_cu.removeAllItems();
        List<ThongTinBauCu> ds_mo = bo_dich_vu.dv_quan_ly_bau_cu.layDanhSachCuocBauCu("OPEN");
        for (ThongTinBauCu bc : ds_mo) {
            cbo_ky_bau_cu.addItem(new MucKyBauCu(bc));
        }
        capNhatThongTinKyDangChon();
    }

    public void datLaiKhiDangXuat() {
        this.tai_khoan = null;
        txt_id_cu_tri.setText("");
        txt_token_an_danh.setText("");
        txt_bien_nhan.setText("");
        txt_tra_cuu_bien_nhan.setText("");
        lbl_kq_tra_cuu.setText(" ");
    }

    private void capNhatThongTinKyDangChon() {
        MucKyBauCu muc = (MucKyBauCu) cbo_ky_bau_cu.getSelectedItem();
        pnl_danh_sach_ucv.removeAll();
        nhom_chon_ucv.clearSelection();
        ds_radio_ucv.clear();
        ds_ucv_hien_tai.clear();

        if (muc == null) {
            lbl_loai_id.setText("Mã định danh:");
            lbl_trang_thai_dk.setText("Không có cuộc bầu cử nào đang ở trạng thái OPEN.");
            btn_xac_thuc_id.setEnabled(false);
            btn_nop_phieu.setEnabled(false);
            pnl_danh_sach_ucv.revalidate();
            pnl_danh_sach_ucv.repaint();
            return;
        }

        ThongTinBauCu bc = muc.thong_tin();
        lbl_loai_id.setText("Mã định danh (" + bc.loai_id_yeu_cau() + "):");

        if (tai_khoan != null) {
            TrangThaiDangKyCuTri tt_dk = bo_dich_vu.dv_bo_phieu.layTrangThaiCuTriTrongKy(
                    tai_khoan.id_nguoi_dung(), bc.id_bau_cu()
            );
            lbl_trang_thai_dk.setText("Trạng thái đăng ký của bạn: " + tt_dk.tt_dang_ky());
            boolean da_bo_phieu = "BALLOT_CAST".equals(tt_dk.tt_dang_ky());
            boolean da_cap_token = "TOKEN_ISSUED".equals(tt_dk.tt_dang_ky());
            btn_xac_thuc_id.setEnabled(!da_cap_token && !da_bo_phieu);
            btn_nop_phieu.setEnabled(!da_bo_phieu);
        }

        List<ThongTinUngCuVien> ds_ucv = bo_dich_vu.dv_quan_ly_bau_cu.layDanhSachUngCuVien(bc.id_bau_cu());
        ds_ucv_hien_tai.addAll(ds_ucv);
        for (ThongTinUngCuVien ucv : ds_ucv) {
            String nhan = String.format("[%s] %s — %s (%s)",
                    ucv.ma_ung_cu_vien(), ucv.ten_ho_va_ten(),
                    ucv.nhom_chuc_vu() != null ? ucv.nhom_chuc_vu() : "Ứng cử viên",
                    ucv.mo_ta_chuong_trinh() != null ? ucv.mo_ta_chuong_trinh() : "");
            JRadioButton rdo = new JRadioButton("<html>" + nhan + "</html>");
            rdo.setBackground(Color.WHITE);
            rdo.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
            nhom_chon_ucv.add(rdo);
            ds_radio_ucv.add(rdo);
            pnl_danh_sach_ucv.add(rdo);
        }
        pnl_danh_sach_ucv.revalidate();
        pnl_danh_sach_ucv.repaint();
    }

    private void thucHienXacThucId() {
        MucKyBauCu muc = (MucKyBauCu) cbo_ky_bau_cu.getSelectedItem();
        if (muc == null || tai_khoan == null) {
            return;
        }
        String id_cu_tri = txt_id_cu_tri.getText();
        btn_xac_thuc_id.setEnabled(false);
        khung_chinh.hienThiDangXuLy("Đang băm HMAC định danh và đối chiếu danh sách cử tri hợp lệ...");

        new SwingWorker<PhanHoiBoPhieu<KetQuaCapTokenAnDanh>, Void>() {
            @Override
            protected PhanHoiBoPhieu<KetQuaCapTokenAnDanh> doInBackground() {
                return bo_dich_vu.dk_bo_phieu.xuLyXacThucId(
                        tai_khoan.id_nguoi_dung(), muc.thong_tin().id_bau_cu(), id_cu_tri
                );
            }

            @Override
            protected void done() {
                try {
                    PhanHoiBoPhieu<KetQuaCapTokenAnDanh> ph = get();
                    if (ph.thanh_cong() && ph.du_lieu() != null) {
                        txt_token_an_danh.setText(ph.du_lieu().token_an_danh());
                        txt_id_cu_tri.setText("");
                        khung_chinh.hienThiThanhCong(ph.thong_bao());
                    } else {
                        btn_xac_thuc_id.setEnabled(true);
                        khung_chinh.hienThiLoi(ph.ma_trang_thai(), ph.thong_bao());
                    }
                    capNhatThongTinKyDangChon();
                } catch (Exception ex) {
                    btn_xac_thuc_id.setEnabled(true);
                    khung_chinh.hienThiLoi(500, ex.getMessage());
                }
            }
        }.execute();
    }

    private void thucHienNopPhieu() {
        MucKyBauCu muc = (MucKyBauCu) cbo_ky_bau_cu.getSelectedItem();
        if (muc == null || tai_khoan == null) {
            return;
        }
        long id_ucv_chon = -1;
        for (int i = 0; i < ds_radio_ucv.size(); i++) {
            if (ds_radio_ucv.get(i).isSelected()) {
                id_ucv_chon = ds_ucv_hien_tai.get(i).id_ung_cu_vien();
                break;
            }
        }
        if (id_ucv_chon <= 0) {
            khung_chinh.hienThiLoi(400, "Vui lòng chọn 01 ứng cử viên trước khi nộp phiếu.");
            return;
        }

        final long id_ucv_final = id_ucv_chon;
        final String token_an_danh = txt_token_an_danh.getText();
        btn_nop_phieu.setEnabled(false);
        khung_chinh.hienThiDangXuLy("Đang mã hóa lá phiếu AES-256-GCM và ghi nhận vào hòm phiếu ẩn danh...");

        new SwingWorker<PhanHoiBoPhieu<KetQuaNopPhieu>, Void>() {
            @Override
            protected PhanHoiBoPhieu<KetQuaNopPhieu> doInBackground() {
                return bo_dich_vu.dk_bo_phieu.xuLyMaHoaVaNopPhieu(
                        tai_khoan.id_nguoi_dung(),
                        muc.thong_tin().id_bau_cu(),
                        token_an_danh,
                        id_ucv_final
                );
            }

            @Override
            protected void done() {
                try {
                    PhanHoiBoPhieu<KetQuaNopPhieu> ph = get();
                    if (ph.thanh_cong() && ph.du_lieu() != null) {
                        KetQuaNopPhieu kq = ph.du_lieu();
                        txt_bien_nhan.setText(
                                "Mã biên nhận: " + kq.hash_bien_nhan() + "\n"
                                        + "Kỳ bầu cử #" + kq.id_bau_cu()
                                        + " | Khung trộn 15 phút: " + kq.t_khoi_tron()
                        );
                        txt_tra_cuu_bien_nhan.setText(kq.hash_bien_nhan());
                        khung_chinh.hienThiThanhCong("Bỏ phiếu ẩn danh thành công! Hãy lưu lại mã biên nhận của bạn.");
                    } else {
                        btn_nop_phieu.setEnabled(true);
                        khung_chinh.hienThiLoi(ph.ma_trang_thai(), ph.thong_bao());
                    }
                    capNhatThongTinKyDangChon();
                } catch (Exception ex) {
                    btn_nop_phieu.setEnabled(true);
                    khung_chinh.hienThiLoi(500, ex.getMessage());
                }
            }
        }.execute();
    }

    private void thucHienTraCuuBienNhan() {
        String hash_bn = txt_tra_cuu_bien_nhan.getText();
        khung_chinh.hienThiDangXuLy("Đang kiểm chứng biên nhận trong hòm phiếu...");
        new SwingWorker<PhanHoiBoPhieu<KetQuaTraCuuBienNhan>, Void>() {
            @Override
            protected PhanHoiBoPhieu<KetQuaTraCuuBienNhan> doInBackground() {
                return bo_dich_vu.dk_bo_phieu.xuLyTraCuuBienNhan(hash_bn);
            }

            @Override
            protected void done() {
                try {
                    PhanHoiBoPhieu<KetQuaTraCuuBienNhan> ph = get();
                    if (ph.thanh_cong() && ph.du_lieu() != null) {
                        lbl_kq_tra_cuu.setForeground(ChuDeGiaoDien.MAU_THANH_CONG);
                        lbl_kq_tra_cuu.setText("HỢP LỆ: Kỳ #" + ph.du_lieu().id_bau_cu() + " | Khối " + ph.du_lieu().t_khoi_tron());
                        khung_chinh.hienThiThanhCong(ph.thong_bao());
                    } else {
                        lbl_kq_tra_cuu.setForeground(ChuDeGiaoDien.MAU_LOI);
                        lbl_kq_tra_cuu.setText(ph.thong_bao());
                        khung_chinh.hienThiLoi(ph.ma_trang_thai(), ph.thong_bao());
                    }
                } catch (Exception ex) {
                    khung_chinh.hienThiLoi(500, ex.getMessage());
                }
            }
        }.execute();
    }
}
