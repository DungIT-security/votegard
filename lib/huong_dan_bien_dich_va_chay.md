# Hướng dẫn Biên dịch & Chạy dự án VoteGuard (JDK 21)

## 1. Biên dịch toàn bộ mã nguồn (chạy tại thư mục gốc dự án)

### Windows PowerShell:
```powershell
New-Item -ItemType Directory -Path out -Force | Out-Null
$files = @()
foreach ($dir in @("database", "security", "account", "baucu", "UI")) {
    $files += (Get-ChildItem -Path $dir -Recurse -Filter "*.java" | ForEach-Object { $_.FullName })
}
javac -encoding UTF-8 -d out $files
```

## 2. Chạy kiểm thử tích hợp tự động (end-to-end UC1 -> UC5B)
```powershell
java -cp out UI.KiemThuHeThongVoteGuard
```

## 3. Khởi chạy Giao diện Java Swing (`UI.UngDungVoteGuard`)

### Chế độ A — Chạy ngay ở chế độ Demo Bộ nhớ (không cần MySQL Server):
```powershell
java -cp out UI.UngDungVoteGuard
```
Tài khoản mẫu có sẵn:
- **ADMIN**: `admin@voteguard.vn` / `Admin@123`
- **AUDITOR**: `auditor@voteguard.vn` / `Auditor@123`
- **VOTER 1**: `voter1@voteguard.vn` / `Voter@123` (CCCD hợp lệ: `079200001001`)
- **VOTER 2**: `voter2@voteguard.vn` / `Voter@123` (CCCD hợp lệ: `079200001002`)

### Chế độ B — Kết nối MySQL 8.0 thật:
1. Chạy `database/voteguard_tao_csdl.sql` và (tùy chọn) `database/voteguard_nhap_du_lieu_mau.sql` trên MySQL 8.0.
2. Đặt tệp `mysql-connector-j-8.x.x.jar` vào thư mục `lib/`.
3. Cấu hình biến môi trường (nếu khác mặc định):
```powershell
$env:VOTEGUARD_DB_URL = "jdbc:mysql://localhost:3306/votegard_java?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true"
$env:VOTEGUARD_DB_USER = "root"
$env:VOTEGUARD_DB_PASS = "mat_khau_cua_ban"
java -cp "out;lib/*" UI.UngDungVoteGuard
```
