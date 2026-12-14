# Đánh giá, Sắp xếp & Chia tách lại Use Case (UC) — VoteGuard

## 1. Phát hiện chồng lấn & thiếu sót ở cấu trúc cũ
1. **Thiếu mã nguồn UC4 (`UC4_cap token/bo phieu.docx` bị rỗng 0 byte) và thiếu lớp mật mã (`ElectionCryptoService`)**: Chưa có phần xử lý xác thực ID theo khóa kỳ, cấp token ẩn danh tách danh tính, mã hóa phiếu AES-GCM và chống phát lại trên `token_da_dung`.
2. **Trùng lặp logic kiểm tra quyền & ghi nhật ký kiểm toán**: Ba lớp dịch vụ ở UC2, UC3, UC5 tự viết lại hàm `kiemTraQuyen`, `ghiNhatKyKiemToan` và `sha256Hex`.
3. **Lỗi sai lệch độ chính xác thời gian & đối chiếu hash token**:
   - `Instant.now()` có độ chính xác nanosecond trong khi MySQL `DATETIME(6)` chỉ lưu microsecond → cần chuẩn hóa `.truncatedTo(ChronoUnit.MICROS)` + UTC.
   - Ở UC5 cũ, `tap_token_hop_le` đọc `hash_token` (SHA-256) nhưng lại so khớp trực tiếp với `phieu.token_an_danh()` (chưa băm) → sửa bằng `dv_mat_ma.sha256Hex(phieu.token_an_danh())`.
4. **Chồng lấn vòng đời giữa UC3 và UC5**: UC3 cũ cho phép `capNhatTrangThaiBauCu` chuyển thẳng từ `CLOSED` sang `TALLIED`, có nguy cơ bỏ qua bước giải mã/kiểm phiếu ở UC5. Đã tách rõ: UC3 chỉ quản lý `CREATED -> OPEN -> CLOSED`, còn `CLOSED -> TALLIED` thuộc độc quyền của UC5A (`DichVuKiemPhieu`).
5. **Gộp trách nhiệm tại UC3 và UC5**:
   - UC3 vừa thiết lập kỳ bầu cử/ứng cử viên vừa xử lý nạp danh sách cử tri hợp lệ từ File/API cơ quan → tách thành **UC3A (`DichVuQuanLyBauCu`)** và **UC3B (`DichVuDanhSachHopLe`)**.
   - UC5 vừa thực hiện kiểm phiếu vừa kiểm chứng chuỗi băm kiểm toán → tách thành **UC5A (`DichVuKiemPhieu`)** và **UC5B (`DichVuKiemToan`)**.
   - UC4 bổ sung rõ **UC4C (`traCuuBienNhan`)** để cử tri kiểm chứng `hash_bien_nhan` trong hòm phiếu công khai.

---

## 2. Bảng Sắp xếp / Chia lại các Use Case (Chuẩn hóa theo 7 thư mục)

| Mã UC | Tên Use Case chuẩn hóa | Vai trò thực hiện | Thư mục & Lớp nghiệp vụ / Điều khiển | Bảng CSDL liên quan | Lý do giữ / tách / gộp |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **UC1** | Đăng ký & Đăng nhập tài khoản | Khách, Voter, Admin, Auditor | `\account`: `DichVuXacThuc`, `DieuKhienXacThuc`, `ThongTinTaiKhoan` | `nguoi_dung`, `nhat_ky_kiem_toan` | **Giữ & Chuẩn hóa**: Tách rạch ròi xác thực tài khoản (email + PBKDF2) với định danh CCCD theo kỳ. |
| **UC2** | Quản trị người dùng & Phân quyền RBAC | ADMIN | `\account`: `DichVuQuanTriNguoiDung`, `DieuKhienQuanTriNguoiDung`, `QuyenHeThong`, `BoPhanQuyenVaiTro`, `BoKiemTraQuyen` | `nguoi_dung`, `nhat_ky_kiem_toan` | **Tách/Chuẩn hóa**: Gom toàn bộ RBAC vào `\account` dùng chung cho mọi UC; giữ quy tắc chống tự khóa / khóa Admin cuối cùng. |
| **UC3A** | Quản lý cuộc bầu cử & Ứng cử viên | ADMIN | `\baucu`: `DichVuQuanLyBauCu`, `DieuKhienQuanLyBauCu`, `DuLieuBauCu` | `cuoc_bau_cu`, `ung_cu_vien`, `nhat_ky_kiem_toan` | **Tách từ UC3**: Tách riêng thiết lập kỳ (tự sinh `key_bau_cu`), quản lý ứng cử viên và vòng đời `CREATED -> OPEN -> CLOSED`. |
| **UC3B** | Nhập & Đồng bộ Danh sách Cử tri Hợp lệ | ADMIN | `\baucu`: `DichVuDanhSachHopLe`, `DieuKhienDanhSachHopLe` | `ds_cu_tri_hop_le`, `cuoc_bau_cu`, `nhat_ky_kiem_toan` | **Tách từ UC3**: Tách riêng nghiệp vụ đọc File CSV/TXT hoặc API cơ quan và băm `HMAC-SHA256` theo khóa kỳ để hỗ trợ mở rộng tích hợp cơ quan ngoài. |
| **UC4A** | Xác thực CCCD/ID & Cấp Token ẩn danh | VOTER | `\baucu`: `DichVuBoPhieuAnDanh.xacThucVaCapTokenAnDanh`, `DieuKhienBoPhieuAnDanh` | `cuoc_bau_cu`, `ds_cu_tri_hop_le`, `dang_ky_cu_tri`, `nhat_ky_kiem_toan` | **Bổ sung hoàn chỉnh**: Xác thực ID theo kỳ `OPEN`, chống 1 ID dùng cho 2 tài khoản, cấp token không gắn PII và không lưu token vào `dang_ky_cu_tri`. |
| **UC4B** | Mã hóa & Nộp phiếu bầu ẩn danh (Chống phát lại) | VOTER | `\baucu`: `DichVuBoPhieuAnDanh.nopPhieuBauAnDanh`, `maHoaVaNopPhieu` | `token_da_dung`, `phieu_bau_ma_hoa`, `dang_ky_cu_tri`, `nhat_ky_kiem_toan` | **Bổ sung hoàn chỉnh**: Kiểm tra chữ ký token, khóa phát lại vào `token_da_dung`, lưu phiếu AES-256-GCM vào `phieu_bau_ma_hoa` (Zero-FK, làm tròn 15 phút). |
| **UC4C** | Tra cứu & Kiểm chứng Biên nhận phiếu bầu | VOTER, AUDITOR, ADMIN | `\baucu`: `DichVuBoPhieuAnDanh.traCuuBienNhan`, `DieuKhienBoPhieuAnDanh` | `phieu_bau_ma_hoa` | **Tách bổ sung**: Cho phép cử tri đối chiếu `hash_bien_nhan` xác nhận lá phiếu đã vào hòm phiếu công khai. |
| **UC5A** | Kiểm phiếu & Công bố Kết quả | AUDITOR, ADMIN | `\baucu`: `DichVuKiemPhieu`, `DieuKhienKiemPhieu`, `BoGiaiMaPhieuBauCu`, `BoGiaiMaPhieuMacDinh` | `cuoc_bau_cu`, `ung_cu_vien`, `phieu_bau_ma_hoa`, `token_da_dung`, `ket_qua_kiem_phieu`, `nhat_ky_kiem_toan` | **Tách từ UC5**: Thực hiện duy nhất khi kỳ `CLOSED`, đối chiếu `SHA-256(token_an_danh)`, giải mã, tổng hợp `ket_qua_kiem_phieu` và chuyển sang `TALLIED`. |
| **UC5B** | Tra cứu Nhật ký & Kiểm chứng Chuỗi băm | AUDITOR, ADMIN | `\baucu`: `DichVuKiemToan`, `DieuKhienKiemToan` + `\security`: `BoGhiNhatKyKiemToan` | `nhat_ky_kiem_toan` | **Tách từ UC5**: Tách riêng nghiệp vụ kiểm toán độc lập và xác minh toàn vẹn chuỗi băm từ bản ghi Genesis (`0...0`). |
