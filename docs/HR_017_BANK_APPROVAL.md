# Tài khoản ngân hàng của nhân viên

Chạy `database/migrations/017_employee_bank_approval.sql` **một lần sau 016**, rồi triển khai API và APK mới. Migration 017 đã được áp dụng vào `employee_management_hr_test` của Laragon; không chạy lại trên cơ sở dữ liệu này.

- Nhân viên vào **Hồ sơ → Cập nhật ngân hàng / xem trạng thái duyệt**. ID nhân viên lấy từ phiên đăng nhập; không chọn tài khoản người khác.
- Mỗi nhân viên chỉ có một yêu cầu ngân hàng đang chờ. Trong lúc chờ, tên ngân hàng và số tài khoản đang lưu trong `employees` không thay đổi.
- HR vào **Nghiệp vụ nhân sự → Duyệt tài khoản ngân hàng**. HR không thể duyệt yêu cầu của chính mình. Duyệt thì cập nhật cặp `employees.bank_name` và `employees.bank_account`; từ chối thì giữ cặp cũ và ghi lý do.
- Giá trị `bank_account` đã có trước 017 được giữ nguyên. Nếu chưa có `bank_name`, nhân viên gửi đủ hai trường để HR xác nhận.
- CCCD và mã số thuế vẫn do HR cập nhật trong hồ sơ mở rộng. Duyệt ảnh CCCD không tự điền số.
