# 04 – Nhật ký AI phân tích lỗi GearAstral

## 1. Ngữ cảnh

Ghi các lỗi đã gặp khi tích hợp GearAstral và chạy Unit Test, cùng cách xác nhận sau sửa.

## 2. Phạm vi xử lý

Cấu hình deploy Eclipse/Tomcat, cổng HTTP, thư viện JSTL và môi trường chạy JUnit.

## 3. Lỗi khởi động web

| Triệu chứng đã quan sát | Nguyên nhân được đối chiếu | Cách xử lý và bằng chứng |
| --- | --- | --- |
| Tomcat không publish cấu hình | Hai project cùng context /GearAstral | Bản SOF309 được đặt context /GearAstral-SOF309. Eclipse đã publish được. |
| Port 8080 already in use | Jetty và Tomcat cùng dùng 8080 | Dừng server chiếm cổng và cấu hình Tomcat tại 8080. GET /GearAstral-SOF309/shop đã trả 200 ngày 12/11. |
| NoClassDefFoundError với ConditionalTagSupport | Deployment thiếu JSTL API | Thêm jakarta.servlet.jsp.jstl-api 3.0.2. Bản build trong lần đối chiếu này khai báo rõ dependency để WAR có đủ thư viện. |

## 4. Lỗi khi thiết lập JUnit và Mockito

Mockito mặc định trên JDK 21 thử tự gắn Java agent. Phiên chạy Windows báo lỗi mở pipe attach, khiến lượt chạy dừng chờ.

Thiết lập hai file dưới `src/test/resources/mockito-extensions/`.

| File | Nội dung |
| --- | --- |
| org.mockito.plugins.MockMaker | mock-maker-subclass |
| org.mockito.plugins.MemberAccessor | member-accessor-reflection |

Sau cấu hình, hai class Controller GearAstral chạy 40 lượt đạt, 0 failure, 0 error, 0 skipped. Cách cấu hình này được áp dụng trong code đang nghiệm thu.

## 5. Tiêu chí kiểm tra sau sửa

Chạy lại bộ Controller và build WAR. Kiểm tra dependency JSTL trong `WEB-INF/lib` của WAR, đường dẫn tài liệu và dữ liệu biên. Lượt UI, thanh toán và giao dịch DB mở rộng dùng trạng thái theo Test Cases.

Lượt `mvn clean verify` ngày 18/11/2026 thành công. Báo cáo có 20 ca AuthControllerTest, 20 ca ProductControllerTest, 2 ca SampleControllerTest và 1 ca LoginTest bị bỏ qua. Tổng 43 được phát hiện, 0 failure, 0 error, 1 skipped. WAR được tạo tại `target/GearAstral.war`.

## 6. Tuần 5 · Phân tích log Selenium

### Selenium Manager chờ lấy ChromeDriver

Log Maven trên Windows ghi nhận Selenium Manager không lấy được metadata từ Chrome for Testing và quay về driver trong cache.

```text
WARNING: There was an error managing chromedriver (...) using driver found in the cache
```

AI đối chiếu với cách khởi tạo `ChromeDriver` và tài liệu image Ubuntu của GitHub. Driver trên máy chạy cần tương thích với Chrome. Workflow kiểm tra phiên bản hai chương trình và truyền trực tiếp driver tích hợp trong runner qua `webdriver.chrome.driver`. Chrome chạy với `--headless=new`.

### AssertionError khi đăng nhập nhân viên trong lượt mô phỏng

Đoạn sau rút gọn từ log `week4-screenshot-proof.log`. Lượt này dùng mật khẩu demo sai để kiểm tra listener.

```text
java.lang.AssertionError: expected [http://127.0.0.1:18185/dashboard]
    but found [http://127.0.0.1:18185/login]
    at com.poly.sof309.ui.tests.UiTestSupport.loginAsStaff(UiTestSupport.java:62)
```

AI đối chiếu URL thực tế với Page Object. Chrome đã mở đúng ứng dụng. Form trả về trang đăng nhập vì thông tin nhân viên sai. Ca thêm sản phẩm dùng cùng bước đăng nhập nên cũng thất bại. Hai ca cập nhật và ngừng bán được đánh dấu skipped theo quan hệ phụ thuộc. Listener đã lưu hai ảnh của lượt lỗi. Chạy lại với cấu hình hợp lệ đạt 9/9 lượt của bộ TestNG.

### Cách đối chiếu trên CI

Mở `test-execution-results` ở mục Artifacts. Đối chiếu tên ca và stack trace trong `surefire-reports` với `ci/jetty.log`. Nếu Chrome đang chạy khi ca thất bại, ảnh nằm trong `ci/screenshots` của ZIP. Tách kết quả mô phỏng lỗi trên máy khỏi lượt nghiệm thu trên GitHub.
