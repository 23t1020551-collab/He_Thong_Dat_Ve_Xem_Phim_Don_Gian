<%-- Xác nhận đặt vé (theo ảnh mẫu 08, 09): chỉ báo 3 bước, đếm ngược giữ ghế,
     2 cột — trái: thông tin khách hàng + phương thức thanh toán,
     phải: tóm tắt đơn hàng với tổng tiền vàng lớn. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Xác nhận đặt vé — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <a class="btn btn-dark-cinema mb-3" href="${pageContext.request.contextPath}/chon-ghe?maSuatChieu=${suatChieu.maSuatChieu}">&larr; Quay lại Chọn ghế</a>

    <%-- Chỉ báo 3 bước: bước 1 đã xong (thông tin lấy từ tài khoản), bước 2 đang làm. --%>
    <div class="steps mb-3">
        <span class="step done">1. Thông tin khách hàng</span><span class="step-sep"></span>
        <span class="step active">2. Thanh toán</span><span class="step-sep"></span>
        <span class="step">3. Thông tin vé phim</span>
    </div>

    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <%-- Đếm ngược thời gian giữ ghế. --%>
    <div class="countdown-bar mb-4">
        Thời gian chờ giao dịch: <strong id="dem-nguoc">05:00</strong>
    </div>
    <div id="het-gio" class="alert alert-danger" style="display:none">
        Hết thời gian giữ ghế. Vui lòng chọn lại ghế.
        <a class="alert-link" href="${pageContext.request.contextPath}/chon-ghe?maSuatChieu=${suatChieu.maSuatChieu}">Quay lại chọn ghế</a>
    </div>

    <form method="post" action="${pageContext.request.contextPath}/checkout">
        <input type="hidden" name="maSuatChieu" value="${suatChieu.maSuatChieu}">
        <div class="row g-4">
            <div class="col-md-7">
                <div class="card card-cinema p-4 h-100">
                    <h2 class="card-title-gold">THÔNG TIN KHÁCH HÀNG</h2>
                    <c:choose>
                        <c:when test="${sessionScope.banVeQuay}">
                            <div class="summary-row"><span>Họ và tên</span><strong>Khách vãng lai (mua tại quầy)</strong></div>
                            <div class="summary-row"><span>Số điện thoại</span><strong>—</strong></div>
                            <div class="summary-row"><span>Email</span><strong>—</strong></div>
                        </c:when>
                        <c:otherwise>
                            <div class="summary-row"><span>Họ và tên</span><strong>${sessionScope.user.hoTen}</strong></div>
                            <div class="summary-row"><span>Số điện thoại</span><strong>${sessionScope.user.soDienThoai}</strong></div>
                            <div class="summary-row"><span>Email</span><strong>${sessionScope.user.email}</strong></div>
                        </c:otherwise>
                    </c:choose>

                    <h2 class="card-title-gold mt-4">PHƯƠNG THỨC THANH TOÁN</h2>
                    <%-- Tiền mặt chỉ có ở bán vé tại quầy (nhân viên thu tiền trực tiếp);
                         khách đặt online chỉ được chuyển khoản. --%>
                    <c:if test="${sessionScope.banVeQuay}">
                        <label class="pay-option">
                            <input type="radio" name="phuongThuc" value="TIEN_MAT" checked>
                            Tiền mặt tại quầy
                            <span class="text-muted-cinema small d-block">Chỉ bấm xác nhận sau khi khách đã đưa đủ tiền</span>
                        </label>
                    </c:if>
                    <label class="pay-option">
                        <input type="radio" name="phuongThuc" value="CHUYEN_KHOAN"<c:if test="${empty sessionScope.banVeQuay}"> checked</c:if>>
                        <%-- Khach online thanh toan tu dong qua VNPay Sandbox;
                             ban tai quay van chuyen khoan VietQR nhu cu. --%>
                        <c:choose>
                            <c:when test="${empty sessionScope.banVeQuay}">
                                Chuyển khoản qua VNPay (Sandbox — thẻ test, không trừ tiền thật)
                                <span class="text-muted-cinema small d-block">Thanh toán tự động, đơn xác nhận ngay khi VNPay báo thành công</span>
                            </c:when>
                            <c:otherwise>
                                Chuyển khoản
                                <span class="text-muted-cinema small d-block">Quét mã VietQR ở bước sau để chuyển khoản</span>
                            </c:otherwise>
                        </c:choose>
                    </label>

                    <div class="d-flex flex-wrap gap-2 mt-3">
                        <button id="nut-xac-nhan" class="btn btn-gold" type="submit">Xác nhận thanh toán</button>
                        <a class="btn btn-ghost" href="${pageContext.request.contextPath}/chon-ghe?maSuatChieu=${suatChieu.maSuatChieu}">Quay lại chọn ghế</a>
                    </div>
                </div>
            </div>
            <div class="col-md-5">
                <div class="card card-cinema p-4 h-100">
                    <h2 class="card-title-gold">TÓM TẮT ĐƠN HÀNG</h2>
                    <div class="summary-row"><span>Phim</span><strong>${suatChieu.tenPhim}</strong></div>
                    <div class="summary-row"><span>Địa điểm</span><strong>${suatChieu.tenRap} &middot; ${suatChieu.tenPhong}</strong></div>
                    <div class="summary-row"><span>Suất chiếu</span><strong>${suatChieu.ngayChieu} &middot; ${suatChieu.gioBatDau}</strong></div>
                    <div class="summary-row"><span>Ghế đã chọn</span><strong><c:forEach var="g" items="${dsGhe}" varStatus="st">${g.maSoGhe}<c:if test="${!st.last}">, </c:if></c:forEach></strong></div>
                    <c:forEach var="g" items="${dsGhe}">
                        <c:choose>
                            <c:when test="${g.loaiGhe == 'VIP'}">
                                <c:set var="giaGhe" value="${suatChieu.giaVe + 20000}"/>
                            </c:when>
                            <c:when test="${g.loaiGhe == 'DOI'}">
                                <c:set var="giaGhe" value="${suatChieu.giaVe * 2}"/>
                            </c:when>
                            <c:otherwise>
                                <c:set var="giaGhe" value="${suatChieu.giaVe}"/>
                            </c:otherwise>
                        </c:choose>
                        <div class="summary-row"><span>Ghế ${g.maSoGhe}
                            <c:choose>
                                <c:when test="${g.loaiGhe == 'VIP'}">(VIP)</c:when>
                                <c:when test="${g.loaiGhe == 'DOI'}">(Đôi)</c:when>
                                <c:otherwise>(Thường)</c:otherwise>
                            </c:choose></span><strong><fmt:formatNumber value="${giaGhe}" pattern="#,##0"/> đ</strong></div>
                    </c:forEach>
                    <div class="summary-row"><span>Tiền vé</span><strong><fmt:formatNumber value="${tongTien}" pattern="#,##0"/> đ</strong></div>
                    <%-- Tom tat mon an da chon o man hinh chon mon an (neu co). --%>
                    <c:if test="${not empty monAnDaChon}">
                        <c:forEach var="m" items="${dsMonAn}">
                            <c:if test="${not empty monAnDaChon[m.maMonAn]}">
                                <div class="summary-row"><span>${m.tenMon} &times; ${monAnDaChon[m.maMonAn]}</span><strong><fmt:formatNumber value="${m.gia * monAnDaChon[m.maMonAn]}" pattern="#,##0"/> đ</strong></div>
                            </c:if>
                        </c:forEach>
                        <div class="summary-row"><span>Tiền bắp nước</span><strong><fmt:formatNumber value="${tienMonAn}" pattern="#,##0"/> đ</strong></div>
                    </c:if>
                    <div class="mt-3 text-gold fw-bold">Số tiền cần thanh toán:</div>
                    <div class="summary-total"><fmt:formatNumber value="${tongTien + tienMonAn}" pattern="#,##0"/> đ</div>
                    <p class="mt-2 mb-0"><a href="${pageContext.request.contextPath}/chon-mon-an">Đổi món ăn</a></p>
                </div>
            </div>
        </div>
    </form>
</main>
<jsp:include page="/includes/footer.jsp"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
// Đếm ngược từ mốc hết hạn giữ ghế do server gửi (hetHanMillis, epoch millis).
(function () {
    var hetHan = ${empty hetHanMillis ? 0 : hetHanMillis};
    var dongHo = document.getElementById('dem-nguoc');
    var hetGio = document.getElementById('het-gio');
    var nut = document.getElementById('nut-xac-nhan');
    function capNhat() {
        var con = hetHan - Date.now();
        if (con <= 0) {
            dongHo.textContent = '00:00';
            hetGio.style.display = 'block';
            nut.disabled = true;
            clearInterval(timer);
            return;
        }
        var phut = Math.floor(con / 60000);
        var giay = Math.floor((con % 60000) / 1000);
        dongHo.textContent = (phut < 10 ? '0' : '') + phut + ':' + (giay < 10 ? '0' : '') + giay;
    }
    var timer = setInterval(capNhat, 1000);
    capNhat();
})();
</script>
</body>
</html>
