# He_Thong_Dat_Ve_Xem_Phim — Bản đơn giản (vấn đáp môn Java nâng cao)

Website đặt vé xem phim "Cinema", kiến trúc MVC (JSP + Servlet + DAO + Model),
giao diện navy `#0b1226` + vàng `#facc15` theo demo trong file Word đồ án.

## 1. Mở project trong NetBeans

1. **File → Open Project** → chọn thư mục `He_Thong_Dat_Ve_Xem_Phim`.
2. Yêu cầu: **JDK 21**, **Tomcat 10** (dùng `jakarta.servlet`).
3. Thư viện cần có trong classpath:
   - `jakarta.servlet.jsp.jstl-3.0.1.jar` và `jakarta.servlet.jsp.jstl-api-3.0.1.jar` (JSTL 3.0.1)
   - `mysql-connector-j-8.4.0.jar`
   - ZXing `core-3.5.3.jar` + `javase-3.5.3.jar` (đã có sẵn trong `web/WEB-INF/lib/`, để vẽ mã QR vé)
4. ⚠️ **Lưu ý về đường dẫn jar:** các `file.reference.*` trong `nbproject/project.properties`
   đang trỏ sang ổ `E:\` trên máy cũ. Khi mở project lần đầu, NetBeans sẽ hỏi
   **link lại (Resolve)** các jar JSTL/MySQL — trỏ lại đúng vị trí jar trên máy bạn
   rồi mới Clean and Build.
   Riêng 2 jar ZXing đã được trỏ bằng đường dẫn tương đối (`web/WEB-INF/lib/...`)
   nên không cần link lại. Nếu Build báo `package com.google.zxing does not exist`,
   chuột phải **Libraries → Add JAR/Folder** rồi chọn 2 file trong `web/WEB-INF/lib/`.
5. **Run** (hoặc Clean and Build rồi Deploy lên Tomcat 10).

## 2. Cơ sở dữ liệu — 3 file SQL chạy 1 lần (không tạo thêm bảng)

Dùng **ngay database `dat_ve_xem_phim` đã có sẵn** trên MySQL localhost
(`utils.DBContext` kết nối `localhost:3306`, user `root`, mật khẩu rỗng).
Chạy 3 file sau 1 lần trong phpMyAdmin (tab SQL, chọn database `dat_ve_xem_phim`):
- `SUA-POSTER.sql` — đổi đường dẫn poster trong bảng `phim` thành dạng tương đối
  (`assets/images/...`) để poster hiện đúng dù app chạy ở context nào.
- `THEM-MON-AN.sql` — thêm 9 món bắp nước / combo vào bảng `mon_an`
  (để mục "Bắp nước & đồ ăn kèm" hiện ở trang xác nhận).
- `TAO-NHAN-VIEN.sql` — thêm vai trò `NHAN_VIEN` vào cột `vai_tro` của bảng
  `tai_khoan` + tạo tài khoản nhân viên mẫu `nhanvien@cinema.local` / `123456`
  + tạo tài khoản **Khách vãng lai** (đơn bán tại quầy ghi vào tài khoản này).
- `THEM-SUAT-CHIEU-THEM.sql` (không bắt buộc) — thêm 14 suất chiếu ngày
  03–05/12 (mỗi phim 2 suất) để danh sách suất chiếu đỡ thưa sau ngày 02/12.

## 3. Luồng chạy thử

Trang gốc tự chuyển sang `/movies`.

**Khách hàng:**
1. Vào trang chủ → tìm kiếm phim theo tên / thể loại → bấm vào phim xem chi tiết.
2. Chọn suất chiếu → **Chọn ghế** (ghế giữ trong 5 phút, có đếm ngược).
3. Chọn ghế xong → màn hình **Chọn bắp nước** (đếm ngược giữ ghế 5 phút,
   bấm +/− chọn món, hoặc **Bỏ qua**) → Xác nhận: xem tóm tắt vé + món ăn,
   chọn phương thức thanh toán — **khách đặt online chỉ có chuyển khoản**
   (không có tiền mặt; `CheckoutServlet` chặn cả khi gọi POST trực tiếp):
   - **Chuyển khoản qua VNPay (Sandbox)** → chuyển sang trang thanh toán
     VNPay, dùng **thẻ test NCB** (`9704198526191432198` / `NGUYEN VAN A` /
     `07/15` / OTP `123456` — không trừ tiền thật) → đơn tự thành
     **Đã thanh toán** ngay khi VNPay báo thành công, không cần nhân viên
     xác nhận. Xem `HUONG-DAN-VNPAY-SANDBOX.md` để đăng ký mã merchant
     test của riêng bạn (`utils/VNPayConfig.java` đang để placeholder).
     Nếu thanh toán thất bại thì quay về trang VietQR để thử lại.
   - **Bán tại quầy** (nhân viên) vẫn quét mã VietQR như cũ, xem mục
     Nhân viên bên dưới.
   Thông tin ngân hàng nhận tiền VietQR sửa ở `utils/ThanhToanConfig.java`
   (ngân hàng, số tài khoản, tên chủ tài khoản — đang để số demo).
4. Xem lại vé ở **Lịch sử** và **Chi tiết vé** (cả 2 trang đều có nút
   **In vé**); sửa thông tin ở **Hồ sơ**.

Tài khoản thử:
- Khách: `23t1020551@husc.edu.vn` / `123`
- Quản trị: `admin@gmail.com` / `123456`
- Nhân viên: `nhanvien@cinema.local` / `123456` (sau khi chạy `TAO-NHAN-VIEN.sql`)

**Quản trị** (đăng nhập bằng tài khoản admin → vào thẳng trang chủ admin
`/admin/home`: lưới poster chia 2 mục PHIM ĐANG CHIẾU ở trên, PHIM SẮP CHIẾU
ở dưới, không có đặt vé; mở menu chức năng bằng nút ☰ trên navbar):
- `/admin/movies` — thêm, sửa, ngừng chiếu phim.
- `/admin/suat-chieu` — thêm, xóa suất chiếu.
- `/admin/mon-an` — thêm, sửa, ngừng bán / bán lại món ăn.
- `/admin/ma-giam-gia` — thêm, sửa, tắt / bật lại mã giảm giá.
- `/admin/thong-ke` — thống kê doanh thu theo phim, lọc theo khoảng ngày / phim / phòng chiếu, có nút xuất file Excel; thêm **Ghế trống theo suất chiếu** (tổng ghế / đã bán / còn trống — đã bán chỉ tính vé đã thanh toán, ghế đang giữ tạm 5 phút chưa tính) và **Doanh số theo từng suất chiếu** (số vé + tiền vé từng suất, suất chưa bán vẫn hiện 0).
- `/admin/hoa-don` — danh sách hóa đơn, có nút xuất file Excel; với đơn
  chuyển khoản đang chờ thì có nút **Xác nhận đã nhận tiền** / **Hủy**.

**Nhân viên** (đăng nhập bằng **1 tài khoản dùng chung cho tất cả nhân viên**
→ vào thẳng trang nhân viên `/nhan-vien/home`; nhân viên **không được dùng
tài khoản admin**):
- `/nhan-vien/home` — danh sách **đơn chờ xác nhận chuyển khoản** (mã HĐ,
  khách, số vé, tổng tiền, nội dung `DATVE<mã HĐ>`) kèm nút **Xác nhận đã
  nhận tiền** / **Hủy**; kiểm tra tài khoản ngân hàng của rạp rồi mới bấm
  xác nhận — khách sẽ thấy “Đã thanh toán” trên Lịch sử đặt vé của mình.
- `/nhan-vien/hoa-don` — tất cả hóa đơn, cũng xác nhận / hủy được đơn chờ.
- `/nhan-vien/ban-ve` — **bán vé tại quầy**: lưới poster các phim có suất
  chiếu từ hôm nay trở đi (khách tại quầy nhìn vào màn hình này cùng nhân
  viên để chọn phim) → bấm vào poster → chọn suất chiếu → chọn ghế →
  chọn bắp nước → xác nhận, như khách đặt online. Khác ở bước thanh toán:
  - **Tiền mặt:** chọn tiền mặt, **chỉ bấm xác nhận sau khi khách đã đưa
    đủ tiền** → sang trang thành công, bấm **In vé** đưa vé giấy cho khách.
  - **Chuyển khoản:** chọn chuyển khoản → hiện mã VietQR cho khách quét,
    thấy tiền về rồi bấm **“Đã nhận được tiền — Xác nhận & in vé”** → sang
    trang thành công, bấm **In vé**.
  Đơn bán tại quầy ghi vào tài khoản **Khách vãng lai** (giữ ghế 5 phút và
  đếm ngược vẫn chạy như khách đặt online). Nút **In vé** (kèm CSS in riêng:
  ẩn navbar/nút bấm, nền trắng) cũng có ở trang Chi tiết vé.

## 4. Ghi chú về dữ liệu thật (để khỏi thắc mắc khi chạy thử)

- **2 phim đều đang SAP_CHIEU** (chưa có phim DANG_CHIEU) nên trang chủ hiện cả 2
  với badge **"Sắp chiếu"** màu xanh. Muốn có phim "Đang chiếu" thì sửa trạng thái
  ở mục Quản lý phim.
- **Suất chiếu mẫu ngày 20/11/2026 đã qua.** Trang chi tiết phim vẫn hiện tất cả
  suất (không lọc ngày). Muốn test đặt vé thì thêm suất chiếu mới ở
  `/admin/suat-chieu` với ngày giờ trong tương lai.
- **Ghế trùng `ma_so_ghe`:** ví dụ nhãn `A1` xuất hiện 3 lần trong bảng `ghe`.
  Hệ thống **định danh ghế bằng `ma_ghe`** (khóa chính), `ma_so_ghe` chỉ là nhãn
  hiển thị trên sơ đồ ghế. Khi giải thích code, nhấn mạnh điểm này.
- **Mật khẩu đang lưu plaintext** trong bảng `tai_khoan`. Đây là điểm cần cải thiện
  sau: hash mật khẩu (ví dụ BCrypt) trước khi lưu, và khi đăng nhập thì so sánh
  hash thay vì so sánh chuỗi.
- **Logo / khiên và địa chỉ 77 Nguyễn Huệ, TP. Huế** là theo demo trong file Word
  (khiên ĐH Khoa học Huế vẽ bằng CSS). Rạp thật trong DB là **CGV Vincom Huế,
  50A Hùng Vương** — tên rạp và địa chỉ hiển thị trên vé/suất chiếu lấy từ DB,
  còn footer và trang đăng nhập giữ theo demo Word.
- 2 phim mẫu chưa có poster / mô tả / trailer (đang NULL) nên trang web dùng ảnh
  mặc định; nhập link poster/trailer ở form Sửa phim để hiện ảnh thật.
- **2 nhân viên bán cùng 1 suất cùng lúc:** ghế giữ đứng tên chung tài khoản
  “Khách vãng lai” nên 2 quầy có thể chọn trùng ghế nhau; người thanh toán
  sau sẽ báo lỗi ghế đã có người đặt (không bán trùng vé). Rạp chỉ có 1 quầy
  thì không gặp; muốn bán 2 quầy song song thì phải tách giữ ghế theo từng
  nhân viên (phần mở rộng sau).

## 5. Đã cố tình hoãn (làm tiếp sau, khi cần mở rộng)

Để bản này đơn giản nhất, đúng tầm vấn đáp môn Java nâng cao, các mục sau
**chưa làm** — nhưng các bảng đã có sẵn trong DB để làm tiếp sau:
- Áp dụng mã giảm giá khi khách thanh toán (đã có trang admin quản lý mã
  ở mục "Liệt kê mã giảm giá", nhưng trang xác nhận chưa có ô nhập mã và
  `BookingService` chưa trừ tiền theo mã)
- CRUD rạp / phòng chiếu (bảng `rap_chieu`, `phong_chieu`)

## 7. Tính năng mới (12/2026)

- **Thanh toán tự động VNPay Sandbox (khách online):** đặt vé xong chuyển
  sang trang VNPay, thanh toán bằng thẻ test NCB, đơn tự xác nhận khi
  VNPay báo thành công (`controller/VNPayServlet.java` — 3 đường
  `/vnpay-pay`, `/vnpay-return`, `/vnpay-ipn`; `utils/VNPayConfig.java`
  + `utils/VNPayUtil.java` ký HMAC-SHA512). **Cần đăng ký mã merchant
  test của riêng bạn** tại https://sandbox.vnpayment.vn/devreg/ rồi điền
  vào `VNPayConfig` (xem `HUONG-DAN-VNPAY-SANDBOX.md`). Bán tại quầy
  vẫn dùng VietQR + nhân viên xác nhận như cũ.
- **Ghế trống theo suất chiếu (trang thống kê admin):** bảng tổng ghế /
  đã bán / còn trống từng suất. **Đã bán chỉ tính vé đã thanh toán**,
  ghế đang giữ tạm 5 phút chưa tính là đã bán.
- **Doanh số theo từng suất chiếu (trang thống kê admin):** bảng số vé +
  tiền vé từng suất, có dòng Tổng cộng; suất chưa bán vé nào vẫn hiện 0.
- **Đánh giá phim:** trang chi tiết phim hiện điểm trung bình thật
  (★ 4.5 — 12 đánh giá) thay cho badge tĩnh; khách đã đăng nhập gửi
  được đánh giá 1–5 sao + nhận xét (mỗi tài khoản 1 phim 1 lần,
  đánh giá lại thì cập nhật), bảng `danh_gia` đã có sẵn trong DB.
- **Chatbox hỏi đáp:** nút tròn vàng 💬 góc dưới-phải mọi trang, trả lời
  theo từ khóa (đặt vé, giá vé, VNPay, VietQR, hủy vé, lịch chiếu,
  bắp nước, địa chỉ rạp, giờ mở cửa, tài khoản, liên hệ) — không gọi
  API ngoài (`utils/ChatbotUtil.java` + `controller/ChatbotServlet.java`
  + `web/includes/chatbox.jsp`).

## 6. Đưa lên mạng (thay vì localhost)

Xem file `HUONG-DAN-DEPLOY.md` trong project:
- **Cách A — ngrok (5 phút):** cho bạn bè xem ngay, máy bạn phải mở.
- **Cách B — Render + TiDB Cloud (khuyên dùng):** host thật, miễn phí,
  link cố định. Cần: tài khoản TiDB Cloud (DB MySQL miễn phí) + GitHub
  (push code + file `dist/*.war`) + Render (chạy Docker). DB đã đọc từ
  biến môi trường `JDBC_URL` / `DB_USER` / `DB_PASSWORD` (xem `DBContext`),
  không có thì vẫn chạy localhost như cũ.
- Trước khi public: **đổi mật khẩu admin** (`admin@gmail.com / 123456` ai
  cũng đoán được) và dùng mật khẩu DB mạnh trên host.
