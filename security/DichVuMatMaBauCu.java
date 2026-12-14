package security;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;

/**
 * <<security>> Dịch vụ mật mã trung tâm của VoteGuard:
 * - Sinh khóa bí mật riêng cho từng kỳ bầu cử (key_bau_cu)
 * - Dẫn xuất khóa con (HMAC-SHA256) tách biệt mục đích sử dụng
 * - Băm/HMAC định danh cử tri (CCCD/MSSV...) theo từng kỳ
 * - Phát hành & xác thực token ẩn danh không gắn danh tính
 * - Mã hóa & giải mã lá phiếu bằng AES-256-GCM
 * - Băm mật khẩu PBKDF2WithHmacSHA256, băm SHA-256, tính biên nhận và làm tròn khung 15 phút
 */
public class DichVuMatMaBauCu {

    private static final int SO_VONG_LAP_PBKDF2 = 120_000;
    private static final int DO_DAI_KHOA_BIT = 256;
    private static final int DO_DAI_SALT_BYTE = 16;
    private static final int DO_DAI_GCM_IV_BYTE = 12;
    private static final int DO_DAI_GCM_TAG_BIT = 128;
    private static final long KHOANG_TRON_GIAY = 900L; // 15 phút

    private final SecureRandom bo_ngau_nhien;

    public DichVuMatMaBauCu() {
        this.bo_ngau_nhien = new SecureRandom();
    }

    public String sinhKhoaBauCuBase64() {
        byte[] mang_key = new byte[32];
        bo_ngau_nhien.nextBytes(mang_key);
        try {
            return Base64.getEncoder().encodeToString(mang_key);
        } finally {
            Arrays.fill(mang_key, (byte) 0);
        }
    }

    public String taoKhoaCongKhaiMau(String loai_khoa) {
        byte[] mang_ngau_nhien = new byte[32];
        bo_ngau_nhien.nextBytes(mang_ngau_nhien);
        return loai_khoa + "_" + Base64.getUrlEncoder().withoutPadding().encodeToString(mang_ngau_nhien);
    }

    /**
     * Dẫn xuất khóa con theo từng mục đích nghiệp vụ từ khóa gốc `key_bau_cu`.
     */
    public byte[] danXuatKhoaCon(String key_bau_cu, String nhan_muc_dich, long id_bau_cu) {
        byte[] key_goc = giaiMaKeyBauCu(key_bau_cu);
        try {
            return tinhHmacSha256(key_goc, nhan_muc_dich + "|" + id_bau_cu);
        } finally {
            Arrays.fill(key_goc, (byte) 0);
        }
    }

    /**
     * Băm định danh cử tri (CCCD/MSSV...) bằng HMAC-SHA256 theo `key_bau_cu` riêng của kỳ.
     */
    public String bamDanhTinhTheoKy(String key_bau_cu, String id_cu_tri) {
        if (key_bau_cu == null || key_bau_cu.isBlank()) {
            throw new IllegalArgumentException("key_bau_cu không được để trống");
        }
        if (id_cu_tri == null || id_cu_tri.isBlank()) {
            throw new IllegalArgumentException("Mã định danh cử tri không được để trống");
        }
        String id_sach = id_cu_tri.trim().replaceAll("\\s+", "").toUpperCase();
        byte[] key_bytes = giaiMaKeyBauCu(key_bau_cu);
        try {
            byte[] mac_bytes = tinhHmacSha256(key_bytes, "ID:" + id_sach);
            return sangHex(mac_bytes);
        } finally {
            Arrays.fill(key_bytes, (byte) 0);
        }
    }

    /**
     * Phát hành token ẩn danh chỉ gắn với id_bau_cu + nonce ngẫu nhiên,
     * tuyệt đối không chứa id_nguoi_dung hoặc hash_danh_tinh.
     */
    public String phatHanhTokenAnDanh(long id_bau_cu, String key_bau_cu) {
        byte[] mang_nonce = new byte[24];
        bo_ngau_nhien.nextBytes(mang_nonce);
        String nonce_b64 = Base64.getUrlEncoder().withoutPadding().encodeToString(mang_nonce);
        byte[] key_bytes = giaiMaKeyBauCu(key_bau_cu);
        try {
            byte[] mac_bytes = tinhHmacSha256(key_bytes, "TOKEN|" + id_bau_cu + "|" + nonce_b64);
            String chu_ky_b64 = Base64.getUrlEncoder().withoutPadding().encodeToString(mac_bytes);
            return "VG1." + id_bau_cu + "." + nonce_b64 + "." + chu_ky_b64;
        } finally {
            Arrays.fill(key_bytes, (byte) 0);
        }
    }

    /**
     * Xác thực chữ ký của token ẩn danh theo kỳ bầu cử (so sánh constant-time).
     */
    public boolean xacThucTokenAnDanh(long id_bau_cu, String key_bau_cu, String token_an_danh) {
        if (token_an_danh == null || token_an_danh.isBlank()) {
            return false;
        }
        String[] ds_phan = token_an_danh.trim().split("\\.");
        if (ds_phan.length != 4 || !"VG1".equals(ds_phan[0])) {
            return false;
        }
        long id_trong_token;
        try {
            id_trong_token = Long.parseLong(ds_phan[1]);
        } catch (NumberFormatException ex) {
            return false;
        }
        if (id_trong_token != id_bau_cu) {
            return false;
        }
        byte[] key_bytes = giaiMaKeyBauCu(key_bau_cu);
        try {
            byte[] chu_ky_ky_vong = tinhHmacSha256(key_bytes, "TOKEN|" + id_bau_cu + "|" + ds_phan[2]);
            byte[] chu_ky_thuc_te = Base64.getUrlDecoder().decode(ds_phan[3]);
            return MessageDigest.isEqual(chu_ky_ky_vong, chu_ky_thuc_te);
        } catch (Exception ex) {
            return false;
        } finally {
            Arrays.fill(key_bytes, (byte) 0);
        }
    }

    /**
     * Mã hóa lá phiếu bằng AES-256-GCM với khóa dẫn xuất riêng cho kỳ bầu cử.
     */
    public String maHoaPhieuBau(long id_bau_cu, String key_bau_cu, long id_ung_cu_vien) {
        byte[] iv_bytes = new byte[DO_DAI_GCM_IV_BYTE];
        bo_ngau_nhien.nextBytes(iv_bytes);
        byte[] key_phieu = danXuatKhoaCon(key_bau_cu, "BALLOT_AES_KEY", id_bau_cu);
        try {
            Cipher bo_ma = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec spec_gcm = new GCMParameterSpec(DO_DAI_GCM_TAG_BIT, iv_bytes);
            bo_ma.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key_phieu, "AES"), spec_gcm);
            bo_ma.updateAAD(("VG_BALLOT:" + id_bau_cu).getBytes(StandardCharsets.UTF_8));
            String noi_dung_ro = "UCV=" + id_ung_cu_vien + "|NONCE=" + Long.toHexString(bo_ngau_nhien.nextLong());
            byte[] ban_ma = bo_ma.doFinal(noi_dung_ro.getBytes(StandardCharsets.UTF_8));
            return "VG_AES256:"
                    + Base64.getEncoder().encodeToString(iv_bytes) + ":"
                    + Base64.getEncoder().encodeToString(ban_ma);
        } catch (Exception ex) {
            throw new IllegalStateException("Lỗi khi mã hóa lá phiếu bằng AES-256-GCM", ex);
        } finally {
            Arrays.fill(key_phieu, (byte) 0);
        }
    }

    /**
     * Giải mã lá phiếu AES-256-GCM và trích xuất id_ung_cu_vien.
     */
    public long giaiMaPhieuBau(long id_bau_cu, String key_bau_cu, String nd_phieu_ma_hoa) {
        if (nd_phieu_ma_hoa == null || nd_phieu_ma_hoa.isBlank()) {
            throw new IllegalArgumentException("Nội dung phiếu mã hóa không được để trống");
        }
        String[] ds_phan = nd_phieu_ma_hoa.trim().split(":");
        if (ds_phan.length != 3 || !"VG_AES256".equals(ds_phan[0])) {
            throw new IllegalArgumentException("Định dạng lá phiếu mã hóa không hợp lệ");
        }
        byte[] key_phieu = danXuatKhoaCon(key_bau_cu, "BALLOT_AES_KEY", id_bau_cu);
        try {
            byte[] iv_bytes = Base64.getDecoder().decode(ds_phan[1]);
            byte[] ban_ma = Base64.getDecoder().decode(ds_phan[2]);
            Cipher bo_giai = Cipher.getInstance("AES/GCM/NoPadding");
            bo_giai.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key_phieu, "AES"), new GCMParameterSpec(DO_DAI_GCM_TAG_BIT, iv_bytes));
            bo_giai.updateAAD(("VG_BALLOT:" + id_bau_cu).getBytes(StandardCharsets.UTF_8));
            String noi_dung_ro = new String(bo_giai.doFinal(ban_ma), StandardCharsets.UTF_8);

            for (String cap_gia_tri : noi_dung_ro.split("\\|")) {
                if (cap_gia_tri.startsWith("UCV=")) {
                    return Long.parseLong(cap_gia_tri.substring(4));
                }
            }
            throw new IllegalArgumentException("Không tìm thấy mã ứng cử viên trong lá phiếu đã giải mã");
        } catch (IllegalArgumentException ex_dl) {
            throw ex_dl;
        } catch (Exception ex) {
            throw new IllegalStateException("Không thể giải mã lá phiếu (sai khóa hoặc dữ liệu bị can thiệp)", ex);
        } finally {
            Arrays.fill(key_phieu, (byte) 0);
        }
    }

    public String bamMatKhau(char[] mang_mk) {
        byte[] mang_salt = new byte[DO_DAI_SALT_BYTE];
        bo_ngau_nhien.nextBytes(mang_salt);
        try {
            byte[] mang_hash = tinhPbkdf2(mang_mk, mang_salt, SO_VONG_LAP_PBKDF2, DO_DAI_KHOA_BIT);
            try {
                return "pbkdf2$"
                        + SO_VONG_LAP_PBKDF2 + "$"
                        + Base64.getEncoder().encodeToString(mang_salt) + "$"
                        + Base64.getEncoder().encodeToString(mang_hash);
            } finally {
                Arrays.fill(mang_hash, (byte) 0);
            }
        } finally {
            Arrays.fill(mang_salt, (byte) 0);
        }
    }

    public boolean xacThucMatKhau(char[] mang_mk, String chuoi_hash_luu) {
        try {
            String[] ds_phan = chuoi_hash_luu.split("\\$");
            if (ds_phan.length != 4 || !"pbkdf2".equals(ds_phan[0])) {
                return false;
            }
            int so_vong_lap = Integer.parseInt(ds_phan[1]);
            byte[] mang_salt = Base64.getDecoder().decode(ds_phan[2]);
            byte[] mang_hash_ky_vong = Base64.getDecoder().decode(ds_phan[3]);
            byte[] mang_hash_thuc_te = tinhPbkdf2(mang_mk, mang_salt, so_vong_lap, mang_hash_ky_vong.length * 8);
            try {
                return MessageDigest.isEqual(mang_hash_ky_vong, mang_hash_thuc_te);
            } finally {
                Arrays.fill(mang_salt, (byte) 0);
                Arrays.fill(mang_hash_ky_vong, (byte) 0);
                Arrays.fill(mang_hash_thuc_te, (byte) 0);
            }
        } catch (Exception ex) {
            return false;
        }
    }

    public String tinhHashBienNhan(long id_bau_cu, String hash_token, String nd_phieu_ma_hoa, Instant t_khoi_tron) {
        return sha256Hex(id_bau_cu + "|" + hash_token + "|" + nd_phieu_ma_hoa + "|" + t_khoi_tron);
    }

    public Instant lamTronKhung15Phut(Instant thoi_diem) {
        long giay_epoch = thoi_diem.getEpochSecond();
        long giay_lam_tron = (giay_epoch / KHOANG_TRON_GIAY) * KHOANG_TRON_GIAY;
        return Instant.ofEpochSecond(giay_lam_tron);
    }

    public String sha256Hex(String du_lieu) {
        try {
            MessageDigest bo_bam = MessageDigest.getInstance("SHA-256");
            return sangHex(bo_bam.digest(du_lieu.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Không thể tính SHA-256", ex);
        }
    }

    private byte[] giaiMaKeyBauCu(String key_bau_cu) {
        try {
            return Base64.getDecoder().decode(key_bau_cu.trim());
        } catch (IllegalArgumentException ex) {
            return key_bau_cu.getBytes(StandardCharsets.UTF_8);
        }
    }

    private byte[] tinhHmacSha256(byte[] key_bytes, String thong_diep) {
        try {
            Mac bo_mac = Mac.getInstance("HmacSHA256");
            bo_mac.init(new SecretKeySpec(key_bytes, "HmacSHA256"));
            return bo_mac.doFinal(thong_diep.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ex) {
            throw new IllegalStateException("Không thể tính HMAC-SHA256", ex);
        }
    }

    private byte[] tinhPbkdf2(char[] mang_mk, byte[] mang_salt, int so_vong_lap, int do_dai_bit) {
        try {
            PBEKeySpec thong_so_key = new PBEKeySpec(mang_mk, mang_salt, so_vong_lap, do_dai_bit);
            SecretKeyFactory skf_key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return skf_key.generateSecret(thong_so_key).getEncoded();
        } catch (Exception ex) {
            throw new IllegalStateException("Lỗi khi băm mật khẩu bằng PBKDF2WithHmacSHA256", ex);
        }
    }

    private String sangHex(byte[] mang_byte) {
        char[] mang_hex = new char[mang_byte.length * 2];
        final char[] bang_ky_tu = "0123456789abcdef".toCharArray();
        for (int i = 0; i < mang_byte.length; i++) {
            int gia_tri = mang_byte[i] & 0xFF;
            mang_hex[i * 2] = bang_ky_tu[gia_tri >>> 4];
            mang_hex[i * 2 + 1] = bang_ky_tu[gia_tri & 0x0F];
        }
        return new String(mang_hex);
    }
}
