<%-- Đặt vé thành công (theo ảnh mẫu 12, 13): thông báo xanh + thẻ vé viền vàng,
     mỗi vé có poster, thông tin và mã QR. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Đặt vé thành công — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <div class="notice-card card card-cinema mb-4">
        <c:choose>
            <c:when test="${hoaDon.trangThaiThanhToan == 'CHO_THANH_TOAN'}">
                <h2 class="text-warning fw-bold">Thông báo</h2>
                <div class="notice-icon notice-icon--warning">&#9200;</div>
                <h1 class="text-gold">Chờ xác nhận chuyển khoản</h1>
                <p class="mb-0">Vé xem phim của bạn đã được ghi nhận. Mã hóa đơn: <strong>#${maHoaDon}</strong></p>
                <p class="text-muted">Sau khi nhân viên kiểm tra và xác nhận đã nhận tiền, đơn sẽ đổi thành Đã thanh toán trên trang Lịch sử đặt vé của bạn.</p>
            </c:when>
            <c:otherwise>
                <h2 class="text-success fw-bold">Thông báo</h2>
                <div class="notice-icon notice-icon--success">&#10003;</div>
                <h1 class="text-gold">Thanh toán thành công!</h1>
                <p class="mb-0">Vé xem phim của bạn đã được ghi nhận. Mã hóa đơn: <strong>#${maHoaDon}</strong></p>
                <p class="text-muted">Vui lòng giữ mã QR của từng vé để vào rạp.</p>
            </c:otherwise>
        </c:choose>
    </div>

    <c:if test="${laDonBanQuay and hoaDon.trangThaiThanhToan == 'DA_THANH_TOAN'}">
        <p class="text-muted text-center no-print">Đơn bán tại quầy — bấm <strong>In vé</strong> bên dưới để đưa vé giấy cho khách.</p>
    </c:if>

    <h2 class="page-title-gold">THÔNG TIN VÉ ĐẶT ĐƯỢC</h2>
    <div class="row g-4">
        <c:forEach var="v" items="${dsVe}">
            <div class="col-md-6">
                <div class="card card-cinema ticket-card h-100">
                    <div class="card-body">
                        <div class="row g-3">
                            <div class="col-4">
                                <%-- Model Ve khong co poster (chi co o Phim) nen dung anh mac dinh. --%>
                                <img src="https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=300"
                                     class="ticket-poster" alt="Poster ${v.tenPhim}">
                            </div>
                            <div class="col-8">
                                <h5 class="card-title-gold">${v.tenPhim}</h5>
                                <p class="mb-1">${v.ngayChieu} &middot; ${v.gioBatDau}</p>
                                <p class="mb-1">${v.tenPhong} &middot; ${v.tenRap}</p>
                                <p class="mb-1">${v.diaChiRap}</p>
                                <p class="mb-1">Ghế ${v.maSoGhe}
                                    <c:choose>
                                        <c:when test="${v.loaiGhe == 'VIP'}">(VIP)</c:when>
                                        <c:when test="${v.loaiGhe == 'DOI'}">(Đôi)</c:when>
                                        <c:otherwise>(Thường)</c:otherwise>
                                    </c:choose>
                                </p>
                                <p class="mb-1">Giá: <span class="text-gold"><fmt:formatNumber value="${v.giaVe}" pattern="#,##0"/> đ</span></p>
                                <p class="mb-0 text-muted">Mã vé (QR Code): ${v.maVeQr}</p>
                            </div>
                        </div>
                        <div class="text-center mt-3">
                            <div class="qr-box">
                                <img class="qr-img"
                                     src="${pageContext.request.contextPath}/qr-ve?maVe=${v.maVe}"
                                     alt="Mã QR vé ${v.maVe}">
                            </div>
                        </div>
                        <p class="mt-2 mb-0 text-center">
                            <a href="${pageContext.request.contextPath}/chi-tiet-ve?id=${v.maVe}">Xem chi tiết vé</a>
                        </p>
                    </div>
                </div>
            </div>
        </c:forEach>
    </div>

    <c:if test="${not empty dsMonAn}">
        <h2 class="page-title-gold mt-4">BẮP NƯỚC &amp; ĐỒ ĂN KÈM</h2>
        <div class="card card-cinema p-4">
            <c:forEach var="c" items="${dsMonAn}">
                <div class="summary-row"><span>${c.tenMon} &times; ${c.soLuong}</span><strong><fmt:formatNumber value="${c.thanhTien}" pattern="#,##0"/> đ</strong></div>
            </c:forEach>
            <div class="summary-row"><span>Tiền bắp nước</span><strong><fmt:formatNumber value="${tongTienMonAn}" pattern="#,##0"/> đ</strong></div>
        </div>
    </c:if>

    <p class="mt-4 text-center no-print">
        <c:if test="${hoaDon.trangThaiThanhToan == 'DA_THANH_TOAN'}">
            <button class="btn btn-gold" type="button" onclick="window.print()">&#128424; In vé</button>
        </c:if>
        <c:choose>
            <c:when test="${laDonBanQuay}">
                <a class="btn btn-ghost" href="${pageContext.request.contextPath}/nhan-vien/home">Về trang nhân viên</a>
            </c:when>
            <c:otherwise>
                <a class="btn btn-gold" href="${pageContext.request.contextPath}/history">Xem lịch sử đặt vé</a>
                <a class="btn btn-ghost" href="${pageContext.request.contextPath}/movies">Về trang chủ</a>
            </c:otherwise>
        </c:choose>
    </p>
</main>
<jsp:include page="/includes/footer.jsp"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
