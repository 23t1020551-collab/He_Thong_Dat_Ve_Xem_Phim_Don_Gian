# Thanh toán tự động bằng VNPay Sandbox (khách đặt online)

Khách đặt vé **online** thanh toán tự động qua cổng **VNPay Sandbox**:
đặt vé xong → chuyển sang trang VNPay → thanh toán bằng **thẻ test**
→ VNPay báo về → đơn tự chuyển thành **Đã thanh toán** (không cần
nhân viên xác nhận như VietQR thủ công trước đây).

**Bán vé tại quầy vẫn giữ VietQR + nhân viên xác nhận** (không đổi).

## B1. Đăng ký merchant test (miễn phí, 5 phút)

1. Mở https://sandbox.vnpayment.vn/devreg/
2. Điền thông tin (tên, email của bạn) rồi gửi đăng ký.
3. VNPay gửi email chứa 2 thứ:
   - `vnp_TmnCode` — mã merchant test
   - `vnp_HashSecret` — khóa bí mật để ký (giữ kín, như mật khẩu)

⚠️ **Không dùng mã mẫu trên mạng** (ví dụ TMN `NWC83CLJ` trong các bài
hướng dẫn) — đó là mã của người khác, dùng mã đó thì tiền (dù là test)
cũng không về tài khoản của bạn.

## B2. Điền mã vào code

Mở `src/java/utils/VNPayConfig.java`, thay 2 dòng:

```java
public static final String TMN_CODE = "MA_CUA_BAN";       // vnp_TmnCode trong email
public static final String HASH_SECRET = "KHOA_CUA_BAN";  // vnp_HashSecret trong email
```

Xong thì **Clean and Build** rồi chạy lại project.

## B3. Cấu hình IPN URL (để VNPay server báo thẳng về)

Có 2 đường VNPay báo kết quả về:

| Đường | Ai gọi | Dùng khi nào |
|---|---|---|
| **Return URL** (`/vnpay-return`) | Trình duyệt của khách tự chuyển về sau khi thanh toán | Đã đủ cho demo local — đơn được xác nhận ngay khi khách quay về trang thành công |
| **IPN URL** (`/vnpay-ipn`) | Server VNPay gọi thẳng vào server của bạn | Cần khi muốn chắc chắn 100% (khách đóng trình duyệt giữa chừng thì Return không chạy, IPN vẫn báo) |

Để bật IPN: đăng nhập công cụ SIT của VNPay
(https://sandbox.vnpayment.vn/devreg/ → quản lý merchant), điền
**IPN URL** là link công khai của bạn, ví dụ:

```
https://sandal-anyhow-creation.ngrok-free.dev/He_Thong_Dat_Ve_Xem_Phim/vnpay-ipn
```

Lưu ý: IPN cần link công khai (ngrok), `localhost` thì VNPay server
không gọi tới được. Nếu chưa cấu hình IPN thì demo vẫn chạy tốt
nhờ Return URL.

## B4. Chạy demo bằng thẻ test

1. Đăng nhập tài khoản khách, đặt vé 1 phim bất kỳ, chọn
   **Chuyển khoản qua VNPay**.
2. Trang VNPay hiện ra → chọn ngân hàng **NCB** → nhập thẻ test:
   - Số thẻ: `9704198526191432198`
   - Tên chủ thẻ: `NGUYEN VAN A`
   - Ngày phát hành: `07/15`
   - OTP: `123456`
3. Bấm thanh toán → trang web tự chuyển về **trang thành công**,
   đơn thành **Đã thanh toán** ngay (xem ở Lịch sử đặt vé).
4. Thử lại với thẻ sai / hủy thanh toán → đơn vẫn **Chờ thanh toán**,
   khách bấm thử lại được (mỗi lần thử VNPay cấp mã giao dịch mới).

## B5. Câu trả lời vấn đáp (học thuộc)

**Sandbox là gì?**
Môi trường thử nghiệm của VNPay, giống hệt cổng thật nhưng dùng thẻ test
nên **không trừ tiền thật**. Dùng để demo đồ án mà không cần ký hợp đồng
hay có tài khoản ngân hàng doanh nghiệp.

**HMAC-SHA512 để làm gì?**
Để ký dữ liệu: trước khi gửi sang VNPay, mình sắp xếp tham số rồi ký
bằng khóa bí mật; VNPay kiểm tra lại chữ ký — nếu ai đó sửa số tiền
hay mã đơn trên đường truyền thì chữ ký sẽ không khớp và giao dịch
bị từ chối. Tương tự khi VNPay trả kết quả về, mình kiểm tra chữ ký
trước khi tin và xác nhận đơn.

**Return URL khác IPN thế nào?**
Return URL là trình duyệt khách tự chuyển về sau khi thanh toán
(khách thấy trang thành công); IPN là server VNPay gọi thẳng vào
server mình để báo kết quả (khách không thấy). IPN đáng tin hơn vì
khách có đóng trình duyệt thì IPN vẫn báo; demo local chỉ cần Return.

**Vì sao không mất tiền thật?**
Vì đang ở môi trường Sandbox với thẻ test của ngân hàng NCB — mọi giao
dịch chỉ là giả lập trên máy chủ test của VNPay, không chạm tới tài
khoản ngân hàng thật. Muốn nhận tiền thật phải ký hợp đồng với VNPay,
đổi sang môi trường production và dùng mã merchant thật.
