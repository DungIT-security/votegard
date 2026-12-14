package database.entity;

import java.time.Instant;

/**
 * <<entity>> Kết quả kiểm phiếu chi tiết ghép thông tin ứng cử viên từ tầng dữ liệu.
 */
public record DongKetQua(
        long id_ket_qua,
        long id_bau_cu,
        long id_ung_cu_vien,
        String ma_ung_cu_vien,
        String ten_ho_va_ten,
        long sl_phieu_bau,
        Instant t_kiem_phieu
) {}
