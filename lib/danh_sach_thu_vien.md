# Danh sách Thư viện & Gói phụ thuộc — Dự án VoteGuard

Dự án **VoteGuard** được thiết kế theo hướng **Zero-Bloat (tối giản phụ thuộc ngoài)**: toàn bộ tầng mật mã, xử lý nghiệp vụ, giao tiếp JDBC và giao diện `javax.swing` sử dụng trực tiếp thư viện chuẩn **Java SE 21 (JDK 21 LTS)**, kết hợp tùy chọn duy nhất 01 driver MySQL JDBC khi triển khai với MySQL Server 8.0.

---

## 1. Thư viện ngoài (Runtime tùy chọn cho MySQL 8.0)

| Tên thư viện | Phiên bản khuyến nghị | Nơi lưu / Cách nạp | Tác dụng trong dự án | Tệp mã nguồn sử dụng |
| :--- | :--- | :--- | :--- | :--- |
| `mysql-connector-j` | `8.0.33` – `8.4.x` | Thư mục `lib/mysql-connector-j-*.jar`, nạp vào `-cp` khi chạy | Cung cấp driver `com.mysql.cj.jdbc.Driver` giao tiếp giao thức MySQL 8.0 (UTF-8, `DATETIME(6)`, `FOR UPDATE`, transaction ACID). | `database/CauHinhCSDL.java`, `database/NguonDuLieuJdbc.java`, `UI/BoDichVuHeThong.java` (nạp động qua `Class.forName(...)`, không lỗi biên dịch nếu chưa có `.jar`) |

---

## 2. Thư viện chuẩn Java SE 21 (JDK Standard Library) theo từng nhóm chức năng

### 2.1. Nhóm Cơ sở dữ liệu & Giao dịch (`java.sql.*`, `javax.sql.*`)
- **`javax.sql.DataSource`**: Chuẩn trừu tượng nguồn kết nối CSDL.
- **`java.sql.Connection`, `PreparedStatement`, `ResultSet`, `Statement`, `SQLException`, `SQLIntegrityConstraintViolationException`, `SQLFeatureNotSupportedException`, `DriverManager`, `Timestamp`, `Types`**: Thực thi truy vấn tham số hóa chống SQL Injection, quản lý giao dịch (`setAutoCommit`, `commit`, `rollback`, `setReadOnly`), khóa hàng (`FOR UPDATE`), ánh xạ khóa tự tăng (`RETURN_GENERATED_KEYS`) và xử lý dấu thời gian UTC `DATETIME(6)`.
- **Áp dụng cho từng tệp**:
  - `database/NguonDuLieuJdbc.java`: triển khai `DataSource` thông qua `DriverManager` và kiểm tra sẵn sàng driver MySQL.
  - `database/PhienGiaoDich.java`: gói đối tượng `Connection` truyền qua các phương thức Repo.
  - `database/BoQuanLyGiaoDichJdbc.java`: quản lý vòng đời transaction ACID (`commit` / `rollback`) và `Calendar` múi giờ UTC.
  - `database/jdbc/TienIchJdbc.java`: chuyển đổi `Instant` ↔ `Timestamp` (UTC, độ chính xác microsecond) và chuẩn hóa ngoại lệ trùng khóa `SQLIntegrityConstraintViolationException`.
  - `database/jdbc/NguoiDungJdbc.java`, `CuocBauCuJdbc.java`, `UngCuVienJdbc.java`, `DsCuTriHopLeJdbc.java`, `DangKyCuTriJdbc.java`, `PhieuBauMaHoaJdbc.java`, `TokenDaDungJdbc.java`, `NhatKyKiemToanJdbc.java`, `KetQuaKiemPhieuJdbc.java`: dùng `PreparedStatement` cho toàn bộ thao tác CRUD, batch insert (`addBatch`/`executeBatch`), khóa hàng `FOR UPDATE`.
  - `UI/BoDichVuHeThong.java`: dùng `Connection.isValid(2)` kiểm tra kết nối MySQL 8.0 trước khi quyết định chạy JDBC hay Demo bộ nhớ.

### 2.2. Nhóm Mật mã & An toàn thông tin (`javax.crypto.*`, `java.security.*`)
- **`java.security.SecureRandom`**: Sinh ngẫu nhiên an toàn mật mã cho khóa kỳ (`key_bau_cu` 256-bit), muối băm mật khẩu (`salt` 16 byte), `nonce` của token ẩn danh (24 byte) và vector khởi tạo GCM IV (12 byte).
- **`javax.crypto.SecretKeyFactory`, `javax.crypto.spec.PBEKeySpec`**: Băm mật khẩu bằng `PBKDF2WithHmacSHA256` (120.000 vòng lặp, 256-bit).
- **`javax.crypto.Mac`, `javax.crypto.spec.SecretKeySpec`**: Tính `HmacSHA256` để dẫn xuất khóa con (`danXuatKhoaCon`), băm danh tính cử tri theo từng kỳ (`bamDanhTinhTheoKy`) và ký token ẩn danh (`phatHanhTokenAnDanh`).
- **`javax.crypto.Cipher`, `javax.crypto.spec.GCMParameterSpec`**: Mã hóa xác thực `AES/GCM/NoPadding` (khóa 256-bit, tag 128-bit, AAD gắn `id_bau_cu`) cho nội dung lá phiếu.
- **`java.security.MessageDigest`**: Băm `SHA-256` (tính `hash_token`, `hash_bien_nhan`, `hash_du_lieu`, `hash_hien_tai` trong nhật ký kiểm toán) và so sánh constant-time (`MessageDigest.isEqual`) chống tấn công định thời (timing attack).
- **Áp dụng cho từng tệp**:
  - `security/DichVuMatMaBauCu.java`: sử dụng toàn bộ các lớp mật mã trên.
  - `security/BoGhiNhatKyKiemToan.java`, `baucu/DichVuKiemPhieu.java`, `baucu/DichVuBoPhieuAnDanh.java`, `baucu/BoGiaiMaPhieuMacDinh.java`, `account/DichVuXacThuc.java`: gọi thông qua `DichVuMatMaBauCu`.

### 2.3. Nhóm Thời gian, Mã hóa chuỗi & Tập hợp (`java.time.*`, `java.util.*`, `java.nio.*`)
- **`java.time.Instant`, `java.time.temporal.ChronoUnit`**: Quản lý dấu thời gian UTC ở độ chính xác `MICROS` khớp `DATETIME(6)` của MySQL 8.0, kiểm tra hiệu lực thời gian bầu cử (`t_bat_dau`, `t_ket_thuc`) và làm tròn mốc `t_khoi_tron` theo khung 15 phút.
- **`java.util.Base64`**: Mã hóa/giải mã Base64 & Base64URL cho `key_bau_cu`, `salt`, `nonce`, `iv`, ciphertext.
- **`java.nio.charset.StandardCharsets`, `java.nio.file.Files`, `java.io.File`**: Đọc file CSV/TXT danh sách cử tri hợp lệ (UTF-8) và chuyển chuỗi sang byte khi băm/mã hóa.
- **`java.util.concurrent.atomic.AtomicLong`, `java.util.concurrent.locks.ReentrantLock`**: Sinh ID tự tăng và khóa đồng thời an toàn đa luồng trong mô phỏng `KhoDuLieuBoNho`.
- **`java.util.*` (`List`, `Map`, `LinkedHashMap`, `Set`, `EnumSet`, `LinkedHashSet`, `Optional`, `Arrays`, `Objects`, `Calendar`, `TimeZone`)**: Xử lý tập quyền RBAC (`EnumSet`), khử trùng danh sách ID (`LinkedHashSet`), xóa sạch mảng mật khẩu/khóa nhạy cảm trong RAM (`Arrays.fill`).

### 2.4. Nhóm Giao diện Desktop (`javax.swing.*`, `java.awt.*`)
- **`javax.swing.*` (`JFrame`, `JPanel`, `JTabbedPane`, `JTable`, `DefaultTableModel`, `JButton`, `JLabel`, `JTextField`, `JPasswordField`, `JTextArea`, `JComboBox`, `JRadioButton`, `ButtonGroup`, `JSpinner`, `JScrollPane`, `JProgressBar`, `JFileChooser`, `SwingWorker`, `SwingUtilities`, `UIManager`, `BorderFactory`)**: Xây dựng toàn bộ giao diện người dùng phân tách theo vai trò, thực thi tác vụ nền không treo giao diện qua `SwingWorker`.
- **`java.awt.*` (`BorderLayout`, `CardLayout`, `FlowLayout`, `GridBagLayout`, `GridLayout`, `Color`, `Font`, `Dimension`, `Cursor`, `Graphics`, `Graphics2D`, `RenderingHints`)**: Bố cục responsive, bảng màu/kiểu chữ thống nhất (`ChuDeGiaoDien`) và vẽ biểu đồ thanh ngang kết quả kiểm phiếu trực tiếp bằng `Graphics2D`.
- **Áp dụng cho từng tệp**: Toàn bộ các lớp trong thư mục `UI/` (`ChuDeGiaoDien.java`, `KhungChinhVoteGuard.java`, `ManHinhXacThuc.java`, `ManHinhCuTri.java`, `ManHinhQuanTri.java`, `ManHinhKiemPhieuKiemToan.java`, `UngDungVoteGuard.java`).
