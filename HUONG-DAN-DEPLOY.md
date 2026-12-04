# Đưa web lên mạng — thay vì chạy localhost

Trang web hiện chạy ở `http://localhost:8085/...` nên chỉ máy của bạn mở được.
Muốn người khác mở bằng link thì có 3 cách, từ nhanh nhất tới "thật" nhất.

---

## Cách A — ngrok: 5 phút, cho bạn bè xem ngay (không cần host gì cả)

Máy bạn vẫn chạy web như bình thường, ngrok chỉ mở một "cửa" từ Internet
vào máy bạn.

1. Vào https://ngrok.com, đăng ký tài khoản miễn phí, tải ngrok về máy.
2. Chạy web trong NetBeans như mọi khi (Tomcat chạy ở cổng 8085).
3. Mở terminal/cmd mới, chạy:
   `ngrok http 8085`
4. ngrok hiện một link dạng `https://abcd-12-34-56-78.ngrok-free.app` —
   gửi link này cho bạn bè là họ mở được web, đăng nhập, đặt vé như thật.

Lưu ý:
- Bản miễn phí thì **link đổi mỗi lần chạy lại** ngrok, và **máy bạn phải mở
  + Tomcat phải chạy** thì người khác mới vào được. Tắt máy là link chết.
- Chỉ dùng để demo/cho bạn bè xem thử, không phải host thật.

---

## Cách B — Render + TiDB Cloud: host thật, miễn phí, link cố định (khuyên dùng)

Web chạy trên Render, database MySQL chạy trên TiDB Cloud — cả 2 đều có gói
miễn phí vĩnh viễn, **không cần thẻ tín dụng**.

- Render gói free: 512 MB RAM, 750 giờ chạy/tháng (đủ chạy 1 web cả tháng).
  Web **ngủ sau 15 phút không ai vào**, lần vào đầu tiên chờ khoảng 1 phút
  để nó thức dậy — chấp nhận được cho đồ án.
- TiDB Cloud gói Starter (trước đây gọi là Serverless): tương thích MySQL,
  miễn phí 5 GB + 50 triệu lượt truy vấn/tháng, không cần thẻ.

### B1. Tạo database trên TiDB Cloud

1. Vào https://tidbcloud.com, đăng ký tài khoản (email hoặc Google/GitHub).
2. Tạo cluster gói **Starter** (free), vùng nào gần VN nhất thì chọn
   (ví dụ Singapore).
3. Trong cluster, tạo database tên `dat_ve_xem_phim`.
4. Vào mục Connect, ghi lại 4 thứ: **host, port (4000), username, password**.
   Chú ý: username của TiDB có dạng `xxxxxx.root` (có tiền tố, copy nguyên),
   và kết nối **bắt buộc dùng SSL**.

### B2. Đưa dữ liệu lên TiDB Cloud

Dùng MySQL Workbench (hoặc DBeaver) kết nối tới host TiDB vừa tạo
(nhớ bật SSL), hoặc dán từng file vào TiDB SQL Editor rồi bấm Run —
rồi chạy lần lượt các file SQL như khi làm ở localhost:

1. `dat_ve_xem_phim.sql` (dữ liệu gốc của bạn)
2. `THEM-DU-LIEU-MOI.sql` (thêm rạp/phim/suất chiếu — nếu chưa chạy ở local)
3. `THEM-MON-AN.sql` (9 món bắp nước — nếu chưa chạy ở local)
4. `SUA-POSTER.sql` (sửa đường dẫn poster — nếu chưa chạy ở local)
5. `TAO-NHAN-VIEN.sql` (thêm vai trò NHAN_VIEN + tài khoản nhân viên
   `nhanvien@cinema.local` + tài khoản "Khách vãng lai" cho bán vé tại quầy —
   thiếu file này thì đăng nhập nhân viên và bán vé tại quầy trên link
   public sẽ không chạy được)
6. `THEM-SUAT-CHIEU-THEM.sql` (14 suất chiếu ngày 03–05/12, tổng 35 suất)

Kiểm chứng sau khi chạy xong (trong SQL Editor): `SELECT COUNT(*) FROM phim;`
phải ra **8**, `SELECT COUNT(*) FROM suat_chieu;` phải ra **35**.
Lưu ý: TiDB bắt đầu từ số liệu gốc (440.000đ / 3 hóa đơn / 5 vé), không phải
1.415.000đ như máy local của bạn — vì file export gốc chưa có các vé bạn
đặt thử ngày 30/11–01/12. Đó là số đúng, khớp với kịch bản demo.

Nếu Workbench báo lỗi ở câu SQL nào thì chụp màn hình gửi mình, đừng cố sửa.

### B3. Đưa code lên GitHub

1. Tạo repo mới trên GitHub (đặt Private cũng được, Render đọc được repo
   private khi bạn cho phép).
2. Trong NetBeans: **Clean and Build** để có file
   `dist/He_Thong_Dat_Ve_Xem_Phim.war` mới nhất — **bắt buộc làm bước này**,
   vì file WAR cũ trong thư mục `dist/` là từ 30/11, chưa có các phần làm
   ngày 01/12 (trang chủ admin, nhân viên, VietQR, bán vé tại quầy...), và
   file zip bạn tải về không chứa sẵn file WAR nào. Dockerfile sẽ copy
   đúng file WAR này nên push WAR cũ là link public sẽ chạy bản cũ.
   Làm từ bản project mới nhất (zip 13:20 ngày 01/12, đã có `DBContext`
   đọc biến môi trường), đừng push từ thư mục project cũ của bạn — bản
   đó vẫn còn `DBContext` ghi cứng localhost nên lên Render sẽ không
   nối được TiDB.
3. Push toàn bộ project lên repo, **gồm cả file `dist/*.war`** (Dockerfile
   trong project sẽ copy file WAR này). Nhớ kiểm tra: trong repo phải có
   `Dockerfile` và `render.yaml` ở thư mục gốc, và `dist/` có file WAR
   vừa build xong (kiểm tra ngày giờ file WAR là hôm nay).
4. **Không** ghi mật khẩu DB thật vào code — mật khẩu chỉ đặt ở biến môi
   trường trên Render (xem B4). Code trong project đã đọc DB từ biến môi
   trường `JDBC_URL` / `DB_USER` / `DB_PASSWORD`, không có thì tự về
   localhost như cũ nên chạy máy bạn vẫn bình thường.

### B4. Tạo web trên Render

1. Vào https://render.com, đăng ký tài khoản (email hoặc GitHub).
2. **New → Web Service** → chọn repo GitHub vừa push.
3. Chọn **Environment: Docker**, **Plan: Free**, bấm Create.
   (Nếu repo có file `render.yaml` thì Render tự nhận các thiết lập này.)
4. Vào mục **Environment** của service, thêm 3 biến:
   - `JDBC_URL` = `jdbc:mysql://<host-tidb>:4000/dat_ve_xem_phim?sslMode=REQUIRED`
     (thay `<host-tidb>` bằng host TiDB của bạn; giữ nguyên `?sslMode=REQUIRED`)
   - `DB_USER` = username TiDB (dạng `xxxxxx.root`)
   - `DB_PASSWORD` = mật khẩu TiDB
5. Render tự build và chạy. Xong sẽ có link dạng:
   `https://he-thong-dat-ve-xem-phim.onrender.com` — mở link là vào thẳng
   trang chủ, không cần thêm `/He_Thong_Dat_Ve_Xem_Phim` nữa.

### B5. Kiểm tra sau khi lên mạng

- Mở link → trang chủ hiện poster, phim.
- Đăng nhập admin → vào trang admin, mở Thống kê doanh thu.
- Đặt thử 1 vé (tài khoản khách) tới bước thành công.
- Nếu trang báo lỗi kết nối DB thì 99% là sai 1 trong 3 biến môi trường
  ở B4 — kiểm tra lại host/user/password và `sslMode=REQUIRED`.

---

## Cách C — VPS / Oracle Cloud: máy chủ riêng (nâng cao, để sau)

Thuê VPS (Hostinger, Vultr...) hoặc dùng gói Always Free của Oracle Cloud
(2 máy ảo miễn phí vĩnh viễn), tự cài JDK 21 + Tomcat 10 + MySQL rồi copy
file WAR vào `webapps`, mở cổng 8080, import file SQL. Cách này tự do nhất
nhưng phải tự lo mọi thứ (cài đặt, tường lửa, bảo mật). Chỉ làm khi bạn
muốn học quản trị server — với đồ án thì Cách B là đủ.

---

## ⚠️ Bắt buộc làm trước khi đưa link cho người khác

1. **Đổi mật khẩu admin.** Tài khoản `admin@gmail.com / 123456` ai cũng đoán
   được. Chạy câu này trên DB (cả local lẫn TiDB):
   `UPDATE tai_khoan SET mat_khau = 'mat-khau-moi-manh' WHERE email = 'admin@gmail.com';`
2. **DB trên host phải có mật khẩu mạnh**, tài khoản riêng — không dùng
   `root` không mật khẩu như ở localhost.
3. Không đưa link phpMyAdmin hay mở cổng MySQL (3306/4000) ra ngoài —
   chỉ web (cổng 443/HTTPS của Render) mới được public.
