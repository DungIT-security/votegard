package UI;

import javax.swing.SwingUtilities;

/**
 * <<UI>> Điểm khởi chạy ứng dụng Java Swing VoteGuard.
 */
public final class UngDungVoteGuard {

    private UngDungVoteGuard() {}

    public static void main(String[] ds_tham_so) {
        ChuDeGiaoDien.caiDatGiaoDienHeThong();
        BoDichVuHeThong bo_dich_vu = BoDichVuHeThong.khoiTaoTuDong();
        SwingUtilities.invokeLater(() -> {
            KhungChinhVoteGuard khung = new KhungChinhVoteGuard(bo_dich_vu);
            khung.setVisible(true);
        });
    }
}
