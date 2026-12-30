# Hồng Trà Gia Gia - giai đoạn 1

## Cài đặt
1. Cài JDK 17, Maven, SQL Server và SSMS. Bật TCP/IP cổng 1433 và đăng nhập SQL (tài khoản sa).
2. Mở `database/database.sql` trong SSMS, chạy một lần.
3. Đặt mật khẩu: PowerShell `$env:DB_PASSWORD="mat_khau"`
4. Chạy `mvn spring-boot:run`, mở http://localhost:8080

## Kiến trúc
```mermaid
flowchart LR
  B[Trình duyệt] --> C[Controller] --> R[Repository JPA] --> D[(SQL Server)]
  C --> T[Thymeleaf] --> B
```

## Sơ đồ chức năng xem, tìm món
```mermaid
flowchart TD
  A[Mở trang /] --> B[Chọn danh mục / nhập tên] --> C[MenuController.menu] --> D[ProductRepository.search] --> E{Có món?}
  E -->|Có| F[Hiển thị danh sách]
  E -->|Không| G[Hiển thị gợi ý tìm lại]
```

## Giai đoạn 2: JWT, giỏ hàng, đặt hàng, WebSocket
Đặt thêm biến môi trường trước khi chạy (PowerShell):
`$env:JWT_SECRET="chuoi_ngau_nhien_it_nhat_32_ky_tu"` và `$env:SEED_PASSWORD="mat_khau_admin"`

Tài khoản tạo sẵn: admin@giagia.vn, staff1@giagia.vn (mật khẩu là SEED_PASSWORD).

```mermaid
flowchart TD
  A[Chọn món, size, topping] --> B[Giỏ hàng] --> C[Chọn chi nhánh, đặt hàng] --> D[(orders)]
  D --> E[WebSocket báo nhân viên] --> F[Cập nhật trạng thái] --> G[WebSocket báo khách]
```

## Giai đoạn 3: quản trị, doanh thu, ảnh
Để upload ảnh, đặt `$env:CLOUDINARY_URL="cloudinary://API_KEY:API_SECRET@CLOUD_NAME"` (lấy trong Cloudinary Console).
- ADMIN: /admin, /branch, /report
- MANAGER: /branch, /report (chỉ chi nhánh của mình). Tạo tài khoản này tại /admin.
