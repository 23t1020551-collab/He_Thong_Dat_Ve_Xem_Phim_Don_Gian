// Chatbox hoi dap don gian: tra loi theo tu khoa, KHONG goi API ngoai.
// Cau hoi duoc dua ve chu thuong roi doi chieu contains() voi tu khoa
// (ca dang co dau va khong dau, vi khach hay go khong dau).
// Khong khop chu de nao thi tra cau mac dinh kem goi y + cach lien he.
package utils;

public class ChatbotUtil {

    // Tra loi 1 cau hoi cua khach (ngan gon 1-2 cau).
    public static String traLoi(String cauHoi) {
        if (cauHoi == null || cauHoi.trim().isEmpty()) {
            return cauMacDinh();
        }
        String q = cauHoi.trim().toLowerCase();

        if (chua(q, "huy ve", "hủy vé", "huy dat", "hủy đặt")) {
            return "Vé đã thanh toán chưa hỗ trợ hủy online. Bạn mang vé ra quầy để nhân viên hỗ trợ hủy và hoàn tiền theo quy định của rạp.";
        }
        if (chua(q, "dat ve", "đặt vé", "mua ve", "mua vé", "dat cho", "đặt chỗ")) {
            return "Để đặt vé: chọn phim ở trang chủ, bấm giờ chiếu, chọn ghế, chọn bắp nước (nếu muốn), xác nhận rồi thanh toán qua VNPay. Ghế chỉ giữ trong 5 phút thôi nhé.";
        }
        if (chua(q, "gia ve", "giá vé", "bao nhieu", "bao nhiêu", "ve bao nhieu")) {
            return "Giá vé tùy suất chiếu, thường từ 75.000đ đến 110.000đ. Ghế VIP cộng thêm 20.000đ so với ghế thường. Bạn bấm vào từng suất chiếu để xem giá chính xác.";
        }
        if (chua(q, "vnpay", "the test", "thẻ test", "the ngan hang", "thẻ ngân hàng")) {
            return "Bạn thanh toán qua VNPay bằng thẻ test ngân hàng NCB: số 9704198526191432198, tên NGUYEN VAN A, ngày phát hành 07/15, OTP 123456. Đây là thẻ test nên không trừ tiền thật.";
        }
        if (chua(q, "chuyen khoan", "chuyển khoản", "vietqr", "qr", "chuyen tien", "chuyển tiền")) {
            return "Khách đặt online thanh toán tự động qua VNPay. Nếu mua vé tại quầy, bạn quét mã VietQR rồi nhân viên xác nhận đã nhận tiền và in vé cho bạn.";
        }
        if (chua(q, "lich chieu", "lịch chiếu", "suat chieu", "suất chiếu", "gio chieu", "giờ chiếu", "khi nao chieu", "khi nào chiếu", "chieu luc", "chiếu lúc")) {
            return "Bạn vào trang chi tiết phim, bấm nút Xem suất chiếu để xem lịch theo ngày và rạp. Suất chiếu mới được cập nhật mỗi ngày.";
        }
        if (chua(q, "bap", "bắp", "nuoc", "nước", "do an", "đồ ăn", "mon an", "món ăn", "combo", "popcorn")) {
            return "Sau khi chọn ghế, bạn sẽ qua màn hình chọn bắp nước: bắp nhỏ 45.000đ, vừa 55.000đ, lớn 65.000đ, nước ngọt 25.000đ và 2 combo 95.000đ / 105.000đ.";
        }
        if (chua(q, "dia chi", "địa chỉ", "o dau", "ở đâu", "rap o", "rạp ở", "duong", "đường")) {
            return "Rạp Cinema có 3 cơ sở: CGV Vincom Huế (50A Hùng Vương), Lotte Cinema Huế và Cinestar Huế. Địa chỉ từng rạp hiện ngay dưới tên rạp ở mục lịch chiếu.";
        }
        if (chua(q, "mo cua", "mở cửa", "gio mo", "giờ mở", "dong cua", "đóng cửa")) {
            return "Rạp mở cửa từ 8 giờ sáng đến 11 giờ tối mỗi ngày. Suất chiếu sớm nhất lúc 9 giờ, suất muộn nhất lúc 21 giờ.";
        }
        if (chua(q, "dang ky", "đăng ký", "dang nhap", "đăng nhập", "tai khoan", "tài khoản", "quen mat khau", "quên mật khẩu")) {
            return "Bạn bấm Đăng ký ở góc phải trên cùng, nhập họ tên, email và mật khẩu là xong. Quên mật khẩu thì ra quầy vé để nhân viên hỗ trợ đặt lại.";
        }
        if (chua(q, "lien he", "liên hệ", "hotline", "so dien thoai", "số điện thoại", "goi ai", "gọi ai")) {
            return "Bạn liên hệ quầy vé tại rạp để được hỗ trợ nhanh nhất. Rạp CGV Vincom Huế: 0234 3888 888.";
        }
        // "hi" KHONG dua vao tu khoa chao hoi: "hi" nam trong chu "khi"
        // ("khi nao chieu") nen de nham sang cau chao.
        if (chua(q, "xin chao", "hello", "chao", "chào")) {
            return "Chào bạn! Bạn muốn hỏi về đặt vé, giá vé, thanh toán hay lịch chiếu? Cứ nhắn cho mình nhé.";
        }
        return cauMacDinh();
    }

    // Cau tra loi mac dinh khi khong khop chu de nao.
    private static String cauMacDinh() {
        return "Mình chưa hiểu câu này. Bạn thử hỏi: Cách đặt vé thế nào? Giá vé bao nhiêu? Thanh toán VNPay ra sao? Hoặc ra quầy vé để nhân viên hỗ trợ trực tiếp nhé.";
    }

    // Dung 1 trong cac tu khoa co xuat hien trong cau hoi khong.
    private static boolean chua(String cauHoi, String... tuKhoa) {
        for (String tu : tuKhoa) {
            if (cauHoi.contains(tu)) {
                return true;
            }
        }
        return false;
    }
}
