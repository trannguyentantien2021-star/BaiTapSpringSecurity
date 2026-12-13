# Spring Boot 4.1.1 + Spring Security 7 + MapStruct + Thymeleaf (3 Ví dụ)

Thư mục này chứa đầy đủ 3 project tương ứng với 3 ví dụ trong tài liệu hướng dẫn:

## 1. Cấu trúc thư mục
- `vidu1/` (`springboot1-8`, port `8080`):
  - Login bằng **email** với Spring Security 7 + Spring Boot 4.1.1 + MapStruct + Thymeleaf (layout bằng fragment `th:replace`, **không** dùng Layout Dialect).
  - Hiển thị thông tin user ở `fragments/header.html`.
  - Tài khoản mẫu:
    - Admin: `demo.admin@example.com` / `DemoAdmin26!Lab` (role `ADMIN`)
    - User: `demo.user@example.com` / `DemoUser26!Lab` (role `USER`)

- `vidu2/` (`springboot1-9`, port `8081`):
  - Custom Login đăng nhập bằng **username hoặc email** đều được (`CustomUserDetails` + `CustomUserDetailsService` + `DaoAuthenticationProvider`).
  - Thymeleaf Layout **có dùng Dialect** (`nz.net.ultraq.thymeleaf:thymeleaf-layout-dialect`).
  - Hiển thị `fullName`, `images`, `username`, `email`, `role` ở `fragments/header.html`.
  - Tài khoản mẫu:
    - User: `demo_user` hoặc `demo.user@example.com` / `DemoUser26!Lab` (`ROLE_USER`)
    - Admin: `demo_admin` hoặc `demo.admin@example.com` / `DemoAdmin26!Lab` (`ROLE_ADMIN`)

- `vidu3/` (`springboot-vidu3`, port `8088`):
  - Hệ thống đầy đủ với 4 bảng `Users`, `Roles` (`USER`, `ADMIN`), `OtpToken`, `Products` (1 User - N Product).
  - Đăng ký + xác nhận **OTP qua Gmail SMTP** (`/register`, `/verify-otp`, `/register/resend-otp`).
  - Quên mật khẩu + xác nhận **OTP qua Gmail SMTP** (`/forgot-password`, `/reset-password`).
  - Đăng nhập bằng username hoặc email + **lưu `UserDTO` vào `HttpSession`** (`CURRENT_USER`).
  - CRUD User (`/users`) + CRUD Product (`/products`) với phân quyền, tìm kiếm, phân trang, đếm số user và đếm số product của từng user.
  - Upload ảnh lên **Cloudinary** (nếu chưa điền key thật trong `.env` sẽ tự fallback lưu vào `uploads/` để test local không bị lỗi).
  - MapStruct chuyển đổi 2 chiều DTO <-> Entity (`UserMapper`, `ProductMapper`).
  - Tài khoản mẫu:
    - Admin: `demo_admin` hoặc `demo.admin@example.com` / `DemoAdmin26!Lab`
    - User: `demo_user` hoặc `demo.user@example.com` / `DemoUser26!Lab`

## 2. Cách chạy nhanh

### Chạy với H2 (không cần SQL Server)
Tại thư mục từng ví dụ (`vidu1`, `vidu2`, `vidu3`):
```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2"
```
H2 Console có thể truy cập tại `/h2-console`.

### Chạy với SQL Server
1. Tạo database tương ứng (`webst4` cho `vidu1`, `webst9` cho `vidu2`, `webst3` cho `vidu3`).
2. Sao chép `.env.example` thành `.env` trong từng project (giữ `.env` cục bộ ngoài Git) và cập nhật thông số kết nối SQL Server, Gmail SMTP, Cloudinary, `ADMIN_EMAIL`, `ADMIN_PASSWORD`.
3. Chạy:
```powershell
.\mvnw.cmd spring-boot:run
```

### Cập nhật tài khoản demo nếu SQL Server đã có dữ liệu cũ
Nếu database SQL Server đã seed dữ liệu cũ, không xóa bảng để tránh mất ID hoặc liên kết khóa ngoại (như `Products.user_id` trong `vidu3`). Hãy kiểm tra trùng `username` / `email` trước, sau đó cập nhật đúng các bản ghi cũ (giữ nguyên `id`) và cập nhật mật khẩu đã băm bằng `BCryptPasswordEncoder` (hoặc tạo hash BCrypt từ ứng dụng):
```sql
-- 1. Kiểm tra trùng username/email trước khi cập nhật
SELECT id, username, email FROM users
WHERE email IN ('demo.admin@example.com', 'demo.user@example.com')
   OR username IN ('demo_admin', 'demo_user');

-- 2. Cập nhật bản ghi cũ (ví dụ với vidu2/vidu3; vidu1 không có cột username)
-- Thay <BCRYPT_ADMIN_HASH> và <BCRYPT_USER_HASH> bằng chuỗi BCrypt encode của DemoAdmin26!Lab và DemoUser26!Lab
UPDATE users
SET username = 'demo_admin', email = 'demo.admin@example.com', full_name = N'Demo Admin', password = '<BCRYPT_ADMIN_HASH>'
WHERE email IN ('thanhkhuong@gmail.com', 'admin.thanhkhuong@gmail.com') OR username = 'adminkhuong';

UPDATE users
SET username = 'demo_user', email = 'demo.user@example.com', full_name = N'Demo User', password = '<BCRYPT_USER_HASH>'
WHERE email IN ('user.thanhkhuong@gmail.com', 'thanhkhuong@gmail.com') OR username = 'thanhkhuong';
```

## 3. Chạy kiểm thử (Unit + MockMvc)
```powershell
.\mvnw.cmd test
```
