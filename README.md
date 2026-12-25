# Credit Scoring – Backend

Backend của Hệ thống chấm điểm tín dụng khách hàng cá nhân, gồm 5 service Spring Boot (Java 17).

| Service | Cổng | Nhiệm vụ |
|---|---|---|
| api-gateway | 8080 | Điểm vào duy nhất, định tuyến yêu cầu |
| user-management-service | 8081 | Đăng nhập, người dùng, nhóm quyền |
| config-service | 8082, gRPC 9092 | Câu hỏi và mô hình chấm điểm |
| scoring-service | 8083, gRPC 9093 | Hồ sơ, Task, CIC/CASA (mô phỏng), phê duyệt |
| notification-service | 8084 | Gửi email qua Gmail SMTP |

## Chạy chương trình

1. Chạy MongoDB tại `localhost:27017`.
2. Đặt các biến môi trường (trong IntelliJ IDEA: Run > Edit Configurations > Environment variables):
   - `MONGO_USERNAME`, `MONGO_PASSWORD` cho user-management-service, config-service và scoring-service
   - `MAIL_USERNAME`, `MAIL_PASSWORD` cho notification-service (dùng mật khẩu ứng dụng của Gmail)
3. Build config-service trước, sau đó chạy lần lượt: notification-service, user-management-service, config-service, scoring-service, api-gateway.
4. Mở http://localhost:8080/swagger-ui.html để xem và thử API.

Lưu ý: `pom.xml` của các service dùng gRPC đang chọn bộ biên dịch protoc cho Windows (`windows-x86_64`).

## Vai trò

`RB_RM` khởi tạo hồ sơ → `RB_CA` thẩm định chấm điểm → `RB_AM` phê duyệt hoặc từ chối. `RB_ADMIN` quản trị hệ thống.
