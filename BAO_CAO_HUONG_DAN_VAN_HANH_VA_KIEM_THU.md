# BÁO CÁO HƯỚNG DẪN VẬN HÀNH VÀ KIỂM THỬ HỆ THỐNG VOTEGUARD

---

## 1. Giới thiệu và Môi trường thực thi

### 1.1. Đặt vấn đề kỹ thuật
Hệ thống bỏ phiếu điện tử đòi hỏi sự kết hợp đồng thời giữa tính xác thực đối tượng tham gia (chỉ cử tri hợp lệ mới được bỏ phiếu một lần) và tính bí mật tuyệt đối của lá phiếu (không thể truy ngược từ nội dung lá phiếu về danh tính cử tri). **VoteGuard** được thiết kế và cài đặt nhằm giải quyết bài toán này ở cả tầng lưu trữ cơ sở dữ liệu lẫn tầng xử lý mật mã, đồng thời cung cấp cơ chế kiểm chứng tính toàn vẹn dữ liệu thông qua chuỗi băm kiểm toán.

### 1.2. Kiến trúc tổng thể
Mã nguồn hệ thống được tổ chức theo mô hình phân tầng hướng đối tượng gồm 7 gói chức năng:
- `database/`: Tầng truy xuất dữ liệu (Data Access Layer), bao gồm các kịch bản DDL/DML MySQL 8.0 (`voteguard_tao_csdl.sql`, `voteguard_nhap_du_lieu_mau.sql`, `voteguard_xuat_du_lieu.sql`, `voteguard_cap_nhat_csdl.sql`), lớp cấu hình (`CauHinhCSDL`, `NguonDuLieuJdbc`), bộ quản lý giao dịch (`BoQuanLyGiaoDichJdbc`), 10 thực thể (`database.entity`), 9 giao diện kho lưu trữ (`database.repo`), 9 lớp triển khai JDBC (`database.jdbc`) và 10 lớp mô phỏng bộ nhớ (`database.bonho`).
- `security/`: Tầng dịch vụ mật mã (`DichVuMatMaBauCu`) và ghi nhật ký chuỗi băm (`BoGhiNhatKyKiemToan`).
- `account/`: Tầng xác thực và kiểm soát truy cập dựa trên vai trò RBAC (`QuyenHeThong`, `BoPhanQuyenVaiTro`, `BoKiemTraQuyen`, `DichVuXacThuc`, `DieuKhienXacThuc`, `DichVuQuanTriNguoiDung`, `DieuKhienQuanTriNguoiDung`).
- `baucu/`: Tầng nghiệp vụ bầu cử, quản lý danh sách hợp lệ, bỏ phiếu ẩn danh, kiểm phiếu và kiểm toán (`DichVuQuanLyBauCu`, `DichVuDanhSachHopLe`, `DichVuBoPhieuAnDanh`, `DichVuKiemPhieu`, `DichVuKiemToan` cùng các lớp điều khiển và dữ liệu tương ứng).
- `UI/`: Tầng giao diện người dùng sử dụng thư viện chuẩn `javax.swing` (`UngDungVoteGuard`, `BoDichVuHeThong`, `KhungChinhVoteGuard`, `ManHinhXacThuc`, `ManHinhCuTri`, `ManHinhQuanTri`, `ManHinhKiemPhieuKiemToan`) và bộ kiểm thử tích hợp (`KiemThuHeThongVoteGuard`).
- `lib/` và `function/`: Tài liệu đặc tả thư viện phụ thuộc, hướng dẫn biên dịch, bảng sắp xếp ca sử dụng và danh mục toàn bộ hàm trong hệ thống.

### 1.3. Yêu cầu môi trường phần mềm và phần cứng
- **Bộ phát triển Java:** Java Development Kit (JDK) phiên bản **21** trở lên.
- **Hệ quản trị cơ sở dữ liệu (tùy chọn khi chạy chế độ CSDL thật):** MySQL Server **8.0** trở lên (hỗ trợ engine `InnoDB`, bộ mã `utf8mb4_unicode_ci` và độ chính xác thời gian `DATETIME(6)`).
- **Trình điều khiển JDBC:** `mysql-connector-j` (phiên bản `8.0.x` – `8.4.x`), đặt tại thư mục `lib/` khi chạy chế độ MySQL thật.
- **Môi trường vận hành:** Máy trạm chạy Windows, Linux hoặc macOS có hỗ trợ giao diện đồ họa Desktop (AWT/Swing).

---

## 2. Thiết lập cơ sở dữ liệu và Cấu hình vận hành

### 2.1. Quy trình khởi tạo cơ sở dữ liệu MySQL 8.0
Khi triển khai ở chế độ cơ sở dữ liệu thực, người vận hành thực hiện tuần tự các kịch bản SQL trong thư mục `database/`:
1. **Khởi tạo lược đồ (`database/voteguard_tao_csdl.sql`):** Tạo cơ sở dữ liệu `votegard_java` và 9 bảng chuẩn 3NF (`nguoi_dung`, `cuoc_bau_cu`, `dang_ky_cu_tri`, `ds_cu_tri_hop_le`, `ung_cu_vien`, `phieu_bau_ma_hoa`, `token_da_dung`, `nhat_ky_kiem_toan`, `ket_qua_kiem_phieu`).
2. **Nạp dữ liệu mẫu (`database/voteguard_nhap_du_lieu_mau.sql`):** Nạp sẵn các tài khoản đại diện cho 3 vai trò (`ADMIN`, `AUDITOR`, `VOTER`), 01 cuộc bầu cử ở trạng thái `OPEN`, 03 ứng cử viên và 03 mã định danh hợp lệ đã băm.
3. **Các kịch bản hỗ trợ vận hành:** `voteguard_xuat_du_lieu.sql` (truy vấn thống kê, xuất kết quả, kiểm chứng `Zero Foreign Key` qua `information_schema.KEY_COLUMN_USAGE`) và `voteguard_cap_nhat_csdl.sql` (đóng các kỳ bầu cử quá hạn `t_ket_thuc`).

### 2.2. Cấu hình kết nối và Biên dịch
Lớp `database/CauHinhCSDL.java` định nghĩa thông số kết nối mặc định:
- **URL JDBC:** `jdbc:mysql://localhost:3306/votegard_java?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true`
- **Tài khoản mặc định:** `root`, mật khẩu rỗng `""`.
- **Cấu hình động:** Hỗ trợ ghi đè thông qua các biến môi trường `VOTEGUARD_DB_URL`, `VOTEGUARD_DB_USER` và `VOTEGUARD_DB_PASS`.

Lệnh biên dịch toàn bộ 78 tệp mã nguồn Java (tại thư mục gốc dự án trên Windows PowerShell):
```powershell
New-Item -ItemType Directory -Path out -Force | Out-Null
$files = @()
foreach ($dir in @("database", "security", "account", "baucu", "UI")) {
    $files += (Get-ChildItem -Path $dir -Recurse -Filter "*.java" | ForEach-Object { $_.FullName })
}
javac -encoding UTF-8 -d out $files
```

### 2.3. Khởi chạy ứng dụng ở hai chế độ dữ liệu
Lớp `UI.BoDichVuHeThong.khoiTaoTuDong()` tự động kiểm tra sự sẵn sàng của driver `com.mysql.cj.jdbc.Driver` và khả năng kết nối tới MySQL (`Connection.isValid(2)`):
- **Chế độ MySQL 8.0 JDBC:** Đặt tệp `mysql-connector-j-*.jar` vào `lib/` và chạy:
  ```powershell
  java -cp "out;lib/*" UI.UngDungVoteGuard
  ```
- **Chế độ mô phỏng bộ nhớ (`KhoDuLieuBoNho`):** Nếu không có driver hoặc MySQL Server chưa khởi động, hệ thống tự động chuyển sang kho dữ liệu bộ nhớ cục bộ (mô phỏng đầy đủ ràng buộc khóa và giao dịch):
  ```powershell
  java -cp out UI.UngDungVoteGuard
  ```

### 2.4. Danh sách tài khoản và dữ liệu mẫu phục vụ thực nghiệm
| Vai trò | Email đăng nhập | Mật khẩu | Thông tin bổ sung |
| :--- | :--- | :--- | :--- |
| `ADMIN` | `admin@voteguard.vn` | `Admin@123` | Quản trị viên Hệ thống |
| `AUDITOR` | `auditor@voteguard.vn` | `Auditor@123` | Kiểm toán viên Độc lập |
| `VOTER` | `voter1@voteguard.vn` | `Voter@123` | Nguyễn Văn An — CCCD hợp lệ: `079200001001` |
| `VOTER` | `voter2@voteguard.vn` | `Voter@123` | Trần Thị Bình — CCCD hợp lệ: `079200001002` |

Cuộc bầu cử mẫu số 1 mang tiêu đề *"Bầu cử Ban Chấp hành Hội đồng Sinh viên 2026"* ở trạng thái `OPEN`, loại định danh yêu cầu `CCCD`, gồm 3 ứng cử viên (`UCV01`, `UCV02`, `UCV03`) và 3 mã hợp lệ (`079200001001`, `079200001002`, `079200001003`).

---

## 3. Quy trình vận hành theo vai trò

### 3.1. Khách / Người dùng chung (`ManHinhXacThuc` — UC1)
- **Đăng ký:** Tại tab *Đăng ký tài khoản*, người dùng nhập họ tên, email và mật khẩu ($\ge 8$ ký tự). Hệ thống chuẩn hóa dữ liệu, băm mật khẩu bằng `PBKDF2WithHmacSHA256` (120.000 vòng lặp, salt 16 byte), lưu tài khoản với vai trò mặc định `VOTER` và ghi sự kiện `USER_REGISTERED` vào `nhat_ky_kiem_toan`.
- **Đăng nhập:** Tại tab *Đăng nhập*, người dùng nhập email và mật khẩu. Hệ thống kiểm tra trạng thái `tt_hoat_dong` và đối chiếu mật khẩu ở thời gian hằng (`MessageDigest.isEqual`). Sau khi thành công, `KhungChinhVoteGuard` điều hướng tự động tới phân hệ tương ứng với vai trò.

### 3.2. Quản trị viên — `ADMIN` (`ManHinhQuanTri` — UC2, UC3A, UC3B)
- **Quản trị người dùng (Tab 1):** Lọc danh sách theo `vai_tro`; chọn tài khoản để cập nhật `vai_tro` (`VOTER`, `ADMIN`, `AUDITOR`) hoặc khóa/mở khóa `tt_hoat_dong`. Hệ thống chặn thao tác tự hạ quyền, tự khóa bản thân hoặc khóa `ADMIN` cuối cùng đang hoạt động.
- **Quản lý cuộc bầu cử và ứng cử viên (Tab 2):** Tạo kỳ bầu cử mới ở trạng thái `CREATED` (tự sinh `key_bau_cu` 256-bit), thêm danh sách ứng cử viên (chỉ cho phép khi kỳ đang `CREATED`), theo dõi thống kê và điều chuyển vòng đời `CREATED` $\rightarrow$ `OPEN` (đòi hỏi $\ge 2$ ứng cử viên và $\ge 1$ cử tri hợp lệ) $\rightarrow$ `CLOSED`.
- **Nhập danh sách cử tri hợp lệ (Tab 3):** Chọn kỳ đang `CREATED` hoặc `OPEN`, chọn nguồn `FILE_IMPORT` (đọc tệp CSV/TXT qua `JFileChooser`) hoặc `AUTHORITY_API`. Hệ thống khử trùng danh sách đầu vào, băm từng mã định danh bằng `HMAC-SHA256(key_bau_cu, ID)` và lưu hàng loạt vào `ds_cu_tri_hop_le`.

### 3.3. Cử tri — `VOTER` (`ManHinhCuTri` — UC4A, UC4B, UC4C)
- **Xác thực định danh và nhận token (UC4A):** Chọn kỳ bầu cử đang `OPEN`, nhập mã định danh theo `loai_id_yeu_cau` của kỳ. Hệ thống kiểm tra sự tồn tại của `hash_danh_tinh` trong `ds_cu_tri_hop_le`, đảm bảo chưa có tài khoản nào khác dùng mã này trong kỳ, cập nhật `dang_ky_cu_tri` sang `TOKEN_ISSUED` và cấp `token_an_danh` (dạng `VG1.<id_bau_cu>.<nonce>.<sig>`).
- **Mã hóa và nộp phiếu ẩn danh (UC4B):** Chọn 01 ứng cử viên và kích hoạt nộp phiếu. Hệ thống mã hóa lựa chọn bằng `AES-256-GCM`, lưu `SHA-256(token)` vào `token_da_dung`, lưu phiếu vào `phieu_bau_ma_hoa` với mốc thời gian làm tròn khung 15 phút (`t_khoi_tron`) và trả về `hash_bien_nhan`.
- **Tra cứu biên nhận (UC4C):** Nhập `hash_bien_nhan` vào ô kiểm chứng để xác nhận lá phiếu đã được ghi nhận trong hòm phiếu công khai.

### 3.4. Kiểm toán viên (`AUDITOR`) và Quản trị viên (`ADMIN`) (`ManHinhKiemPhieuKiemToan` — UC5A, UC5B)
- **Kiểm phiếu và công bố kết quả (UC5A):** Chọn kỳ ở trạng thái `CLOSED` và kích hoạt kiểm phiếu. Hệ thống đối chiếu `SHA-256(token_an_danh)` với `token_da_dung`, giải mã các lá phiếu hợp lệ, lưu tổng hợp vào `ket_qua_kiem_phieu`, chuyển kỳ sang `TALLIED` và hiển thị bảng số liệu cùng biểu đồ tỷ lệ.
- **Kiểm toán chuỗi băm (UC5B):** Tải toàn bộ bản ghi `nhat_ky_kiem_toan` và kích hoạt kiểm chứng toàn vẹn chuỗi băm từ bản ghi Genesis (`000...0`).

---

## 4. Phương pháp luận và Kịch bản kiểm thử (Thực nghiệm)

### 4.1. Thực thi bộ kiểm thử tự động
Hệ thống tích hợp sẵn lớp `UI.KiemThuHeThongVoteGuard` thực hiện kiểm thử end-to-end không cần giao diện đồ họa trên `KhoDuLieuBoNho`:
```powershell
java -cp out UI.KiemThuHeThongVoteGuard
```
- **Tiêu chí đạt:** Chương trình kết thúc với mã thoát `0` và xuất thông báo `PASS ALL: Da kiem thu thanh cong toan bo 7 thu muc, UC1->UC5B, chong phat lai, Zero-FK va chuoi bam kiem toan!`.
- **Tiêu chí không đạt:** Ném `AssertionError` chỉ rõ mã Use Case và điều kiện vi phạm.

### 4.2. Đặc tả chi tiết các ca kiểm thử (Test Cases)

| Mã ca | Mục tiêu kiểm thử | Điều kiện tiên quyết | Trình tự thực hiện | Kết quả kỳ vọng | Cơ chế kiểm chứng |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC01** | Đăng ký tài khoản cử tri mới (UC1) | Email chưa tồn tại trong `nguoi_dung` | Gọi `xuLyDangKy` với họ tên, email hợp lệ, mật khẩu $\ge 8$ ký tự | Mã `201`; `vai_tro = 'VOTER'`, `tt_hoat_dong = TRUE` | Kiểm tra `PhanHoiXacThuc.thanh_cong()` và bản ghi `USER_REGISTERED` |
| **TC02** | Chặn đăng nhập khi tài khoản bị khóa (UC1/UC2) | Tài khoản tồn tại, `tt_hoat_dong = FALSE` | Gọi `xuLyDangNhap` với đúng email và mật khẩu | Mã `401`; từ chối tạo phiên đăng nhập | Kiểm tra `ma_trang_thai == 401` |
| **TC03** | Kiểm soát truy cập RBAC & chống tự khóa Admin (UC2) | Đã có phiên `ADMIN` và `VOTER` | (1) `VOTER` gọi `xuLyLayDanhSach`; (2) `ADMIN` tự khóa chính mình | (1) Mã `403`; (2) Mã `409` | Kiểm tra `BoKiemTraQuyen` và điều kiện khóa hàng `FOR UPDATE` |
| **TC04** | Khử trùng danh sách cử tri hợp lệ (UC3B) | Kỳ đang `CREATED` | Nhập danh sách `["SV2026001", "SV2026002", "SV2026001"]` | Mã `200`; `sl_doc_vao = 2`, `sl_them_moi = 2` | Kiểm tra giá trị `KetQuaNhapDanhSachHopLe` |
| **TC05** | Từ chối định danh ngoài danh sách trắng (UC4A) | Kỳ đang `OPEN`, tài khoản `VOTER` | Gọi `xuLyXacThucId` với mã `SV9999999` | Mã `403`; không cấp token | Kiểm tra `tonTaiHashDanhTinh == false` |
| **TC06** | Chặn 2 tài khoản dùng chung 1 CCCD/MSSV (UC4A) | Voter 1 đã xác thực `SV2026001` | Voter 3 gọi `xuLyXacThucId` với chính `SV2026001` | Mã `409`; từ chối cấp token lần 2 | Ràng buộc `uq_dk_bau_cu_hash_dt` và `khoaVaTimTheoBauCuVaHashDanhTinh` |
| **TC07** | Bỏ phiếu ẩn danh & Tra cứu biên nhận (UC4B/4C) | Voter có `token_an_danh` hợp lệ | Gọi `xuLyMaHoaVaNopPhieu`, sau đó gọi `xuLyTraCuuBienNhan` | Mã `201` & `200`; `ton_tai == true` | Kiểm tra `phieu_bau_ma_hoa` (Zero-FK) và `token_da_dung` |
| **TC08** | Chống tấn công phát lại (Replay Attack) (UC4B) | Token `tok1` đã được sử dụng | Gửi lại `xuLyMaHoaVaNopPhieu` với chính `tok1` | Từ chối (`thanh_cong == false`) | Khóa chính `hash_token` trên bảng `token_da_dung` |
| **TC09** | Chặn nhảy cóc trạng thái sang `TALLIED` ở UC3A | Kỳ đang `OPEN` | Admin gọi `xuLyChuyenTrangThai(..., "TALLIED")` | Từ chối (`thanh_cong == false`) | Kiểm tra máy trạng thái trong `DichVuQuanLyBauCu` |
| **TC10** | Kiểm phiếu kỳ `CLOSED` & Kiểm chứng chuỗi băm (UC5A/5B) | Kỳ `CLOSED`, có 2 phiếu hợp lệ | Auditor gọi `xuLyKiemPhieu` rồi gọi `xuLyKiemChungChuoi` | Mã `200`; `sl_phieu_hop_le = 2`; `chuoi_hop_le = true` | Kiểm tra `ket_qua_kiem_phieu` và tính lại SHA-256 từ Genesis |
| **TC11** | Phát hiện giả mạo dữ liệu nhật ký kiểm toán (UC5B) | Đã có chuỗi `nhat_ky_kiem_toan` | Sửa `loai_su_kien` ở bản ghi #1, chạy `xuLyKiemChungChuoi` | `chuoi_hop_le == false`, phát hiện sai lệch | So sánh `hash_tinh_lai` với `hash_hien_tai` |

---

## 5. Nhận xét thực nghiệm và Hạn chế kỹ thuật

- **Độ tin cậy qua thực nghiệm:** Toàn bộ 78 tệp mã nguồn Java biên dịch thành công trên JDK 21 và vượt qua tất cả 11 nhóm kịch bản kiểm thử trong `UI.KiemThuHeThongVoteGuard`, chứng minh tính đúng đắn của giao dịch ACID, cơ chế chống phát lại và khả năng phát hiện sai lệch chuỗi băm.
- **Hạn chế kỹ thuật:** Hiện tại, khóa bí mật `key_bau_cu` được lưu trực tiếp trong bảng `cuoc_bau_cu` và giao diện triển khai dưới dạng ứng dụng Desktop Swing cục bộ. Khi mở rộng sang môi trường sản xuất quy mô lớn, cần bổ sung cơ chế bọc khóa bằng Master Key/HSM, phân mảnh khóa giải mã theo ngưỡng Shamir ($k/n$) cho từng kiểm toán viên nắm giữ độc lập và xây dựng tầng API Web/REST.
