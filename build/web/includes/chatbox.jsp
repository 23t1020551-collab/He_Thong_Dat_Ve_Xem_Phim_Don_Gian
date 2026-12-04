<%-- Chatbox hoi dap (fragment, include o cuoi navbar.jsp de co tren moi trang).
     Nut tron vang goc duoi-phai mo khung chat; JS goi GET /chatbot?q=...
     roi hien bong bong user / bot. Khong can dang nhap moi hoi duoc. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<button type="button" class="chatbox-nut" onclick="moDongChatbox()" aria-label="Hỏi đáp">&#128172;</button>
<div class="chatbox-khung" id="chatboxKhung" aria-label="Hỏi đáp Cinema">
    <div class="chatbox-tieu-de">Hỏi đáp Cinema</div>
    <div class="chatbox-tin-nhan" id="chatboxTinNhan">
        <div class="bong-bong bot">Chào bạn! Bạn muốn hỏi về đặt vé, giá vé, thanh toán hay lịch chiếu?</div>
    </div>
    <div class="chatbox-goi-y">
        <button type="button" onclick="guiCauHoiMau('Làm sao để đặt vé?')">Cách đặt vé?</button>
        <button type="button" onclick="guiCauHoiMau('Giá vé bao nhiêu?')">Giá vé?</button>
        <button type="button" onclick="guiCauHoiMau('Thanh toán VNPay thế nào?')">Thanh toán VNPay?</button>
        <button type="button" onclick="guiCauHoiMau('Hủy vé được không?')">Hủy vé?</button>
    </div>
    <div class="chatbox-nhap">
        <input type="text" id="chatboxInput" placeholder="Nhập câu hỏi..."
               aria-label="Nhập câu hỏi" autocomplete="off">
        <button type="button" onclick="guiChat()">Gửi</button>
    </div>
</div>
<script>
// An / hien khung chat khi bam nut tron vang.
function moDongChatbox() {
    document.getElementById('chatboxKhung').classList.toggle('mo');
    document.getElementById('chatboxInput').focus();
}

// Them 1 bong bong tin nhan (user hoac bot) vao khung chat.
function themBongBong(noiDung, laUser) {
    var khung = document.getElementById('chatboxTinNhan');
    var bong = document.createElement('div');
    bong.className = 'bong-bong ' + (laUser ? 'user' : 'bot');
    bong.textContent = noiDung;
    khung.appendChild(bong);
    khung.scrollTop = khung.scrollHeight;
}

// Gui cau hoi len /chatbot, hien cau tra loi tra ve.
function guiChat() {
    var oNhap = document.getElementById('chatboxInput');
    var cauHoi = oNhap.value.trim();
    if (cauHoi === '') {
        return;
    }
    oNhap.value = '';
    themBongBong(cauHoi, true);
    var ctx = '${pageContext.request.contextPath}';
    fetch(ctx + '/chatbot?q=' + encodeURIComponent(cauHoi))
        .then(function (res) { return res.json(); })
        .then(function (data) { themBongBong(data.traLoi, false); })
        .catch(function () {
            themBongBong('Xin lỗi, hiện tại mình chưa trả lời được. Bạn thử lại sau nhé.', false);
        });
}

// Bam goi y la gui luon cau do.
function guiCauHoiMau(cauHoi) {
    document.getElementById('chatboxInput').value = cauHoi;
    guiChat();
}

// Bam Enter trong o nhap thi gui (khong can bam nut Gui).
document.getElementById('chatboxInput').addEventListener('keydown', function (e) {
    if (e.key === 'Enter') {
        guiChat();
    }
});
</script>
