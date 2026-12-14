# BÁO CÁO TỔNG QUAN KHOA HỌC VÀ KỊCH BẢN TRÌNH BÀY CHUYÊN ĐỀ: HỆ THỐNG VOTEGUARD

---

## 1. Đặt vấn đề và Động lực nghiên cứu

Trong các tổ chức giáo dục, đoàn thể và doanh nghiệp, nhu cầu tổ chức bầu cử hoặc lấy ý kiến tín nhiệm diễn ra thường xuyên. Phương thức bỏ phiếu giấy truyền thống tuy đảm bảo được tính riêng tư khi bỏ phiếu vào thùng kín nhưng lại bộc lộ nhiều hạn chế về chi phí in ấn, nhân lực tổ chức và thời gian kiểm đếm thủ công.

Để khắc phục nhược điểm này, nhiều đơn vị chuyển sang sử dụng các biểu mẫu khảo sát trực tuyến thông thường (như Google Forms hoặc biểu mẫu web nội bộ). Tuy nhiên, các công cụ này không đáp ứng được yêu cầu khắt khe của một cuộc bầu cử thực thụ do 4 lỗ hổng lớn:
1. **Gắn kết danh tính -- lá phiếu:** Hệ thống lưu trực tiếp tài khoản hoặc email người dùng cùng với lựa chọn của họ, khiến quản trị viên cơ sở dữ liệu có thể dễ dàng truy vấn xem ai đã bầu cho ai.
2. **Rò rỉ dữ liệu định danh cá nhân (PII):** Việc lưu trữ số CCCD hoặc mã số sinh viên dạng văn bản thuần làm tăng nguy cơ lộ lọt thông tin cá nhân.
3. **Nguy cơ bỏ phiếu lặp và tấn công gửi lại:** Nếu không kiểm soát chặt chẽ, một cá nhân có thể tạo nhiều tài khoản để bầu nhiều lần hoặc gửi lại gói tin bỏ phiếu cũ.
4. **Thiếu cơ chế chống sửa đổi dữ liệu:** Dữ liệu kết quả hoặc lịch sử thao tác trong cơ sở dữ liệu có thể bị can thiệp ngầm mà không để lại dấu vết.

Từ thực tiễn đó, nghiên cứu và xây dựng hệ thống **VoteGuard** nhằm giải quyết bài toán cốt lõi: *vừa xác minh chính xác tư cách cử tri hợp lệ (mỗi người chỉ được bầu một lần), vừa đảm bảo ẩn danh tuyệt đối cho lá phiếu và tính toàn vẹn có thể kiểm chứng cho toàn bộ quá trình bầu cử.*

---

## 2. Mục tiêu nghiên cứu và Mô hình phân tách vai trò

### 2.1. Mục tiêu nghiên cứu
Hệ thống VoteGuard hướng tới việc cân bằng hai mục tiêu tưởng chừng đối lập:
- **Tính xác thực và chống gian lận:** Chỉ những tài khoản thuộc danh sách cử tri hợp lệ của kỳ mới được cấp quyền bỏ phiếu đúng một lần duy nhất.
- **Tính ẩn danh và toàn vẹn kiểm toán:** Không thể liên kết ngược từ lá phiếu đã nộp về tài khoản hay CCCD/MSSV của cử tri, nhưng mọi sự kiện hệ thống đều được ghi nhận để kiểm chứng độc lập.

### 2.2. Mô hình phân tách vai trò (Separation of Duties)
Hệ thống áp dụng cơ chế kiểm soát truy cập dựa trên vai trò (RBAC) với 13 quyền chi tiết (`QuyenHeThong`) phân bổ cho 3 vai trò độc lập:
- **Quản trị viên (`ADMIN`):** Quản lý tài khoản người dùng, thiết lập cuộc bầu cử, nạp danh sách cử tri hợp lệ và điều hành đóng/mở kỳ. `ADMIN` không có quyền bỏ phiếu và không thể tự ý bỏ qua bước kiểm phiếu để công bố kết quả.
- **Cử tri (`VOTER`):** Xác thực mã định danh cá nhân theo kỳ, nhận token ẩn danh, mã hóa và nộp phiếu bầu, đồng thời tự tra cứu biên nhận của mình.
- **Kiểm toán viên (`AUDITOR`):** Giám sát độc lập, kích hoạt kiểm phiếu khi kỳ bầu cử đã đóng và thực thi công cụ kiểm chứng tính toàn vẹn của chuỗi nhật ký kiểm toán.

---

## 3. Mô hình quy trình nghiệp vụ 4 pha

Vòng đời của một cuộc bầu cử trong VoteGuard được kiểm soát chặt chẽ qua máy trạng thái 4 pha tuần tự:
1. **Pha 1 -- `CREATED` (Khởi tạo):** Quản trị viên tạo kỳ bầu cử (hệ thống tự sinh khóa bí mật riêng `key_bau_cu`), thêm tối thiểu 2 ứng cử viên và nạp danh sách cử tri hợp lệ.
2. **Pha 2 -- `OPEN` (Mở bỏ phiếu):** Hệ thống chỉ cho phép chuyển sang `OPEN` khi đã có ít nhất 2 ứng cử viên và ít nhất 1 cử tri hợp lệ. Trong pha này, cử tri xác thực định danh để nhận token ẩn danh và nộp phiếu mã hóa.
3. **Pha 3 -- `CLOSED` (Đóng hòm phiếu):** Quản trị viên đóng kỳ bầu cử khi hết thời hạn; hệ thống ngừng tiếp nhận mọi yêu cầu cấp token hoặc nộp phiếu mới.
4. **Pha 4 -- `TALLIED` (Kiểm phiếu & Công bố):** Trạng thái này chỉ được chuyển đổi duy nhất thông qua dịch vụ kiểm phiếu (`DichVuKiemPhieu`), sau khi đã đối chiếu token hợp lệ, giải mã lá phiếu và lưu kết quả vào bảng `ket_qua_kiem_phieu`.

---

## 4. Các giải pháp kỹ thuật và Cơ chế bảo mật cốt lõi

1. **Kiến trúc Zero Foreign Key:** Trong lược đồ MySQL 8.0 chuẩn 3NF, bảng lưu trữ lá phiếu (`phieu_bau_ma_hoa`) và bảng chống phát lại (`token_da_dung`) hoàn toàn **không có khóa ngoại** trỏ về bảng `nguoi_dung` hay `dang_ky_cu_tri`, đồng thời không chứa cột `id_nguoi_dung` hay `hash_danh_tinh`.
2. **Khóa riêng theo kỳ và Băm định danh HMAC-SHA256:** Mỗi cuộc bầu cử sở hữu một khóa bí mật `key_bau_cu` (256-bit) riêng biệt. Mã định danh (CCCD/MSSV) được băm bằng `HMAC-SHA256(key_bau_cu, ID)` trước khi lưu vào `ds_cu_tri_hop_le`. Cơ chế này vừa bảo vệ dữ liệu cá nhân (PII), vừa ngăn chặn việc liên kết chéo một cử tri qua nhiều kỳ bầu cử khác nhau.
3. **Token ẩn danh và Chống phát lại:** Khi xác thực thành công, hệ thống phát hành token dạng `VG1.<id_bau_cu>.<nonce>.<sig>` ký bằng HMAC theo khóa kỳ, và **không lưu** token này vào bảng `dang_ky_cu_tri`. Khi nộp phiếu, hệ thống băm `SHA-256(token)` và chèn vào khóa chính của bảng `token_da_dung` để ngăn chặn tuyệt đối tấn công gửi lại (replay attack).
4. **Mã hóa lá phiếu AES-256-GCM và Làm tròn mốc thời gian:** Nội dung lá phiếu được mã hóa xác thực bằng `AES/GCM/NoPadding` (khóa dẫn xuất riêng theo kỳ, tag 128-bit, AAD gắn `id_bau_cu`). Dấu thời gian nộp phiếu được làm tròn theo từng khối 15 phút (`t_khoi_tron`) nhằm phá vỡ khả năng suy đoán danh tính qua tương quan thời gian thực.
5. **Biên nhận công khai và Chuỗi băm kiểm toán (`nhat_ky_kiem_toan`):** Cử tri nhận mã `hash_bien_nhan` để tự kiểm chứng lá phiếu đã nằm trong hòm phiếu. Mọi sự kiện hệ thống được nối tiếp bằng chuỗi băm `hash_hien_tai = SHA-256(hash_truoc | loai_su_kien | hash_du_lieu | t_tao)` với độ chính xác microsecond UTC, cho phép phát hiện mọi hành vi sửa đổi trái phép trong cơ sở dữ liệu.

---

## 5. Kịch bản trình bày chuyên đề (Dành cho người nghe lần đầu)

| Phần / Slide | Nội dung trọng tâm trên Slide | Gợi ý diễn đạt cho người trình bày |
| :--- | :--- | :--- |
| **1. Đặt vấn đề** | Bỏ phiếu giấy bất tiện; Form online lộ danh tính & dễ bầu lặp. | Đặt câu hỏi mở: *"Nếu dùng Google Form để bầu cử, người quản trị có biết bạn chọn ai không?"* — Từ đó dẫn vào nhu cầu của VoteGuard. |
| **2. Ý tưởng cốt lõi** | Vừa xác thực đúng người, vừa ẩn danh tuyệt đối lá phiếu. | Ví von với quy trình bỏ phiếu giấy: tổ bầu cử kiểm tra CCCD và phát *tờ phiếu trắng không ghi tên* để bỏ vào thùng chung. |
| **3. Phân tách vai trò** | `ADMIN` (Tổ chức), `VOTER` (Bỏ phiếu), `AUDITOR` (Kiểm toán). | Nhấn mạnh nguyên tắc không một bên nào có thể tự mình thao túng toàn bộ quy trình bầu cử. |
| **4. Quy trình 4 pha** | `CREATED` $\rightarrow$ `OPEN` $\rightarrow$ `CLOSED` $\rightarrow$ `TALLIED`. | Giải thích điều kiện chuyển trạng thái và lý do không cho phép nhảy cóc sang `TALLIED`. |
| **5. Giải pháp Zero-FK & HMAC** | Tách rời `phieu_bau_ma_hoa` khỏi `nguoi_dung`; băm ID theo `key_bau_cu`. | Giải thích ngắn gọn: không có khóa ngoại nghĩa là không thể dùng lệnh `JOIN` để truy ngược danh tính người bầu. |
| **6. Token, AES-GCM & Chuỗi băm** | Token dùng 1 lần (`token_da_dung`), mã hóa AES-256-GCM, làm tròn 15 phút, chuỗi băm kiểm toán. | Trình bày cơ chế bảo vệ đa lớp từ lúc nhận token, nộp phiếu đến lúc kiểm chứng lịch sử. |
| **7. Demo & Thực nghiệm** | Chạy trực tiếp `UI.UngDungVoteGuard` và `UI.KiemThuHeThongVoteGuard` (`PASS ALL`). | Trình diễn luồng Admin tạo/mở kỳ $\rightarrow$ Voter bỏ phiếu & tra cứu biên nhận $\rightarrow$ Auditor kiểm phiếu & kiểm chứng chuỗi băm. |

---

## 6. Kết luận
Báo cáo đã trình bày toàn diện cơ sở khoa học, kiến trúc phần mềm 7 gói, thiết kế cơ sở dữ liệu chuẩn 3NF và các cơ chế bảo mật thực tế của hệ thống **VoteGuard**. Kết quả biên dịch trên JDK 21 và thực thi bộ kiểm thử tích hợp khẳng định hệ thống đáp ứng tốt yêu cầu về tính ẩn danh, chống gian lận và khả năng kiểm chứng độc lập.
