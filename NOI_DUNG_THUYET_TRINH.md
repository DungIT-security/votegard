# Kịch bản & Nội dung Thuyết trình — Dự án VoteGuard

Tài liệu được thiết kế theo cấu trúc **11 Slide thuyết trình**, viết cho người nghe lần đầu chưa biết gì về dự án (giảng viên, hội đồng chấm). Mỗi phần gồm **(a) Nội dung hiển thị trên Slide** và **(b) Lời dẫn thuyết trình chi tiết (Speaker Notes)**, kèm mục **Hỏi & Đáp (Q&A)** ở cuối.

---

## Slide 1: Trang bìa
### (a) Nội dung Slide
- **Tiêu đề:** **VOTEGUARD** — Hệ thống Bỏ phiếu Điện tử Ẩn danh
- **Phụ đề:** Vừa biết chắc bạn được quyền bầu, vừa không ai biết bạn bầu cho ai
- **Công nghệ:** Java SE 21 | Java Swing | MySQL 8.0 (InnoDB, 3NF) | JDBC

### (b) Lời dẫn thuyết trình (Speaker Notes)
> "Kính thưa thầy/cô và hội đồng. Hôm nay nhóm em xin trình bày dự án **VoteGuard** — một hệ thống bỏ phiếu điện tử ẩn danh được xây dựng bằng Java 21, giao diện Java Swing và cơ sở dữ liệu MySQL 8.0. Mục tiêu cốt lõi của hệ thống gói gọn trong một câu: *làm sao để hệ thống biết chắc chắn bạn là cử tri hợp lệ và chỉ được bầu một lần, nhưng ngay cả người quản trị cơ sở dữ liệu cũng không thể biết bạn đã bầu cho ai*."

---

## Slide 2: Đặt vấn đề — Tại sao cần VoteGuard?
### (a) Nội dung Slide
- **Bỏ phiếu giấy truyền thống:** Tốn chi phí in ấn, mất thời gian kiểm đếm thủ công, dễ sai sót.
- **Form khảo sát online thông thường (Google Forms, form nội bộ):**
  - Gắn trực tiếp tài khoản/email với lựa chọn → **Lộ bí mật lá phiếu**.
  - Dễ bị **bầu lặp** hoặc **sửa kết quả ngầm** trong CSDL.

### (b) Lời dẫn thuyết trình (Speaker Notes)
> "Khi tổ chức bầu cử Ban Chấp hành hay lấy ý kiến tín nhiệm, nếu dùng phiếu giấy truyền thống thì khâu phát phiếu và kiểm đếm rất tốn công sức. Còn nếu dùng các công cụ khảo sát online như Google Forms hay web thông thường, hệ thống sẽ lưu kiểu `Nguyễn Văn A đã chọn Ứng cử viên X`. Như vậy người quản trị chỉ cần mở bảng dữ liệu là biết ngay ai bầu cho ai — mất hoàn toàn tính bỏ phiếu kín. Ngược lại, nếu cho bầu tự do không cần đăng nhập thì ai cũng có thể vào bầu 10 lần. **VoteGuard** ra đời để giải quyết đúng bài toán hóc búa này."

---

## Slide 3: VoteGuard là gì & Mục tiêu cốt lõi
### (a) Nội dung Slide
- **Định nghĩa:** Nền tảng bỏ phiếu điện tử ẩn danh, minh bạch và có thể kiểm chứng.
- **2 mục tiêu song hành:**
  1. **Đúng người -- Đúng quyền:** Chỉ cử tri trong danh sách hợp lệ mới được bầu, mỗi người đúng 1 phiếu.
  2. **Ẩn danh tuyệt đối -- Toàn vẹn kiểm toán:** Tách rời danh tính khỏi lá phiếu, nhưng mọi thao tác đều có dấu vết chống sửa đổi.

### (b) Lời dẫn thuyết trình (Speaker Notes)
> "Hãy tưởng tượng ngoài đời thực: bạn đến điểm bỏ phiếu, đưa CCCD cho tổ bầu cử kiểm tra xem bạn có tên trong danh sách không. Sau khi xác nhận, họ gạch tên bạn và phát cho bạn một **lá phiếu trắng không ghi tên**. Bạn vào buồng kín đánh dấu rồi bỏ vào thùng phiếu chung. Từ lúc phiếu rơi vào thùng, không ai biết lá phiếu nào là của bạn. VoteGuard mô phỏng chính xác quy trình đó trên môi trường số bằng mật mã học và thiết kế cơ sở dữ liệu."

---

## Slide 4: Các vai trò trong hệ thống (Phân tách quyền hạn)
### (a) Nội dung Slide
- **`ADMIN` (Quản trị viên):** Quản lý tài khoản, tạo kỳ bầu cử, nhập danh sách cử tri hợp lệ, đóng/mở kỳ. *(Không thể tự ý sửa phiếu hay bỏ phiếu thay)*
- **`VOTER` (Cử tri):** Xác thực CCCD/MSSV, nhận token ẩn danh, bỏ phiếu kín và tra cứu biên nhận.
- **`AUDITOR` (Kiểm toán viên):** Kiểm phiếu khi kỳ đã đóng, giám sát nhật ký và kiểm chứng chuỗi băm.

### (b) Lời dẫn thuyết trình (Speaker Notes)
> "Để không một cá nhân nào có thể tự ý thao túng cuộc bầu cử, VoteGuard chia hệ thống thành 3 vai trò độc lập với 13 quyền chi tiết. **Admin** lo khâu tổ chức và nạp danh sách cử tri; **Cử tri** chỉ thực hiện quyền bỏ phiếu của mình; còn **Auditor** đóng vai trò giám sát độc lập, kiểm phiếu khi hòm phiếu đã đóng và kiểm tra xem lịch sử hệ thống có bị ai can thiệp hay không."

---

## Slide 5: Quy trình 4 giai đoạn của một kỳ bầu cử
### (a) Nội dung Slide
1. **`CREATED` (Chuẩn bị):** Admin tạo kỳ, thêm $\ge 2$ ứng cử viên, nhập danh sách cử tri hợp lệ.
2. **`OPEN` (Bỏ phiếu):** Cử tri xác thực ID → nhận `token_an_danh` → mã hóa & nộp phiếu.
3. **`CLOSED` (Đóng hòm):** Ngừng tiếp nhận phiếu mới.
4. **`TALLIED` (Kiểm phiếu & Công bố):** Auditor giải mã, tổng hợp kết quả và kiểm chứng chuỗi băm.

### (b) Lời dẫn thuyết trình (Speaker Notes)
> "Một kỳ bầu cử trên VoteGuard đi qua 4 trạng thái nghiêm ngặt: `CREATED` $\rightarrow$ `OPEN` $\rightarrow$ `CLOSED` $\rightarrow$ `TALLIED`. Hệ thống không cho phép mở kỳ nếu chưa có ít nhất 2 ứng cử viên và danh sách cử tri hợp lệ; đồng thời không cho phép Admin nhảy cóc từ `OPEN` sang `TALLIED` mà bắt buộc phải đóng kỳ rồi đi qua quy trình kiểm phiếu của Auditor."

---

## Slide 6: Điểm sáng Bảo mật 1 — Kiến trúc Zero Foreign Key & Khóa riêng từng kỳ
### (a) Nội dung Slide
- **Zero Foreign Key:** Bảng `phieu_bau_ma_hoa` **không có khóa ngoại** trỏ về `nguoi_dung` hay `dang_ky_cu_tri`, không lưu `id_nguoi_dung` hay CCCD.
- **Khóa riêng từng kỳ (`key_bau_cu`):** Mỗi kỳ sinh khóa 256-bit riêng; CCCD/MSSV được băm bằng `HMAC-SHA256(key_bau_cu, ID)`.
- **Lợi ích:** Không lộ PII; cùng 1 CCCD ở kỳ A và kỳ B cho ra 2 mã băm hoàn toàn khác nhau → **chống liên kết chéo**.

### (b) Lời dẫn thuyết trình (Speaker Notes)
> "Đây là điểm quan trọng nhất về thiết kế dữ liệu của nhóm em. Trong MySQL, bảng lưu phiếu bầu `phieu_bau_ma_hoa` được thiết kế theo nguyên tắc **Zero Foreign Key**: nó hoàn toàn không có cột `id_nguoi_dung` hay `CCCD`. Ngoài ra, hệ thống không bao giờ lưu CCCD gốc vào CSDL. Khi Admin nạp danh sách cử tri, hệ thống dùng khóa bí mật riêng của kỳ đó để băm `HMAC-SHA256`. Nhờ vậy, kể cả khi kẻ xấu đánh cắp được toàn bộ bảng dữ liệu, họ cũng không thể biết được CCCD gốc là gì và không thể theo dõi một người qua nhiều kỳ bầu cử khác nhau."

---

## Slide 7: Điểm sáng Bảo mật 2 — Token ẩn danh, Mã hóa AES-GCM & Chống phát lại
### (a) Nội dung Slide
- **Token ẩn danh (`VG1.<id_bau_cu>.<nonce>.<sig>`):** Ký bằng HMAC theo kỳ, **không lưu** vào bảng `dang_ky_cu_tri`.
- **Chống phát lại (`token_da_dung`):** Lưu `SHA-256(token)` làm khóa chính — mỗi token chỉ dùng được **đúng 1 lần**.
- **Mã hóa lá phiếu:** Dùng **AES-256-GCM** gắn AAD theo kỳ.
- **Chống suy đoán theo giờ:** Mốc thời gian nộp phiếu được làm tròn theo **khung 15 phút (`t_khoi_tron`)**.

### (b) Lời dẫn thuyết trình (Speaker Notes)
> "Khi cử tri xác thực CCCD thành công, hệ thống phát cho họ một `token_an_danh` giống như tờ phiếu trắng có đóng dấu. Đặc biệt, hệ thống không lưu token này cạnh tên người dùng trong bảng đăng ký. Khi cử tri chọn ứng cử viên và bấm nộp phiếu, lựa chọn được mã hóa bằng thuật toán **AES-256-GCM**, đồng thời mã băm của token được ghi vào bảng `token_da_dung` để chặn đứng việc gửi lại phiếu nhiều lần. Thêm vào đó, dấu thời gian được làm tròn theo từng khối 15 phút để tránh việc kẻ xấu đối chiếu giờ đăng nhập của cử tri với giờ xuất hiện lá phiếu."

---

## Slide 8: Điểm sáng Bảo mật 3 — Biên nhận công khai & Chuỗi băm Kiểm toán
### (a) Nội dung Slide
- **Biên nhận (`hash_bien_nhan`):** Cử tri nhận mã SHA-256 sau khi bỏ phiếu và có thể tự tra cứu kiểm chứng phiếu đã vào hòm.
- **Nhật ký chuỗi băm (`nhat_ky_kiem_toan`):**
  - Mỗi sự kiện nối tiếp bản ghi trước: `hash_hien_tai = SHA-256(hash_truoc | loai_su_kien | hash_du_lieu | t_tao)`.
  - Bất kỳ chỉnh sửa ngầm nào trong MySQL đều làm **đứt gãy chuỗi băm** và bị phát hiện ngay.

### (b) Lời dẫn thuyết trình (Speaker Notes)
> "Sau khi bỏ phiếu xong, cử tri nhận được một mã biên nhận `hash_bien_nhan` để tự kiểm tra trên hệ thống rằng lá phiếu của mình thực sự nằm trong hòm phiếu mà không hề lộ mình chọn ai. Đồng thời, mọi sự kiện quan trọng từ tạo kỳ, nhập danh sách, cấp token đến kiểm phiếu đều được móc nối với nhau thành một chuỗi băm SHA-256 tương tự cơ chế blockchain. Nếu có ai đó sửa lén dù chỉ 1 ký tự trong bảng nhật ký của MySQL, công cụ kiểm chứng của Auditor sẽ chỉ ra chính xác dòng bị sửa."

---

## Slide 9: Kiến trúc phần mềm (7 gói) & Cơ sở dữ liệu (9 bảng 3NF)
### (a) Nội dung Slide
- **7 thư mục chuẩn hóa:** `\database`, `\security`, `\account`, `\baucu`, `\UI`, `\lib`, `\function`.
- **9 bảng MySQL 8.0 (3NF):** `nguoi_dung`, `cuoc_bau_cu`, `ung_cu_vien`, `ds_cu_tri_hop_le`, `dang_ky_cu_tri`, `phieu_bau_ma_hoa`, `token_da_dung`, `ket_qua_kiem_phieu`, `nhat_ky_kiem_toan`.
- **An toàn giao dịch:** Dùng `PreparedStatement` chống SQL Injection và khóa hàng `FOR UPDATE` chống tranh chấp đồng thời.

### (b) Lời dẫn thuyết trình (Speaker Notes)
> "Về mặt kỹ thuật, toàn bộ mã nguồn được tổ chức gọn gàng thành 7 thư mục: tầng dữ liệu `\database` dùng JDBC thuần với `PreparedStatement` và khóa hàng `FOR UPDATE`; tầng `\security` đảm nhiệm mật mã; tầng `\account` quản lý tài khoản và phân quyền; tầng `\baucu` xử lý nghiệp vụ bầu cử và kiểm phiếu; tầng `\UI` là giao diện Java Swing; cùng hai thư mục tài liệu `\lib` và `\function`. Hệ thống hỗ trợ chạy trực tiếp trên MySQL 8.0 hoặc chế độ Demo bộ nhớ cục bộ."

---

## Slide 10: Kịch bản Demo trực tiếp trên ứng dụng Java Swing
### (a) Nội dung Slide
1. **Đăng nhập `ADMIN` (`admin@voteguard.vn`):** Xem danh sách người dùng, xem kỳ bầu cử #1 đang `OPEN`, thử nhập thêm cử tri từ file CSV.
2. **Đăng nhập `VOTER` (`voter1@voteguard.vn`):** Nhập CCCD `079200001001` → nhận token → bỏ phiếu ẩn danh → nhận & tra cứu `hash_bien_nhan`.
3. **Thử gian lận:** Nhập CCCD sai (`403`) hoặc dùng lại token cũ (`409` chặn phát lại).
4. **Đăng nhập `ADMIN`/`AUDITOR`:** Đóng kỳ (`CLOSED`) → Kiểm phiếu (`TALLIED`) xem biểu đồ → Kiểm chứng chuỗi băm toàn vẹn.

### (b) Lời dẫn thuyết trình (Speaker Notes)
> "Sau đây em xin phép demo trực tiếp trên giao diện Java Swing. Đầu tiên, ở vai trò Admin, hệ thống cho phép quản lý người dùng và nạp danh sách cử tri từ file CSV. Tiếp theo, chuyển sang vai trò Cử tri, em nhập CCCD hợp lệ để nhận token ẩn danh, chọn ứng cử viên và nộp phiếu; hệ thống trả về mã biên nhận để tự tra cứu. Nếu em thử nộp lại lần thứ 2 bằng token đó, hệ thống lập tức chặn. Cuối cùng, Admin đóng kỳ và Auditor kích hoạt kiểm phiếu, kết quả được vẽ thành biểu đồ trực quan và chuỗi băm kiểm toán xác nhận toàn vẹn 100%."

---

## Slide 11: Kết quả đạt được, Hạn chế & Hướng phát triển
### (a) Nội dung Slide
- **Kết quả:** Hoàn thiện 78 tệp Java, kịch bản SQL 3NF, giao diện Swing đầy đủ và bộ kiểm thử tự động `KiemThuHeThongVoteGuard` đạt `PASS ALL`.
- **Hạn chế:** Khóa `key_bau_cu` hiện lưu trên CSDL nội bộ.
- **Hướng phát triển:** Bọc khóa bằng Master Key/HSM, triển khai phân mảnh khóa Shamir ($k/n$) cho từng kiểm toán viên giữ độc lập và mở rộng API Web/Mobile.

### (b) Lời dẫn thuyết trình (Speaker Notes)
> "Tóm lại, dự án VoteGuard đã hoàn thiện đầy đủ từ thiết kế CSDL, tầng mật mã, tầng nghiệp vụ đến giao diện Java Swing và vượt qua toàn bộ kịch bản kiểm thử tự động. Trong tương lai, nhóm hướng tới việc tách khóa giải mã theo ngưỡng Shamir cho nhiều kiểm toán viên cùng nắm giữ và mở rộng thêm giao diện Web. Em xin cảm ơn thầy/cô và hội đồng đã lắng nghe!"

---

## Phần phụ lục: Câu hỏi Phản biện (Q&A) Dự kiến từ Hội đồng

1. **Hỏi: Nếu Admin nắm quyền truy cập trực tiếp vào MySQL, Admin có biết được Voter 1 bầu cho ai không?**
   - **Đáp:** Không. Bảng `phieu_bau_ma_hoa` không có cột `id_nguoi_dung`, không có `CCCD`, không có khóa ngoại về `dang_ky_cu_tri`. `token_an_danh` cũng không được lưu trong `dang_ky_cu_tri`, đồng thời dấu thời gian được làm tròn theo khung 15 phút nên không thể đối chiếu chéo.

2. **Hỏi: Làm sao ngăn một người tạo 2 tài khoản email khác nhau rồi dùng cùng 1 CCCD để bầu 2 lần?**
   - **Đáp:** Bảng `dang_ky_cu_tri` có ràng buộc `UNIQUE (id_bau_cu, hash_danh_tinh)`. Khi tài khoản thứ hai nhập cùng CCCD đó trong cùng kỳ, `hash_danh_tinh` tạo ra giống hệt nhau nên hệ thống khóa hàng và chặn ngay với lỗi `409 Conflict`.

3. **Hỏi: Nếu cử tri bị mất kết nối sau khi nhận token nhưng chưa kịp bỏ phiếu thì sao?**
   - **Đáp:** Trạng thái trong `dang_ky_cu_tri` đang là `TOKEN_ISSUED` và `token_da_dung` chưa ghi nhận `hash_token`. Cử tri vẫn có thể dán lại `token_an_danh` đã nhận để tiếp tục bỏ phiếu khi kết nối lại.

4. **Hỏi: Tại sao lại dùng `HMAC-SHA256` theo `key_bau_cu` riêng cho từng kỳ mà không dùng `SHA-256(CCCD)` cố định?**
   - **Đáp:** Nếu dùng `SHA-256(CCCD)` cố định, cùng một người tham gia kỳ bầu cử năm 2025 và năm 2026 sẽ có cùng một mã hash, dễ bị đối chiếu chéo hoặc tấn công từ điển (vì không gian số CCCD có quy luật). Dùng `HMAC-SHA256` với `key_bau_cu` ngẫu nhiên 256-bit riêng mỗi kỳ giúp mỗi kỳ sinh ra một mã băm hoàn toàn độc lập.

5. **Hỏi: Hệ thống chống tấn công gửi lại (Replay Attack) như thế nào?**
   - **Đáp:** Khi nộp phiếu, hệ thống tính `hash_token = SHA-256(token_an_danh)` và chèn vào bảng `token_da_dung` (với `hash_token` là `PRIMARY KEY`) trước khi lưu phiếu. Nếu kẻ xấu gửi lại token đó lần thứ hai, CSDL từ chối ngay lập tức do vi phạm khóa chính.

6. **Hỏi: Làm sao chứng minh nhật ký kiểm toán không bị ai sửa xóa trong CSDL?**
   - **Đáp:** Mỗi bản ghi trong `nhat_ky_kiem_toan` chứa `hash_truoc` (trỏ tới `hash_hien_tai` của bản ghi liền trước) và `hash_hien_tai = SHA-256(hash_truoc | loai_su_kien | hash_du_lieu | t_tao)`. Khi Auditor chạy `kiemChungChuoiNhatKy()`, hệ thống tính lại từ bản ghi Genesis (`0...0`) và phát hiện ngay bất kỳ bản ghi nào bị sửa đổi.

7. **Hỏi: Hệ thống xử lý thế nào nếu 2 người cùng thao tác ghi nhật ký kiểm toán hoặc nhận token cùng một lúc?**
   - **Đáp:** Hệ thống bọc toàn bộ thao tác trong giao dịch ACID (`BoQuanLyGiaoDichJdbc`) và sử dụng khóa hàng bi quan `SELECT ... FOR UPDATE` trên bản ghi cuộc bầu cử, bản ghi đăng ký cử tri và bản ghi cuối cùng của `nhat_ky_kiem_toan` để tuần tự hóa an toàn.
