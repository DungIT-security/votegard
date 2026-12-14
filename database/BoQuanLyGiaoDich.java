package database;

/**
 * <<config>> Điều phối giao dịch nguyên tử (ACID Transaction) cho các tầng nghiệp vụ.
 */
public interface BoQuanLyGiaoDich {

    @FunctionalInterface
    interface TacVuGiaoDich<T> {
        T thucHien(PhienGiaoDich phien_gd) throws Exception;
    }

    <T> T thucThiTrongGiaoDich(TacVuGiaoDich<T> tac_vu);

    <T> T thucThiChiDoc(TacVuGiaoDich<T> tac_vu);
}
