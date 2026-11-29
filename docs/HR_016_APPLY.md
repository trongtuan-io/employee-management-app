# Bổ sung HR 016

Áp dụng `database/migrations/016_hr_identity_reports_password.sql` **sau migration 015** trên cơ sở dữ liệu đang chạy, rồi triển khai các tệp PHP trong `api/` và APK mới. Sao lưu dữ liệu trước khi chạy migration. Không chạy lại migration 016 vì các cột được thêm một lần.

- CCCD và MST do HR nhập trong hồ sơ mở rộng. Quy trình tài khoản ngân hàng đã chuyển sang migration 017: nhân viên gửi tên ngân hàng và số tài khoản, HR duyệt trước khi áp dụng.
- Trưởng phòng HR có báo cáo tuyển mới/nghỉ việc theo 12 tháng của năm chọn, danh sách thử việc hết hạn trong 30 ngày tới và tỷ lệ đi muộn theo phòng trong tháng chọn. Tỷ lệ đi muộn = số bản ghi chấm công `late` / tổng bản ghi chấm công của phòng trong tháng. Cần nhập ngày hết thử việc trong hồ sơ để nhân viên xuất hiện trong danh sách.
- Tài khoản được tạo sau migration có cờ đổi mật khẩu ban đầu; tài khoản có sẵn giữ nguyên trạng thái. API chặn mọi nghiệp vụ trước khi tài khoản đổi mật khẩu, trừ đổi mật khẩu và đăng xuất.
- Trưởng phòng HR xem đơn chờ duyệt toàn công ty trong tab đơn nghỉ nhưng không được duyệt đơn. Trưởng phòng có thẩm quyền ở các phòng xử lý đơn.
