=====================================================================
HƯỚNG DẪN CÀI ĐẶT VÀ CHẠY PROJECT: MODULE THANH TOÁN ĐỒ UỐNG
=====================================================================
NHÓM 5 - MODULE THANH TOÁN ĐỒ UỐNG

---------------------------------------------------------------------
PHẦN 1: YÊU CẦU HỆ THỐNG 
---------------------------------------------------------------------
Để chạy được dự án, máy tính cần cài đặt sẵn:
1. Java Development Kit (JDK) 17 hoặc mới hơn.
2. Maven (để quản lý thư viện và build).
3. XAMPP (Chứa MySQL Server).
4. Node.js (Chỉ cần nếu muốn chạy Script Test tự động).
5. Phần mềm Ngrok (Bắt buộc để nhận Webhook từ ngân hàng về Localhost).

---------------------------------------------------------------------
PHẦN 2: CẤU HÌNH DATABASE (SỬ DỤNG XAMPP)
---------------------------------------------------------------------
1. Mở XAMPP Control Panel.
2. Bấm nút "Start" tại dòng MySQL (và Apache để vào trang quản trị).
3. Truy cập trang quản trị: http://localhost/phpmyadmin
4. Bấm vào tab "Databases" (Cơ sở dữ liệu), tạo một database mới tên là:
   module_payment3 (Hoặc chạy lệnh SQL: CREATE DATABASE module_payment3;)

5. Bấm tab "Import", chọn file module_payment3.sql và
nạp vào dữ liệu mẫu


6. Mở file cấu hình trong dự án: 
   src/main/resources/application.properties

7. Chỉnh sửa cấu hình cho khớp với XAMPP (Lưu ý: Mặc định XAMPP không có mật khẩu):
   - Nếu cổng MySQL trên XAMPP là 3306:
   spring.datasource.url=jdbc:mysql://localhost:3306/module_payment3?useSSL=false&serverTimezone=Asia/Ho_Chi_Minh&allowPublicKeyRetrieval=true
   spring.datasource.username=root
   spring.datasource.password=
   * (Lưu ý: Dòng password để trống, không điền gì cả nếu chưa đổi pass XAMPP)

---------------------------------------------------------------------
PHẦN 3: CẤU HÌNH PUBLIC INTERNET (NGROK) 
---------------------------------------------------------------------
Vì SePay (Cổng thanh toán) nằm trên Internet, nó không thể gọi trực tiếp vào Localhost.
Cần dùng Ngrok để mở cổng kết nối.

1. Tải Ngrok tại: https://ngrok.com/download
2. Giải nén và mở file ngrok.exe.
3. Chạy lệnh sau để public cổng 8081:
   ngrok http 8081
4. Copy địa chỉ HTTPS mà Ngrok cấp (Ví dụ: https://a1b2-c3d4.ngrok-free.app).
   => Đây sẽ là [DOMAIN_PUBLIC] dùng ở bước sau.

---------------------------------------------------------------------
PHẦN 4: CẤU HÌNH CỔNG THANH TOÁN SEPAY
---------------------------------------------------------------------
Để hệ thống nhận diện tiền thật, cần cấu hình Webhook trên SePay:

1. Đăng nhập vào https://sepay.vn -> Kết nối với tài khoản ngân hàng trong menu "Ngân hàng" -> Tạo tài khoản ảo (VA)
2. Vào menu "Tích hợp Webhooks" -> "Thêm Webhook".
3. Điền thông tin:
   - Url bắn webhook: [DOMAIN_PUBLIC]/api/payment/sepay-callback
     (Ví dụ: https://a1b2-c3d4.ngrok-free.app/api/payment/sepay-callback)
   - Các phần khác để mặc định.
4. Bấm "Lưu".

* Lưu ý: Trong code Java (PaymentController.java), số tài khoản và mã ngân hàng BIDV (theo mã ngân hàng được quy định trong VietQR) đã được cấu hình cứng theo Tài khoản ảo (VA) của người khác. Nếu muốn test trên tài khoản bạn, sửa lại biến ACCOUNT_NO và BANK_BIN trong code.

---------------------------------------------------------------------
PHẦN 5: CÁCH CHẠY DỰ ÁN (RUN)
---------------------------------------------------------------------
Cách 1: Dùng IDE (IntelliJ / Eclipse / VS Code)
- Mở file: src/main/java/vn/DrinkOrder/Module_Payment/ModulePaymentApplication.java
- Nhấn chuột phải -> Run / Debug (hoặc Run Java / Debug Java)

Cách 2: Dùng dòng lệnh (Terminal)
- Mở Terminal tại thư mục gốc dự án.
- Chạy lệnh: mvn spring-boot:run

=> Sau khi chạy thành công, truy cập Web bằng địa chỉ HTTPS mà grok cung cấp (hoặc bằng http://localhost:8081 nếu muốn xem qua tổng thể giao diện nhưng chưa thanh toán được)

---------------------------------------------------------------------
PHẦN 6: HƯỚNG DẪN TEST (DEMO)
--------------------------------------------------------------------

KỊCH BẢN 1: THANH TOÁN TRỰC TIẾP TRÊN WEB
1. Trên Web: Chọn món -> Bấm "Thanh toán".
2. Web hiện mã QR.
3. Dùng App Ngân hàng trên điện thoại quét mã QR.
4. Thực hiện chuyển tiền thật (Ví dụ 2.000đ).
5. Web sẽ tự động chuyển sang màn hình "Thanh toán thành công" sau 2-5 giây.

KỊCH BẢN 2: TEST GIẢ LẬP (NẾU KHÔNG MUỐN CHUYỂN TIỀN THẬT)
Nếu Thầy/Cô không muốn mất tiền thật để test hoặc Ngrok bị lỗi, có thể dùng Postman để giả lập tín hiệu từ SePay:

1. Tạo đơn hàng trên Web -> Ghi nhớ mã đơn (Ví dụ: DH10).
2. Mở Postman, tạo Request POST tới: http://localhost:8081/api/payment/sepay-callback
3. Body (JSON):
   {
     "gateway": "BIDV",
     "content": "THANH TOAN DH10", 
     "transferAmount": 10000,
     "accountNumber": "SEPAY9624726112005"
   }
4. Bấm Send -> Web sẽ báo thành công.

=====================================================================
NHÓM EM XIN CẢM ƠN THẦY/CÔ ĐÃ CHẤM BÀI!
=====================================================================