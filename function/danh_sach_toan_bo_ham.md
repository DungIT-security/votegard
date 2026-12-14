# Danh sách Toàn bộ Hàm / Phương thức — Dự án VoteGuard

Tài liệu này liệt kê **toàn bộ các lớp, giao diện, record, enum và mọi phương thức (public/package/private)** đã được kiểm tra trực tiếp trên mã nguồn biên dịch bằng JDK 21, phân nhóm theo 5 thư mục mã nguồn (`\database`, `\security`, `\account`, `\baucu`, `\UI`).

---

## 1. Thư mục `\database` (`package database`, `database.entity`, `database.repo`, `database.jdbc`, `database.bonho`)

### 1.1. Tầng Cấu hình & Quản lý Giao dịch (`package database`)

#### `record CauHinhCSDL`
- `CauHinhCSDL(String url_jdbc, String ten_nguoi_dung, String mat_khau, String ten_driver)`: Compact constructor kiểm tra `Objects.requireNonNull` cho URL/user/pass và gán driver mặc định `com.mysql.cj.jdbc.Driver`. Ném `NullPointerException` nếu thiếu tham số bắt buộc.
- `static CauHinhCSDL macDinh()`: Đọc cấu hình từ biến môi trường (`VOTEGUARD_DB_URL`, `VOTEGUARD_DB_USER`, `VOTEGUARD_DB_PASS`), rơi về giá trị mặc định local nếu trống.

#### `class NguonDuLieuJdbc implements DataSource`
- `NguonDuLieuJdbc(CauHinhCSDL cau_hinh)`: Khởi tạo nguồn dữ liệu JDBC theo `CauHinhCSDL`.
- `static boolean kiemTraSanSangDriverMySQL()`: Kiểm tra lớp `com.mysql.cj.jdbc.Driver` có mặt trên classpath lúc chạy hay không (`true`/`false`).
- `Connection getConnection()` / `Connection getConnection(String ten_nguoi_dung, String mat_khau)`: Nạp động JDBC driver, đặt `DriverManager.setLoginTimeout`, mở `Connection` tới MySQL 8.0. Ném `SQLException` nếu thiếu driver hoặc lỗi kết nối.
- `PrintWriter getLogWriter()`, `void setLogWriter(PrintWriter out)`, `void setLoginTimeout(int giay)`, `int getLoginTimeout()`, `Logger getParentLogger()`, `<T> T unwrap(Class<T> iface)`, `boolean isWrapperFor(Class<?> iface)`: Các phương thức chuẩn của giao diện `javax.sql.DataSource`.

#### `interface PhienGiaoDich` & `interface BoQuanLyGiaoDich`
- `Connection PhienGiaoDich.layKetNoiJdbc()`: Trả về `Connection` khi chạy MySQL JDBC hoặc `null` khi chạy Demo bộ nhớ.
- `T BoQuanLyGiaoDich.TacVuGiaoDich.thucHien(PhienGiaoDich phien_gd)`: Callback thực thi nghiệp vụ bên trong ranh giới giao dịch.
- `<T> T BoQuanLyGiaoDich.thucThiTrongGiaoDich(TacVuGiaoDich<T> tac_vu)`: Mở giao dịch ghi ACID (`commit`/`rollback`).
- `<T> T BoQuanLyGiaoDich.thucThiChiDoc(TacVuGiaoDich<T> tac_vu)`: Mở phiên truy vấn chỉ đọc.

#### `class BoQuanLyGiaoDichJdbc implements BoQuanLyGiaoDich`
- `BoQuanLyGiaoDichJdbc(DataSource ds_ket_noi)`: Khởi tạo với `DataSource`.
- `static Calendar lichUtc()`: Trả về `Calendar` múi giờ `UTC` dùng cho đọc/ghi `DATETIME(6)` chính xác không lệch múi giờ.
- `<T> T thucThiTrongGiaoDich(TacVuGiaoDich<T> tac_vu)`: Lấy `Connection`, đặt `setAutoCommit(false)`, thực thi `tac_vu`, `commit()` nếu thành công, gọi `rollbackAnToan` nếu có ngoại lệ, khôi phục `autoCommit` trong `finally`. Ném `RuntimeException` nghiệp vụ hoặc `IllegalStateException` khi lỗi SQL.
- `<T> T thucThiChiDoc(TacVuGiaoDich<T> tac_vu)`: Đặt `setReadOnly(true)` trong khối `try/finally`, thực thi truy vấn chỉ đọc.
- `private void rollbackAnToan(Connection conn_db, Throwable ex_goc)`: Gọi `conn_db.rollback()`, nếu lỗi rollback sẽ đính kèm `addSuppressed` vào ngoại lệ gốc.

### 1.2. Tầng Thực thể (`package database.entity`)
Gồm 10 Java `record` ánh xạ 1:1 lược đồ MySQL 8.0 (chỉ cung cấp constructor toàn phần và getter chuẩn của `record`):
- `NguoiDung(id_nguoi_dung, ten_dang_nhap, email, hash_mk, ten_ho_va_ten, vai_tro, tt_hoat_dong, t_tao, t_cap_nhat)`
- `CuocBauCu(id_bau_cu, ten_tieu_de, mo_ta, loai_id_yeu_cau, key_bau_cu, key_cong_khai_ky_mu, key_cong_khai_phieu, sl_nguong_k, sl_manh_n, t_bat_dau, t_ket_thuc, tt_bau_cu, id_nguoi_tao, t_tao, t_cap_nhat)`
- `DangKyCuTri(id_dang_ky, id_bau_cu, id_nguoi_dung, hash_danh_tinh, tt_dang_ky, t_nhan_token, t_nop_phieu, t_tao, t_cap_nhat)`
- `CuTriHopLe(id_ds_hop_le, id_bau_cu, hash_danh_tinh, loai_nguon, ma_tham_chieu_nguon, id_nguoi_nhap, t_tao)`
- `UngCuVien(id_ung_cu_vien, id_bau_cu, ma_ung_cu_vien, ten_ho_va_ten, nhom_chuc_vu, mo_ta_chuong_trinh, sl_thu_tu, t_tao)`
- `PhieuBauMaHoa(id_phieu, id_bau_cu, token_an_danh, nd_phieu_ma_hoa, hash_bien_nhan, t_khoi_tron, t_tao)` *(Zero FK tới danh tính)*
- `TokenDaDung(hash_token, id_bau_cu, t_khoi_su_dung, t_tao)`
- `NhatKyKiemToan(id_nhat_ky, id_bau_cu, loai_su_kien, hash_du_lieu, hash_truoc, hash_hien_tai, t_tao)`
- `KetQuaKiemPhieu(id_ket_qua, id_bau_cu, id_ung_cu_vien, sl_phieu_bau, t_kiem_phieu)`
- `DongKetQua(id_ket_qua, id_bau_cu, id_ung_cu_vien, ma_ung_cu_vien, ten_ho_va_ten, sl_phieu_bau, t_kiem_phieu)`

### 1.3. Tầng Giao diện Repository (`package database.repo`) & Triển khai JDBC MySQL 8.0 (`package database.jdbc`)
Mọi phương thức JDBC đều dùng `PreparedStatement`, múi giờ `UTC`, và `FOR UPDATE` tại các điểm ghi cạnh tranh:

#### `TienIchJdbc`
- `static Connection layKetNoi(PhienGiaoDich phien_gd)`: Trích xuất `Connection`, ném `IllegalStateException` nếu null.
- `static Instant layInstant(ResultSet rs_kq, String ten_cot)`: Đọc `Timestamp` theo UTC và cắt về `ChronoUnit.MICROS`.
- `static void datInstant(PreparedStatement ps_lenh, int vi_tri, Instant thoi_diem)`: Ghi `Timestamp` UTC ở độ chính xác `MICROS` hoặc `SQL NULL`.
- `static Long layLongNullable(ResultSet rs_kq, String ten_cot)`: Đọc `BIGINT` có thể `NULL`.
- `static RuntimeException chuyenDoiLoiSql(String thong_bao, SQLException ex_sql)`: Chuẩn hóa lỗi trùng khóa (`SQLIntegrityConstraintViolationException` / SQLState `23000`) hoặc lỗi SQL thành `IllegalStateException`.

#### `NguoiDungRepo` / `NguoiDungJdbc` / `NguoiDungBoNho`
- `themMoi(phien_gd, ten_dang_nhap, email, hash_mk, ten_ho_va_ten, vai_tro, tt_hoat_dong)` → `NguoiDung`: Thêm bản ghi mới, trả khóa tự tăng; chặn trùng `email`/`ten_dang_nhap`.
- `timTheoEmail(phien_gd, email)` → `Optional<NguoiDung>`: Tra cứu tài khoản theo email.
- `timTheoId(phien_gd, id_nguoi_dung)` → `Optional<NguoiDung>`: Tra cứu tài khoản theo PK.
- `khoaVaTimTheoId(phien_gd, id_nguoi_dung)` → `Optional<NguoiDung>`: Truy vấn kèm `FOR UPDATE` khóa hàng trước khi đổi vai trò/trạng thái.
- `timDanhSach(phien_gd, loc_vai_tro, loc_tt_hoat_dong)` → `List<NguoiDung>`: Truy vấn động có điều kiện lọc an toàn qua `PreparedStatement`.
- `capNhatVaiTro(phien_gd, id_nguoi_dung, vai_tro_moi)`: Cập nhật cột `vai_tro`.
- `capNhatTrangThaiHoatDong(phien_gd, id_nguoi_dung, tt_hoat_dong_moi)`: Khóa/mở khóa tài khoản.
- `demAdminHoatDongKhacKhoaHang(phien_gd, id_admin_loai_tru)` → `long`: Đếm Admin còn hoạt động khác (`FOR UPDATE`) chống mất quyền quản trị toàn hệ thống.
- Private (`NguoiDungJdbc`): `truyVanMotBanGhi(...)`, `anhXa(ResultSet)`.

#### `CuocBauCuRepo` / `CuocBauCuJdbc` / `CuocBauCuBoNho`
- `themMoi(...)` → `CuocBauCu`: Tạo kỳ bầu cử mới trạng thái `CREATED`.
- `timTheoId(phien_gd, id_bau_cu)` → `Optional<CuocBauCu>`: Đọc thông tin kỳ bầu cử.
- `khoaVaTimTheoId(phien_gd, id_bau_cu)` → `Optional<CuocBauCu>`: Đọc kèm `FOR UPDATE` trước khi đổi trạng thái, thêm ứng cử viên, nhập whitelist, cấp token hoặc kiểm phiếu.
- `layTatCa(phien_gd, loc_tt_bau_cu)` → `List<CuocBauCu>`: Liệt kê các kỳ bầu cử (lọc theo `tt_bau_cu` nếu có).
- `capNhatTrangThai(phien_gd, id_bau_cu, tt_moi)`: Cập nhật `tt_bau_cu`.
- Private (`CuocBauCuJdbc`): `truyVanTheoId(...)`, `anhXa(ResultSet)`.

#### `UngCuVienRepo` / `UngCuVienJdbc` / `UngCuVienBoNho`
- `themMoi(phien_gd, id_bau_cu, ma_ung_cu_vien, ten_ho_va_ten, nhom_chuc_vu, mo_ta_chuong_trinh, sl_thu_tu)` → `UngCuVien`: Thêm ứng cử viên; chặn trùng `(id_bau_cu, ma_ung_cu_vien)`.
- `layTheoBauCu(phien_gd, id_bau_cu)` → `List<UngCuVien>`: Liệt kê ứng cử viên sắp xếp theo `sl_thu_tu`.
- `demTheoBauCu(phien_gd, id_bau_cu)` → `long`: Đếm số ứng cử viên trước khi mở kỳ (`>= 2`).

#### `DsCuTriHopLeRepo` / `DsCuTriHopLeJdbc` / `DsCuTriHopLeBoNho`
- `themHangLoatBoQuaTrung(phien_gd, id_bau_cu, ds_hash_danh_tinh, loai_nguon, ma_tham_chieu_nguon, id_nguoi_nhap)` → `int`: Chèn theo lô (`INSERT IGNORE` + `executeBatch()`), trả số bản ghi thêm mới thực tế.
- `tonTaiHashDanhTinh(phien_gd, id_bau_cu, hash_danh_tinh)` → `boolean`: Kiểm tra `hash_danh_tinh` có trong danh sách hợp lệ của kỳ.
- `demTheoBauCu(phien_gd, id_bau_cu)` → `long`: Đếm số cử tri hợp lệ trong kỳ.
- `layTheoBauCu(phien_gd, id_bau_cu)` → `List<CuTriHopLe>`: Đọc danh sách hash cử tri hợp lệ của kỳ.

#### `DangKyCuTriRepo` / `DangKyCuTriJdbc` / `DangKyCuTriBoNho`
- `khoaVaTimTheoBauCuVaNguoiDung(phien_gd, id_bau_cu, id_nguoi_dung)` → `Optional<DangKyCuTri>`: Khóa hàng (`FOR UPDATE`) kiểm tra cử tri đã nhận token/bỏ phiếu chưa.
- `khoaVaTimTheoBauCuVaHashDanhTinh(phien_gd, id_bau_cu, hash_danh_tinh)` → `Optional<DangKyCuTri>`: Khóa hàng (`FOR UPDATE`) chống 2 tài khoản dùng chung 1 CCCD/ID trong cùng kỳ.
- `timTheoBauCuVaNguoiDung(phien_gd, id_bau_cu, id_nguoi_dung)` → `Optional<DangKyCuTri>`: Đọc trạng thái đăng ký.
- `themMoi(...)` → `DangKyCuTri`: Tạo bản ghi đăng ký mới.
- `capNhatDaCapToken(phien_gd, id_dang_ky, hash_danh_tinh, t_nhan_token)`: Chuyển `UNCLAIMED` → `TOKEN_ISSUED`.
- `capNhatDaNopPhieu(phien_gd, id_dang_ky, t_nop_phieu)`: Chuyển sang `BALLOT_CAST` với mốc `t_khoi_tron`.
- `demTheoBauCu(phien_gd, id_bau_cu)` → `long`: Đếm số tài khoản đã đăng ký tham gia kỳ.
- Private (`DangKyCuTriJdbc`): `truyVanTheoHaiId(...)`, `anhXa(ResultSet)`.

#### `PhieuBauMaHoaRepo` / `PhieuBauMaHoaJdbc` / `PhieuBauMaHoaBoNho`
- `themMoi(phien_gd, id_bau_cu, token_an_danh, nd_phieu_ma_hoa, hash_bien_nhan, t_khoi_tron)` → `PhieuBauMaHoa`: Ghi lá phiếu ẩn danh vào hòm phiếu; chặn trùng `token_an_danh` hoặc `hash_bien_nhan`.
- `layTheoBauCu(phien_gd, id_bau_cu)` → `List<PhieuBauMaHoa>`: Lấy toàn bộ phiếu mã hóa phục vụ kiểm phiếu UC5A.
- `timTheoHashBienNhan(phien_gd, hash_bien_nhan)` → `Optional<PhieuBauMaHoa>`: Tra cứu biên nhận công khai UC4C.
- `demTheoBauCu(phien_gd, id_bau_cu)` → `long`: Đếm tổng số phiếu trong hòm.
- Private (`PhieuBauMaHoaJdbc`): `anhXa(ResultSet)`.

#### `TokenDaDungRepo` / `TokenDaDungJdbc` / `TokenDaDungBoNho`
- `luuTokenDaDung(phien_gd, hash_token, id_bau_cu, t_khoi_su_dung)`: Ghi `SHA-256(token_an_danh)` làm PK để ngăn phát lại (replay). Ném `IllegalStateException` nếu token đã tồn tại.
- `layTapHashTokenTheoBauCu(phien_gd, id_bau_cu)` → `Set<String>`: Tải tập `hash_token` hợp lệ của kỳ để đối chiếu khi kiểm phiếu.

#### `NhatKyKiemToanRepo` / `NhatKyKiemToanJdbc` / `NhatKyKiemToanBoNho`
- `khoaVaLayHashCuoiCung(phien_gd)` → `Optional<String>`: Khóa hàng bản ghi cuối (`ORDER BY id_nhat_ky DESC LIMIT 1 FOR UPDATE`) đảm bảo chuỗi băm không bị rẽ nhánh khi nhiều transaction chạy song song.
- `themMoi(phien_gd, id_bau_cu, loai_su_kien, hash_du_lieu, hash_truoc, hash_hien_tai, t_tao)` → `NhatKyKiemToan`: Chèn mắt xích kiểm toán mới.
- `layTatCaTheoThuTu(phien_gd)` → `List<NhatKyKiemToan>`: Lấy toàn bộ chuỗi theo thứ tự tăng dần `id_nhat_ky`.
- `layTheoBauCu(phien_gd, id_bau_cu)` → `List<NhatKyKiemToan>`: Lọc nhật ký theo kỳ bầu cử hoặc cấp hệ thống (`NULL`).
- Private (`NhatKyKiemToanJdbc`): `anhXa(ResultSet)`.

#### `KetQuaKiemPhieuRepo` / `KetQuaKiemPhieuJdbc` / `KetQuaKiemPhieuBoNho`
- `luuHoacCapNhat(phien_gd, id_bau_cu, id_ung_cu_vien, sl_phieu_bau, t_kiem_phieu)` → `KetQuaKiemPhieu`: Lưu tổng số phiếu theo từng ứng cử viên (`ON DUPLICATE KEY UPDATE`).
- `layKetQuaChiTietTheoBauCu(phien_gd, id_bau_cu)` → `List<DongKetQua>`: Join `ket_qua_kiem_phieu` và `ung_cu_vien`, sắp xếp giảm dần theo `sl_phieu_bau`.

#### `KhoDuLieuBoNho` (`database.bonho`)
- `thucThiTrongGiaoDich(tac_vu)` & `thucThiChiDoc(tac_vu)`: Khóa bằng `ReentrantLock` kèm sao lưu/khôi phục snapshot khi rollback.
- `giaMaoSuKienNhatKyDeKiemThu(long id_nhat_ky, String loai_su_kien_gia)`: Hàm phục vụ kiểm thử khả năng phát hiện giả mạo chuỗi băm.
- `private void khoiPhuc(...)`: Khôi phục 9 bảng về trạng thái trước giao dịch khi có ngoại lệ.

---

## 2. Thư mục `\security` (`package security`)

### `class DichVuMatMaBauCu`
- `DichVuMatMaBauCu()`: Khởi tạo `SecureRandom`.
- `String sinhKhoaBauCuBase64()`: Sinh ngẫu nhiên khóa bí mật 256-bit (32 byte) mã hóa Base64 cho mỗi kỳ bầu cử (`key_bau_cu`).
- `String taoKhoaCongKhaiMau(String loai_khoa)`: Sinh chuỗi metadata khóa công khai (ký mù / phiếu).
- `byte[] danXuatKhoaCon(String key_bau_cu, String nhan_muc_dich, long id_bau_cu)`: Dẫn xuất khóa con 256-bit bằng `HmacSHA256(key_bau_cu, nhan_muc_dich + "|" + id_bau_cu)` tách biệt miền khóa.
- `String bamDanhTinhTheoKy(String key_bau_cu, String id_cu_tri)`: Chuẩn hóa ID (xóa khoảng trắng, in hoa), tính `HmacSHA256(key_bau_cu, "ID:" + id_sach)` → hex 64 ký tự. Ngăn liên kết chéo cử tri giữa các kỳ. Ném `IllegalArgumentException` nếu thiếu khóa/ID.
- `String phatHanhTokenAnDanh(long id_bau_cu, String key_bau_cu)`: Sinh 24-byte `nonce` ngẫu nhiên, ký HMAC theo `"TOKEN|" + id_bau_cu + "|" + nonce`, trả token `VG1.<id_bau_cu>.<nonce>.<sig>` không chứa bất kỳ PII nào.
- `boolean xacThucTokenAnDanh(long id_bau_cu, String key_bau_cu, String token_an_danh)`: Kiểm tra cấu trúc `VG1`, khớp `id_bau_cu` và kiểm tra chữ ký HMAC bằng `MessageDigest.isEqual` (constant-time).
- `String maHoaPhieuBau(long id_bau_cu, String key_bau_cu, long id_ung_cu_vien)`: Dẫn xuất khóa `BALLOT_AES_KEY`, sinh IV 12 byte, mã hóa `AES/GCM/NoPadding` (tag 128-bit, AAD = `VG_BALLOT:<id_bau_cu>`) chuỗi `UCV=<id>|NONCE=<hex>`, trả `VG_AES256:<iv>:<ct>`.
- `long giaiMaPhieuBau(long id_bau_cu, String key_bau_cu, String nd_phieu_ma_hoa)`: Giải mã AES-256-GCM với AAD tương ứng và trích xuất `id_ung_cu_vien`. Ném `IllegalArgumentException` hoặc `IllegalStateException` nếu sai định dạng/khóa/bị can thiệp.
- `String bamMatKhau(char[] mang_mk)`: Sinh salt 16 byte, tính `PBKDF2WithHmacSHA256` (120.000 vòng, 256 bit), trả `pbkdf2$120000$<salt>$<hash>` và xóa sạch mảng byte nhạy cảm.
- `boolean xacThucMatKhau(char[] mang_mk, String chuoi_hash_luu)`: Phân tách salt/số vòng lặp, tính lại PBKDF2 và so khớp bằng `MessageDigest.isEqual`.
- `String tinhHashBienNhan(long id_bau_cu, String hash_token, String nd_phieu_ma_hoa, Instant t_khoi_tron)`: Tính `SHA-256` tạo mã biên nhận duy nhất.
- `Instant lamTronKhung15Phut(Instant thoi_diem)`: Làm tròn xuống bội số 900 giây (15 phút) nhằm phá vỡ tương quan thời gian giữa tài khoản và hòm phiếu.
- `String sha256Hex(String du_lieu)`: Tính `SHA-256` chuỗi UTF-8 sang hex 64 ký tự chữ thường.
- Private: `giaiMaKeyBauCu`, `tinhHmacSha256`, `tinhPbkdf2`, `sangHex`.

### `class BoGhiNhatKyKiemToan`
- `BoGhiNhatKyKiemToan(NhatKyKiemToanRepo repo_nhat_ky, DichVuMatMaBauCu dv_mat_ma)`: Khởi tạo thành phần ghi chuỗi kiểm toán.
- `NhatKyKiemToan ghiSuKien(PhienGiaoDich phien_gd, Long id_bau_cu, String loai_su_kien, String noi_dung_khong_pii)`: Khóa lấy `hash_hien_tai` cuối cùng (hoặc `HASH_GENESIS = 0...0`), lấy `Instant.now().truncatedTo(ChronoUnit.MICROS)`, tính `hash_du_lieu` và `hash_hien_tai`, rồi chèn vào `nhat_ky_kiem_toan`.
- `String tinhHashMatXich(String hash_truoc, String loai_su_kien, String hash_du_lieu, Instant t_tao)`: Tính `SHA-256(hash_truoc|loai_su_kien|hash_du_lieu|t_tao_micro)` phục vụ cả lúc ghi lẫn lúc kiểm chứng độc lập.

---

## 3. Thư mục `\account` (`package account`)

### `enum QuyenHeThong` & `class BoPhanQuyenVaiTro` & `class BoKiemTraQuyen`
- `QuyenHeThong`: Liệt kê 13 quyền chi tiết (`XEM_DANH_SACH_NGUOI_DUNG`, `CAP_NHAT_VAI_TRO`, `CAP_NHAT_TRANG_THAI_HOAT_DONG`, `TAO_CUOC_BAU_CU`, `MO_DONG_CUOC_BAU_CU`, `NHAP_DS_CU_TRI_HOP_LE`, `XAC_THUC_ID_BAU_CU`, `BO_PHIEU_AN_DANH`, `TRA_CUU_BIEN_NHAN`, `THAM_GIA_KIEM_PHIEU`, `XEM_KET_QUA_BAU_CU`, `XEM_NHAT_KY_KIEM_TOAN`, `KIEM_CHUNG_NHAT_KY`).
- `static Set<QuyenHeThong> BoPhanQuyenVaiTro.layTapQuyen(String vai_tro)`: Ánh xạ `VOTER` / `ADMIN` / `AUDITOR` sang tập quyền bất biến.
- `static boolean BoPhanQuyenVaiTro.coQuyen(String vai_tro, QuyenHeThong quyen_can_kiem_tra)`: Kiểm tra vai trò có quyền tương ứng hay không.
- `NguoiDung BoKiemTraQuyen.kiemTraQuyen(PhienGiaoDich phien_gd, long id_nguoi_dung, QuyenHeThong quyen_yeu_cau)`: Truy vấn tài khoản, ném `SecurityException` nếu tài khoản không tồn tại, bị khóa (`tt_hoat_dong = false`) hoặc thiếu quyền RBAC.

### `record ThongTinTaiKhoan`, `class DichVuXacThuc`, `class DieuKhienXacThuc` (UC1)
- `ThongTinTaiKhoan(id_nguoi_dung, ten_dang_nhap, email, ten_ho_va_ten, vai_tro, tt_hoat_dong)`: DTO trả ra giao diện (không chứa `hash_mk`).
- `ThongTinTaiKhoan DichVuXacThuc.dangKy(String email_dau_vao, char[] mang_mk_dau_vao, String ten_ho_ten_dau_vao)`: Chuẩn hóa email/họ tên, kiểm tra mật khẩu `>= 8` ký tự, băm PBKDF2, mở giao dịch kiểm tra trùng email, chèn tài khoản `VOTER`, ghi nhật ký `USER_REGISTERED`, xóa sạch mảng mật khẩu. Ném `IllegalArgumentException` (dữ liệu sai) hoặc `IllegalStateException` (email trùng).
- `ThongTinTaiKhoan DichVuXacThuc.dangNhap(String email_dau_vao, char[] mang_mk_dau_vao)`: Tìm theo email, kiểm tra `tt_hoat_dong` và khớp `PBKDF2`, xóa sạch mảng mật khẩu. Ném `SecurityException` nếu sai thông tin hoặc bị vô hiệu hóa.
- `ThongTinTaiKhoan DichVuXacThuc.layThongTinTheoId(long id_nguoi_dung)`: Tra cứu thông tin tài khoản theo ID.
- Private (`DichVuXacThuc`): `anhXaThongTin`, `chuanHoaEmail`, `chuanHoaHoTen`, `kiemTraMatKhauHopLe`.
- `PhanHoiXacThuc DieuKhienXacThuc.xuLyDangKy(String email_req, String mk_req, String ho_ten_req)`: Điều phối đăng ký, ánh xạ ngoại lệ thành mã 201 / 400 / 409 / 500.
- `PhanHoiXacThuc DieuKhienXacThuc.xuLyDangNhap(String email_req, String mk_req)`: Điều phối đăng nhập, ánh xạ ngoại lệ thành mã 200 / 400 / 401 / 500.

### `class DichVuQuanTriNguoiDung` & `class DieuKhienQuanTriNguoiDung` (UC2)
- `List<ThongTinQuyenNguoiDung> DichVuQuanTriNguoiDung.layDanhSachNguoiDung(long id_admin_thuc_hien, String loc_vai_tro, Boolean loc_tt_hoat_dong)`: Kiểm tra quyền `XEM_DANH_SACH_NGUOI_DUNG`, trả danh sách tài khoản kèm tập quyền hiệu lực.
- `ThongTinQuyenNguoiDung DichVuQuanTriNguoiDung.capNhatVaiTro(long id_admin_thuc_hien, long id_nguoi_dung_muc_tieu, String vai_tro_moi_raw)`: Mở giao dịch + khóa hàng `FOR UPDATE`; chặn tự hạ quyền chính mình và chặn hạ quyền `ADMIN` cuối cùng; cập nhật và ghi nhật ký `USER_ROLE_UPDATED`.
- `ThongTinQuyenNguoiDung DichVuQuanTriNguoiDung.capNhatTrangThaiHoatDong(long id_admin_thuc_hien, long id_nguoi_dung_muc_tieu, boolean tt_hoat_dong_moi)`: Mở giao dịch + khóa hàng `FOR UPDATE`; chặn tự khóa chính mình và chặn khóa `ADMIN` cuối cùng; cập nhật và ghi nhật ký `USER_STATUS_UPDATED`.
- `Set<QuyenHeThong> DichVuQuanTriNguoiDung.layQuyenHieuLucCuaNguoiDung(long id_nguoi_dung)`: Trả tập quyền hiện hành (rỗng nếu bị khóa).
- Private (`DichVuQuanTriNguoiDung`): `anhXaQuyen`, `chuanHoaVaiTro`.
- `PhanHoiQuanTri<...> DieuKhienQuanTriNguoiDung.xuLyLayDanhSach(...)`, `xuLyDoiVaiTro(...)`, `xuLyDoiTrangThaiHoatDong(...)`: Ánh xạ kết quả thành mã 200 / 400 / 403 / 409 / 500.

---

## 4. Thư mục `\baucu` (`package baucu`)

### 4.1. UC3A — Quản lý Cuộc bầu cử & Ứng cử viên (`DichVuQuanLyBauCu`, `DieuKhienQuanLyBauCu`, `DuLieuBauCu`)
- `ThongTinBauCu DichVuQuanLyBauCu.taoCuocBauCu(long id_admin_tao, YeuCauTaoBauCu yeu_cau)`: Kiểm tra tiêu đề, khóa công khai, ngưỡng Shamir (`2 <= k <= n <= 255`), thời gian (`t_ket_thuc > t_bat_dau`); sinh `key_bau_cu` riêng; kiểm tra quyền `TAO_CUOC_BAU_CU` trong giao dịch; lưu DB và ghi `ELECTION_CREATED`.
- `List<ThongTinUngCuVien> DichVuQuanLyBauCu.themDanhSachUngCuVien(long id_admin, long id_bau_cu, List<UngCuVienDauVao> ds_ucv_dau_vao)`: Khóa hàng cuộc bầu cử, kiểm tra trạng thái phải là `CREATED`, thêm từng ứng cử viên, ghi `CANDIDATES_ADDED`.
- `String DichVuQuanLyBauCu.capNhatTrangThaiBauCu(long id_admin, long id_bau_cu, String tt_moi_raw)`: Kiểm tra quyền `MO_DONG_CUOC_BAU_CU`, khóa hàng kỳ, chỉ cho phép chuyển `CREATED -> OPEN` (đòi hỏi `>= 2` ứng cử viên và `>= 1` cử tri hợp lệ) và `OPEN -> CLOSED`. Chặn chuyển thẳng sang `TALLIED` (buộc qua UC5A). Ghi `ELECTION_STATUS_CHANGED`.
- `List<ThongTinBauCu> DichVuQuanLyBauCu.layDanhSachCuocBauCu(String loc_tt_bau_cu)`: Liệt kê các kỳ bầu cử.
- `List<ThongTinUngCuVien> DichVuQuanLyBauCu.layDanhSachUngCuVien(long id_bau_cu)`: Lấy danh sách ứng cử viên của kỳ.
- `ThongKeBauCu DichVuQuanLyBauCu.layThongKeBauCu(long id_bau_cu)`: Tổng hợp số lượng UCV, whitelist, đăng ký, phiếu trong hòm.
- Private (`DichVuQuanLyBauCu`): `anhXaBauCu`, `anhXaUngCuVien`, `kiemTraDuLieuTaoBauCu`.
- `DieuKhienQuanLyBauCu`: `xuLyTaoBauCu(...)`, `xuLyThemUngCuVien(...)`, `xuLyChuyenTrangThai(...)`.

### 4.2. UC3B — Quản lý & Nhập Danh sách Cử tri Hợp lệ (`DichVuDanhSachHopLe`, `DieuKhienDanhSachHopLe`)
- `KetQuaNhapDanhSachHopLe DichVuDanhSachHopLe.nhapDanhSachCuTriHopLe(long id_admin, long id_bau_cu, String loai_nguon_raw, String ma_tham_chieu_nguon, List<String> ds_id_tho)`: Kiểm tra quyền `NHAP_DS_CU_TRI_HOP_LE`, khử trùng đầu vào, khóa hàng kỳ (chỉ nhận khi `CREATED` hoặc `OPEN`), băm từng ID bằng `bamDanhTinhTheoKy(key_bau_cu, id)`, chèn hàng loạt bỏ qua trùng vào `ds_cu_tri_hop_le`, ghi `WHITELIST_IMPORTED`.
- `List<String> DichVuDanhSachHopLe.tachDanhSachIdTuVanBan(String noi_dung_tho)`: Phân tách danh sách ID từ văn bản/CSV (loại dòng chú thích `#`, dòng trống).
- `long DichVuDanhSachHopLe.demSoCuTriHopLe(long id_bau_cu)`: Đếm số hash hợp lệ trong kỳ.
- `PhanHoiDanhSachHopLe DieuKhienDanhSachHopLe.xuLyNhapDanhSachHopLe(...)`: Chuẩn hóa phản hồi 200 / 400 / 403 / 409 / 500.

### 4.3. UC4 — Bỏ phiếu Ẩn danh & Biên nhận (`DichVuBoPhieuAnDanh`, `DieuKhienBoPhieuAnDanh`, `DuLieuBoPhieu`)
- `KetQuaCapTokenAnDanh DichVuBoPhieuAnDanh.xacThucVaCapTokenAnDanh(long id_nguoi_dung, long id_bau_cu, String id_cu_tri)`:
  1. Kiểm tra quyền `XAC_THUC_ID_BAU_CU` và trạng thái kỳ `OPEN` (chưa quá `t_ket_thuc`).
  2. Tính `hash_danh_tinh = bamDanhTinhTheoKy(key_bau_cu, id_cu_tri)` và kiểm tra trong `ds_cu_tri_hop_le`.
  3. Khóa hàng `dang_ky_cu_tri` kiểm tra cả `(id_bau_cu, hash_danh_tinh)` lẫn `(id_bau_cu, id_nguoi_dung)` chống 2 tài khoản dùng chung 1 CCCD hoặc nhận token 2 lần.
  4. Cập nhật/thêm `TOKEN_ISSUED` (không lưu token vào `dang_ky_cu_tri`), phát hành token ẩn danh `VG1...`, ghi nhật ký `ID_VERIFIED`.
- `KetQuaNopPhieu DichVuBoPhieuAnDanh.nopPhieuBauAnDanh(long id_nguoi_dung, long id_bau_cu, String token_an_danh, String nd_phieu_ma_hoa)`:
  1. Kiểm tra quyền `BO_PHIEU_AN_DANH`, kỳ `OPEN`, chữ ký HMAC của `token_an_danh` khớp kỳ.
  2. Khóa `dang_ky_cu_tri` kiểm tra trạng thái phải là `TOKEN_ISSUED` (nếu đã `BALLOT_CAST` → ném `IllegalStateException`).
  3. Tính `t_khoi_tron` (làm tròn 15 phút), `hash_token = sha256Hex(token)`, `hash_bien_nhan`.
  4. Chèn `token_da_dung` trước (PK `hash_token` chống replay), chèn `phieu_bau_ma_hoa` (Zero FK tới người dùng), cập nhật `dang_ky_cu_tri` sang `BALLOT_CAST` với `t_khoi_tron`, ghi `BALLOT_CAST`.
- `KetQuaNopPhieu DichVuBoPhieuAnDanh.maHoaVaNopPhieu(long id_nguoi_dung, long id_bau_cu, String token_an_danh, long id_ung_cu_vien)`: Kiểm tra `id_ung_cu_vien` thuộc kỳ, mã hóa AES-256-GCM rồi gọi `nopPhieuBauAnDanh`.
- `KetQuaTraCuuBienNhan DichVuBoPhieuAnDanh.traCuuBienNhan(String hash_bien_nhan_raw)`: Kiểm chứng biên nhận trong bảng `phieu_bau_ma_hoa`.
- `TrangThaiDangKyCuTri DichVuBoPhieuAnDanh.layTrangThaiCuTriTrongKy(long id_nguoi_dung, long id_bau_cu)`: Trả trạng thái `UNCLAIMED` / `TOKEN_ISSUED` / `BALLOT_CAST`.
- Private: `kiemTraKyDangMo(CuocBauCu)`.
- `DieuKhienBoPhieuAnDanh`: `xuLyXacThucId(...)`, `xuLyNopPhieu(...)`, `xuLyMaHoaVaNopPhieu(...)`, `xuLyTraCuuBienNhan(...)`.

### 4.4. UC5A — Kiểm phiếu & Kết quả (`BoGiaiMaPhieuBauCu`, `BoGiaiMaPhieuMacDinh`, `DichVuKiemPhieu`, `DieuKhienKiemPhieu`)
- `List<PhieuDaGiaiMa> BoGiaiMaPhieuBauCu.giaiMaDanhSachPhieu(long id_bau_cu, String key_bau_cu, List<PhieuBauMaHoa> ds_phieu_ma_hoa)`: Hợp đồng giải mã danh sách phiếu.
- `List<PhieuDaGiaiMa> BoGiaiMaPhieuMacDinh.giaiMaDanhSachPhieu(...)`: Giải mã từng lá phiếu AES-256-GCM qua `DichVuMatMaBauCu`.
- `BaoCaoKiemPhieu DichVuKiemPhieu.thucHienKiemPhieu(long id_nguoi_thuc_hien, long id_bau_cu)`: Kiểm tra quyền `THAM_GIA_KIEM_PHIEU`, khóa kỳ `CLOSED`, đối chiếu `sha256Hex(token_an_danh)` với `token_da_dung`, giải mã, chống đếm trùng `id_phieu`, lưu `ket_qua_kiem_phieu`, chuyển kỳ sang `TALLIED`, ghi `ELECTION_TALLIED`.
- `List<DongKetQua> DichVuKiemPhieu.layKetQuaKiemPhieu(long id_bau_cu)`: Truy vấn bảng kết quả kiểm phiếu đã công bố.
- `DieuKhienKiemPhieu`: `xuLyKiemPhieu(id_nguoi_thuc_hien_req, id_bau_cu_req)`, `xuLyLayKetQua(id_bau_cu_req)`.

### 4.5. UC5B — Kiểm toán & Kiểm chứng Chuỗi Băm (`DichVuKiemToan`, `DieuKhienKiemToan`)
- `List<NhatKyKiemToan> DichVuKiemToan.layDanhSachNhatKy(long id_nguoi_xem, Long id_bau_cu_loc)`: Kiểm tra quyền `XEM_NHAT_KY_KIEM_TOAN`, trả nhật ký toàn hệ thống hoặc theo kỳ.
- `KetQuaKiemChungNhatKy DichVuKiemToan.kiemChungChuoiNhatKy()`: Duyệt tuần tự `id_nhat_ky` từ bản ghi Genesis (`0...0`), kiểm tra `hash_truoc` nối tiếp và tính lại `SHA-256` để phát hiện đứt gãy hoặc sửa đổi trái phép.
- `DieuKhienKiemToan`: `xuLyLayNhatKy(id_nguoi_xem_req, id_bau_cu_loc_req)`, `xuLyKiemChungChuoi()`.

---

## 5. Thư mục `\UI` (`package UI`)

- **`BoDichVuHeThong`**: `khoiTaoTuDong()` (tự dò MySQL JDBC hợp lệ, fallback sang bộ nhớ), `khoiTaoCheDoDemoBoNho(boolean)`, `private napDuLieuMauBoNho(...)`.
- **`ChuDeGiaoDien`**: `caiDatGiaoDienHeThong()`, `vienThe(int)`, `taoThe(String)`, `taoNutChinh(String)`, `taoNutPhu(String)`, `taoNutNguyHiem(String)`, `taoNutThanhCong(String)`, `taoONhap(int)`, `taoOMatKhau(int)`, `chuanHoaONhap(JComponent)`, `taoNhanDam(String)`.
- **`KhungChinhVoteGuard`**: `KhungChinhVoteGuard(BoDichVuHeThong)`, `khoiTaoThanhTieuDe()`, `khoiTaoKhuVucChinh()`, `taoManKhongDuQuyen()`, `khoiTaoThanhTrangThai()`, `dangNhapThanhCong(ThongTinTaiKhoan)`, `dangXuat()`, `moManHinh(String)`, `capNhatGiaoDienTheoPhien()`, `layTaiKhoanHienTai()`, `hienThiDangXuLy(String)`, `hienThiThanhCong(String)`, `hienThiLoi(int, String)`, `hienThiThongTin(String)`.
- **`ManHinhXacThuc`**: `ManHinhXacThuc(...)`, `taoTabDangNhap()`, `taoTabDangKy()`, `taoHopTaiKhoanMau()`, `taoNutDienNhanh(...)`, `thucHienDangNhap()`, `thucHienDangKy()`.
- **`ManHinhCuTri`**: `ManHinhCuTri(...)`, `taoBannerBaoMat()`, `taoTheXacThucVaToken()`, `taoTheBoPhieuVaBienNhan()`, `taiDuLieu(ThongTinTaiKhoan)`, `datLaiKhiDangXuat()`, `capNhatThongTinKyDangChon()`, `thucHienXacThucId()`, `thucHienNopPhieu()`, `thucHienTraCuuBienNhan()`.
- **`ManHinhQuanTri`**: `ManHinhQuanTri(...)`, `taoTabNguoiDung()`, `taoTabBauCu()`, `taoTabWhitelist()`, `taiDuLieu(ThongTinTaiKhoan)`, `taiDanhSachNguoiDung()`, `thucHienDoiVaiTro()`, `thucHienDoiTrangThai(boolean)`, `taiDanhSachBauCu()`, `layIdBauCuDangChon()`, `taiChiTietBauCuDangChon()`, `thucHienTaoBauCu()`, `thucHienThemUngCuVien()`, `thucHienChuyenTrangThai(String)`, `chonFileDanhSachId()`, `thucHienNhapWhitelist()`.
- **`ManHinhKiemPhieuKiemToan`** & inner **`BieuDoKetQuaPanel`**: `BieuDoKetQuaPanel.capNhatDuLieu(...)`, `paintComponent(Graphics)`, `taoTabKiemPhieu()`, `taoTabKiemToan()`, `taiDuLieu(ThongTinTaiKhoan)`, `taiKetQuaKyDangChon()`, `thucHienKiemPhieu()`, `taiNhatKyKiemToan()`, `thucHienKiemChungChuoi()`, `rutGonHex(String)`.
- **`UngDungVoteGuard`**: `main(String[])` — điểm khởi chạy ứng dụng Java Swing.
- **`KiemThuHeThongVoteGuard`**: `main(String[])`, `xacNhan(boolean, String)` — kịch bản kiểm thử tích hợp end-to-end.
