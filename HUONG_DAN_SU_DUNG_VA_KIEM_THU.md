# Hướng dẫn Sử dụng, Cài đặt & Kiểm thử — Hệ thống VoteGuard

Tài liệu này hướng dẫn chi tiết cách cài đặt, khởi chạy, vận hành theo từng vai trò và kiểm thử hệ thống bỏ phiếu điện tử ẩn danh **VoteGuard** dựa trên mã nguồn thực tế của dự án.

---

## 1. Tổng quan hệ thống & Yêu cầu môi trường

**VoteGuard** là ứng dụng bỏ phiếu điện tử ẩn danh viết bằng **Java SE 21 (JDK 21)**, sử dụng giao diện **Java Swing (`javax.swing`)** và cơ sở dữ liệu **MySQL 8.0** (chuẩn 3NF, engine `InnoDB`, bộ mã `utf8mb4_unicode_ci`).

### Yêu cầu môi trường
- **Java Development Kit (JDK):** Phiên bản **21** trở lên (mã nguồn sử dụng `record`, `switch` expression, text block `"""`).
- **MySQL Server (tùy chọn khi chạy chế độ CSDL thật):** Phiên bản **8.0** trở lên.
- **JDBC Driver (khi kết nối MySQL thật):** `mysql-connector-j` (ví dụ `mysql-connector-j-8.x.x.jar`), đặt trong thư mục `lib/`.
- **Hệ điều hành:** Windows, Linux hoặc macOS có hỗ trợ giao diện đồ họa (Desktop GUI).

### Cấu trúc thư mục dự án (7 gói chức năng)
- `database/`: Kịch bản SQL MySQL 8.0 (`voteguard_tao_csdl.sql`, `voteguard_nhap_du_lieu_mau.sql`, `voteguard_xuat_du_lieu.sql`, `voteguard_cap_nhat_csdl.sql`), cấu hình kết nối (`CauHinhCSDL`, `NguonDuLieuJdbc`), quản lý giao dịch (`BoQuanLyGiaoDichJdbc`), 10 thực thể `entity/`, 9 giao diện `repo/`, 9 lớp `jdbc/` (`PreparedStatement`, `FOR UPDATE`) và 10 lớp `bonho/` (chạy Demo bộ nhớ).
- `security/`: `DichVuMatMaBauCu` (sinh `key_bau_cu`, dẫn xuất khóa con, `HMAC-SHA256`, `AES-256-GCM`, `PBKDF2WithHmacSHA256`, `SHA-256`, làm tròn khung 15 phút) và `BoGhiNhatKyKiemToan`.
- `account/`: `QuyenHeThong`, `BoPhanQuyenVaiTro`, `BoKiemTraQuyen`, `ThongTinTaiKhoan`, `DichVuXacThuc`, `DieuKhienXacThuc` (UC1), `DichVuQuanTriNguoiDung`, `DieuKhienQuanTriNguoiDung` (UC2).
- `baucu/`: `DuLieuBauCu`, `DichVuQuanLyBauCu`, `DieuKhienQuanLyBauCu` (UC3A), `DichVuDanhSachHopLe`, `DieuKhienDanhSachHopLe` (UC3B), `DuLieuBoPhieu`, `DichVuBoPhieuAnDanh`, `DieuKhienBoPhieuAnDanh` (UC4A/B/C), `DuLieuKiemPhieu`, `BoGiaiMaPhieuBauCu`, `BoGiaiMaPhieuMacDinh`, `DichVuKiemPhieu`, `DieuKhienKiemPhieu` (UC5A), `DichVuKiemToan`, `DieuKhienKiemToan` (UC5B).
- `UI/`: `UngDungVoteGuard`, `BoDichVuHeThong`, `ChuDeGiaoDien`, `KhungChinhVoteGuard`, `ManHinhXacThuc`, `ManHinhCuTri`, `ManHinhQuanTri`, `ManHinhKiemPhieuKiemToan`, `KiemThuHeThongVoteGuard`.
- `lib/`: Tài liệu danh sách thư viện (`danh_sach_thu_vien.md`) và hướng dẫn biên dịch (`huong_dan_bien_dich_va_chay.md`).
- `function/`: Tài liệu sắp xếp Use Case (`sap_xep_use_case.md`) và danh sách toàn bộ hàm (`danh_sach_toan_bo_ham.md`).

---

## 2. Hướng dẫn Cài đặt & Khởi chạy

### 2.1. Khởi tạo cơ sở dữ liệu MySQL 8.0 (khi dùng CSDL thật)
Chạy lần lượt các tệp SQL trong thư mục `database/` trên MySQL 8.0:
1. **`database/voteguard_tao_csdl.sql`**: Tạo database `votegard_java` và 9 bảng chuẩn 3NF (`nguoi_dung`, `cuoc_bau_cu`, `dang_ky_cu_tri`, `ds_cu_tri_hop_le`, `ung_cu_vien`, `phieu_bau_ma_hoa`, `token_da_dung`, `nhat_ky_kiem_toan`, `ket_qua_kiem_phieu`).
2. **`database/voteguard_nhap_du_lieu_mau.sql`** *(tùy chọn)*: Nạp sẵn 4 tài khoản mẫu, 1 cuộc bầu cử đang `OPEN`, 3 ứng cử viên và 3 mã CCCD hợp lệ đã băm.
3. Các script hỗ trợ vận hành:
   - `database/voteguard_xuat_du_lieu.sql`: Truy vấn thống kê kỳ bầu cử, xuất kết quả kiểm phiếu, xuất biên nhận công khai, xuất nhật ký kiểm toán và kiểm chứng `Zero Foreign Key` qua `information_schema.KEY_COLUMN_USAGE`.
   - `database/voteguard_cap_nhat_csdl.sql`: Đóng tự động các kỳ quá hạn `t_ket_thuc`.

**Cấu hình kết nối (`database/CauHinhCSDL.java`):**
Mặc định hệ thống kết nối tới:
- URL: `jdbc:mysql://localhost:3306/votegard_java?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true`
- User: `root`, Password: `""`
Có thể ghi đè bằng biến môi trường trước khi chạy: `VOTEGUARD_DB_URL`, `VOTEGUARD_DB_USER`, `VOTEGUARD_DB_PASS`.

### 2.2. Biên dịch toàn bộ dự án (Windows PowerShell)
Mở PowerShell tại thư mục gốc dự án và chạy:
```powershell
New-Item -ItemType Directory -Path out -Force | Out-Null
$files = @()
foreach ($dir in @("database", "security", "account", "baucu", "UI")) {
    $files += (Get-ChildItem -Path $dir -Recurse -Filter "*.java" | ForEach-Object { $_.FullName })
}
javac -encoding UTF-8 -d out $files
```

### 2.3. Khởi chạy ứng dụng giao diện Swing (`UI.UngDungVoteGuard`)
- **Chế độ Demo Bộ nhớ cục bộ (`KhoDuLieuBoNho`):** Tự động kích hoạt nếu chưa có `mysql-connector-j` hoặc chưa bật MySQL Server:
  ```powershell
  java -cp out UI.UngDungVoteGuard
  ```
- **Chế độ MySQL 8.0 JDBC thật:** Đặt `mysql-connector-j-8.x.x.jar` vào thư mục `lib/`, cấu hình biến môi trường (nếu cần) và chạy:
  ```powershell
  java -cp "out;lib/*" UI.UngDungVoteGuard
  ```
  `BoDichVuHeThong.khoiTaoTuDong()` sẽ tự kiểm tra driver và `Connection.isValid(2)` để chọn chế độ phù hợp, hiển thị rõ ở thanh tiêu đề cửa sổ chính.

### 2.4. Tài khoản & Dữ liệu mẫu có sẵn (ở cả Demo Bộ nhớ & `voteguard_nhap_du_lieu_mau.sql`)
| Vai trò | Email đăng nhập | Mật khẩu | Ghi chú |
| :--- | :--- | :--- | :--- |
| `ADMIN` | `admin@voteguard.vn` | `Admin@123` | Toàn quyền quản trị người dùng, kỳ bầu cử, kiểm phiếu, kiểm toán |
| `AUDITOR` | `auditor@voteguard.vn` | `Auditor@123` | Quyền kiểm phiếu, xem nhật ký và kiểm chứng chuỗi băm |
| `VOTER` | `voter1@voteguard.vn` | `Voter@123` | Cử tri 1 — CCCD hợp lệ mẫu: `079200001001` |
| `VOTER` | `voter2@voteguard.vn` | `Voter@123` | Cử tri 2 — CCCD hợp lệ mẫu: `079200001002` |

- **Kỳ bầu cử mẫu #1:** *"Bầu cử Ban Chấp hành Hội đồng Sinh viên 2026"* (Trạng thái `OPEN`, loại ID `CCCD`, gồm 3 ứng cử viên `UCV01` Lê Minh Khôi, `UCV02` Phạm Ngọc Mai, `UCV03` Hoàng Đức Thịnh; danh sách hợp lệ gồm `079200001001`, `079200001002`, `079200001003`).

---

## 3. Hướng dẫn Sử dụng Chi tiết theo Từng Vai trò

### 3.1. Khách / Người dùng chung (`ManHinhXacThuc` — UC1)
1. **Đăng ký tài khoản mới:**
   - Chọn tab **Đăng ký tài khoản**, nhập *Họ và tên*, *Email*, *Mật khẩu* ($\ge 8$ ký tự) và *Nhập lại mật khẩu*.
   - Nhấn **Tạo tài khoản Cử tri**. Hệ thống mặc định gán vai trò `VOTER`.
2. **Đăng nhập:**
   - Chọn tab **Đăng nhập**, nhập *Email* và *Mật khẩu* (hoặc nhấn các nút điền nhanh *Admin / Auditor / Voter 1 / Voter 2* ở hộp tài khoản mẫu).
   - Nhấn **Đăng nhập hệ thống**. Nếu tài khoản bị khóa (`tt_hoat_dong = FALSE`), hệ thống báo lỗi `401` rõ ràng.

### 3.2. Quản trị viên — `ADMIN` (`ManHinhQuanTri` — UC2, UC3A, UC3B)
1. **Tab 1 — Quản trị Người dùng (UC2):**
   - Chọn bộ lọc vai trò và nhấn **Tải danh sách**.
   - Chọn 01 dòng tài khoản trong bảng, chọn vai trò mới (`VOTER`, `ADMIN`, `AUDITOR`) rồi nhấn **Cập nhật vai trò**, hoặc nhấn **Mở khóa / Khóa tài khoản**.
   - Hệ thống tự động chặn nếu Admin tự hạ quyền/tự khóa chính mình hoặc khóa Admin cuối cùng.
2. **Tab 2 — Cuộc bầu cử & Ứng cử viên (UC3A):**
   - Nhập *Tiêu đề*, *Mô tả*, chọn *Loại ID* (`CCCD`, `MSSV`, `EMPLOYEE_ID`), ngưỡng Shamir (`k`, `n`), số ngày hiệu lực và nhấn **Tạo cuộc bầu cử (CREATED)**.
   - Chọn kỳ vừa tạo trong bảng, nhập thông tin ứng cử viên bên cột phải và nhấn **Thêm ứng cử viên** (thêm tối thiểu 2 ứng cử viên khi kỳ còn `CREATED`).
   - Sau khi đã có đủ ứng cử viên và danh sách cử tri hợp lệ, nhấn **Mở bỏ phiếu (OPEN)**; khi kết thúc, nhấn **Đóng bỏ phiếu (CLOSED)**.
3. **Tab 3 — Nhập Danh sách Cử tri Hợp lệ (UC3B):**
   - Chọn kỳ bầu cử (`CREATED` hoặc `OPEN`), chọn nguồn (`FILE_IMPORT` hoặc `AUTHORITY_API`), nhập mã tham chiếu nguồn hoặc nhấn **Chọn File CSV/TXT...** để nạp từ tệp.
   - Nhấn **Băm theo khóa kỳ & Nhập vào ds_cu_tri_hop_le**. Hệ thống băm `HMAC-SHA256` từng mã định danh theo `key_bau_cu` riêng của kỳ trước khi lưu.

### 3.3. Cử tri — `VOTER` (`ManHinhCuTri` — UC4A, UC4B, UC4C)
1. **Bước 1 — Xác thực danh tính & Nhận Token ẩn danh (UC4A):**
   - Chọn kỳ bầu cử đang `OPEN` từ danh sách thả xuống. Quan sát nhãn loại ID yêu cầu (`CCCD` / `MSSV`...).
   - Nhập mã định danh của bạn (ví dụ `079200001001`) và nhấn **1. Xác thực & Cấp Token ẩn danh**.
   - Nếu hợp lệ, `token_an_danh` (dạng `VG1.<id_bau_cu>.<nonce>.<sig>`) sẽ hiển thị và tự điền vào ô token.
2. **Bước 2 — Mã hóa & Nộp phiếu ẩn danh (UC4B):**
   - Chọn 01 ứng cử viên trong danh sách radio.
   - Nhấn **2. Mã hóa & Nộp phiếu ẩn danh**. Hệ thống mã hóa lựa chọn bằng `AES-256-GCM`, ghi `SHA-256(token)` vào `token_da_dung` và lưu phiếu tách danh tính vào `phieu_bau_ma_hoa`.
   - Lưu lại **Mã biên nhận (`hash_bien_nhan`)** hiển thị ở khung bên dưới.
3. **Bước 3 — Kiểm chứng biên nhận (UC4C):**
   - Dán `hash_bien_nhan` vào ô **Kiểm chứng biên nhận trong hòm phiếu công khai** và nhấn **Kiểm chứng biên nhận** để xác nhận phiếu đã nằm trong hòm phiếu.

### 3.4. Kiểm toán viên (`AUDITOR`) & Quản trị viên (`ADMIN`) (`ManHinhKiemPhieuKiemToan` — UC5A, UC5B)
1. **Tab Kết quả & Kiểm phiếu (UC5A):**
   - Chọn kỳ bầu cử đang `CLOSED` và nhấn **Kích hoạt Kiểm phiếu (CLOSED -> TALLIED)**.
   - Hệ thống đối chiếu `SHA-256(token_an_danh)` với `token_da_dung`, giải mã các phiếu hợp lệ, lưu vào `ket_qua_kiem_phieu` và vẽ **Biểu đồ tỷ lệ phiếu bầu** trực quan.
2. **Tab Nhật ký & Kiểm chứng Chuỗi Băm (UC5B):**
   - Nhấn **Tải nhật ký kiểm toán** để xem lịch sử sự kiện (`id_nhat_ky`, `loai_su_kien`, `hash_truoc`, `hash_hien_tai`).
   - Nhấn **Kiểm chứng Toàn vẹn Chuỗi Băm (UC5B)** để hệ thống tính lại `SHA-256` từ bản ghi Genesis (`000...0`) tới bản ghi cuối cùng.

---

## 4. Hướng dẫn Chạy Kiểm thử & Bộ Kịch bản Kiểm thử (Test Cases)

### 4.1. Chạy bộ kiểm thử tự động tích hợp (`UI.KiemThuHeThongVoteGuard`)
Sau khi biên dịch bằng `javac`, chạy lệnh:
```powershell
java -cp out UI.KiemThuHeThongVoteGuard
```
- **Kết quả đạt:** Chương trình kết thúc với exit code `0` và in ra dòng:
  `PASS ALL: Da kiem thu thanh cong toan bo 7 thu muc, UC1->UC5B, chong phat lai, Zero-FK va chuoi bam kiem toan!`
- Nếu có bất kỳ sai lệch nào, `AssertionError` sẽ chỉ rõ mã UC và nguyên nhân thất bại.

### 4.2. Bảng Danh sách Test Cases (Nghiệp vụ chuẩn & Bảo mật/Ngoại lệ)

| Mã TC | Tên kịch bản | Tiền điều kiện | Các bước thực hiện | Kết quả kỳ vọng (Mã phản hồi & Trạng thái DB) |
| :--- | :--- | :--- | :--- | :--- |
| **TC01** | Đăng ký tài khoản cử tri mới (UC1) | Email chưa tồn tại | Nhập họ tên, email hợp lệ, mật khẩu $\ge 8$ ký tự → nhấn Đăng ký | Mã `201`; `nguoi_dung` thêm dòng `vai_tro='VOTER'`, `tt_hoat_dong=TRUE`; `nhat_ky_kiem_toan` thêm `USER_REGISTERED` |
| **TC02** | Đăng nhập sai mật khẩu / tài khoản bị khóa (UC1) | Tài khoản tồn tại hoặc bị khóa | Nhập sai mật khẩu hoặc đăng nhập bằng tài khoản `tt_hoat_dong=FALSE` | Mã `401`; từ chối tạo phiên, thông báo lỗi rõ ràng |
| **TC03** | Admin tự khóa chính mình / Voter gọi API Admin (UC2) | Đã đăng nhập Admin / Voter | Admin chọn chính mình nhấn Khóa; Voter gọi `xuLyLayDanhSach` | Admin tự khóa: mã `409`; Voter gọi API Admin: mã `403` (Không đủ quyền) |
| **TC04** | Khóa tài khoản & Đổi vai trò hợp lệ (UC2) | Đã đăng nhập Admin, có $\ge 1$ Admin khác | Chọn Voter → đổi vai trò hoặc Khóa tài khoản | Mã `200`; `nguoi_dung` cập nhật; ghi `USER_ROLE_UPDATED` / `USER_STATUS_UPDATED` |
| **TC05** | Tạo kỳ, thêm UCV, nhập whitelist khử trùng & mở kỳ (UC3A/3B) | Đã đăng nhập Admin | Tạo kỳ → thêm 2 UCV → nhập `["SV1","SV2","SV1"]` → chuyển `OPEN` | Mã `201`/`200`; `sl_doc_vao=2, sl_them_moi=2` (khử trùng); kỳ chuyển `OPEN` |
| **TC06** | Xác thực ID ngoài danh sách hợp lệ (UC4A) | Kỳ đang `OPEN`, Voter đã đăng nhập | Nhập mã `SV9999999` không có trong `ds_cu_tri_hop_le` | Mã `403`; từ chối cấp token |
| **TC07** | Hai tài khoản dùng chung 1 CCCD/MSSV (UC4A) | Voter 1 đã xác thực `SV2026001` | Voter 3 nhập lại `SV2026001` trong cùng kỳ | Mã `409`; chặn bởi ràng buộc `uq_dk_bau_cu_hash_dt` |
| **TC08** | Nộp phiếu ẩn danh & Tra cứu biên nhận (UC4B/4C) | Voter có `token_an_danh` hợp lệ | Chọn UCV → nhấn Mã hóa & Nộp phiếu → tra cứu `hash_bien_nhan` | Mã `201` & `200`; `token_da_dung` lưu `hash_token`; `phieu_bau_ma_hoa` lưu phiếu (Zero-FK); `dang_ky_cu_tri` = `BALLOT_CAST` |
| **TC09** | Tấn công phát lại (Replay Attack) cùng token (UC4B) | Voter 1 đã nộp phiếu bằng `tok1` | Gửi lại yêu cầu nộp phiếu lần 2 với chính `tok1` | Mã `409`; bị chặn bởi khóa chính `token_da_dung` |
| **TC10** | Chặn chuyển thẳng sang `TALLIED` ở UC3A | Kỳ đang `OPEN` hoặc `CLOSED` | Admin gọi `xuLyChuyenTrangThai(..., "TALLIED")` qua UC3A | Mã `409`; từ chối, bắt buộc qua UC5A |
| **TC11** | Kiểm phiếu kỳ `CLOSED` & Kiểm chứng chuỗi băm (UC5A/5B) | Kỳ `CLOSED`, có 2 phiếu hợp lệ | Auditor nhấn Kiểm phiếu → nhấn Kiểm chứng chuỗi băm | Mã `200`; `ket_qua_kiem_phieu` đủ 2 phiếu, kỳ = `TALLIED`; chuỗi băm toàn vẹn (`chuoi_hop_le=true`) |
| **TC12** | Phát hiện chỉnh sửa trái phép `nhat_ky_kiem_toan` (UC5B) | Đã có chuỗi nhật ký | Sửa `loai_su_kien` tại bản ghi #1 → chạy `kiemChungChuoiNhatKy()` | `chuoi_hop_le=false`, chỉ rõ `id_nhat_ky_loi=1` |
