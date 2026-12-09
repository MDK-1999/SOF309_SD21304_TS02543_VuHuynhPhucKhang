# 05 – Nhật ký AI kiểm tra GitHub Actions GearAstral

## 1. Ngữ cảnh

Repo `MDK-1999/SOF309_SD21304_TS02543_VuHuynhPhucKhang` dùng workflow môn SOF309 để chạy kiểm thử tự động trên Ubuntu. Tuần 5 bổ sung TestNG smoke dùng Chrome Headless cho GearAstral.

## 2. Đầu vào và đầu ra

AI đối chiếu [workflow test.yml](../../.github/workflows/test.yml), POM, cấu hình H2 demo và bộ TestNG Tuần 4. Yêu cầu là chạy JUnit và smoke theo sự kiện GitHub, đợi ứng dụng sẵn sàng và thu báo cáo kể cả khi test thất bại.

## 3. Cấu hình đang dùng

| Thành phần | Giá trị |
| --- | --- |
| Trigger | push, pull_request, workflow_dispatch |
| Runner | ubuntu-24.04, Temurin JDK 17, cache Maven |
| JUnit | `mvn -B -ntp clean test` |
| Ứng dụng | `mvn -Pdemo jetty:run`, dùng H2 demo. Job đợi form GearAstral tại `127.0.0.1:8080/login`. |
| Chrome | Chrome và ChromeDriver tích hợp trong runner. Cờ `gearastral.ui.headless=true` bật chế độ headless. |
| TestNG | Profile `ui` chọn [testng-smoke.xml](../../testng-smoke.xml). Ca smoke kiểm tra đăng nhập nhân viên và thêm sản phẩm. |
| Artifact | `test-execution-results` gồm Surefire, log Jetty và PNG khi có ca thất bại. Upload dùng `always()`. |

Surefire bỏ qua tham số `groups` khi cấu hình suite XML. Vì vậy CI chỉ định suite smoke riêng. Lệnh `mvn -Pui test` vẫn dùng suite đầy đủ khi chạy trên máy. Suite CI đăng ký cùng `TestListener` và lưu ảnh mới trong thư mục kết quả của lượt chạy.

[Tài liệu TestNG của Maven Surefire](https://maven.apache.org/surefire-archives/surefire-3.2.5/maven-surefire-plugin/test-mojo.html#groups) · [Chrome và ChromeDriver trên Ubuntu runner](https://github.com/actions/runner-images/blob/main/images/ubuntu/Ubuntu2404-Readme.md#browsers-and-drivers)

## 4. Đối chiếu lượt chạy Tuần 5

Lượt kiểm tra ngày 09/12/2026 trên máy dùng Java 17, H2 demo và Chrome Headless. JUnit đạt 42/42. Suite smoke chạy đúng hai ca và đạt 2/2. Lượt mô phỏng dùng mật khẩu sai tạo hai PNG ở `target/ci/screenshots`. Lượt mô phỏng và lượt đạt là hai lần chạy riêng.

Mở [workflow CI Automation Test](https://github.com/MDK-1999/SOF309_SD21304_TS02543_VuHuynhPhucKhang/actions/workflows/test.yml) và chọn lượt có đúng commit cần nộp. Job `JUnit and Chrome smoke` cần báo thành công. Summary hiển thị số ca smoke đạt. Trong Artifacts, tải `test-execution-results` và đối chiếu các file `TEST-*.xml`. Lượt chạy đạt có báo cáo và log Jetty. Thư mục ảnh được tạo khi listener chụp được ảnh lỗi.

## 5. Lịch sử nghiệm thu JUnit

Commit `214fed9474b62e9d639aa0e51c78f55e219f1624` đã lên main với 11 file của Tuần 2. Workflow CI Automation Test có conclusion `success`. [Xem run Tuần 2](https://github.com/MDK-1999/SOF309_SD21304_TS02543_VuHuynhPhucKhang/actions/runs/43726837327).

Lệnh `mvn clean verify` trên máy đã đạt. Hai class GearAstral chạy 40 ca đạt, hai ca mẫu cũng đạt và một ca Selenium mẫu bị bỏ qua. Tài liệu bổ sung URL, vai trò, fixture, truy vết và ca mở rộng dựa trên mã nguồn GearAstral. POM bổ sung JSTL API để WAR có thư viện phục vụ JSP.
