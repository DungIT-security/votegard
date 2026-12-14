package account;

/**
 * <<account>> Danh sách toàn bộ quyền hạn chi tiết trong hệ thống VoteGuard.
 */
public enum QuyenHeThong {
    // Quản trị tài khoản (UC2)
    XEM_DANH_SACH_NGUOI_DUNG,
    CAP_NHAT_VAI_TRO,
    CAP_NHAT_TRANG_THAI_HOAT_DONG,

    // Quản lý kỳ bầu cử & danh sách cử tri hợp lệ (UC3A & UC3B)
    TAO_CUOC_BAU_CU,
    MO_DONG_CUOC_BAU_CU,
    NHAP_DS_CU_TRI_HOP_LE,

    // Cử tri (UC4A, UC4B, UC4C)
    XAC_THUC_ID_BAU_CU,
    BO_PHIEU_AN_DANH,
    TRA_CUU_BIEN_NHAN,

    // Kiểm phiếu & kiểm toán (UC5A & UC5B)
    THAM_GIA_KIEM_PHIEU,
    XEM_KET_QUA_BAU_CU,
    XEM_NHAT_KY_KIEM_TOAN,
    KIEM_CHUNG_NHAT_KY
}
