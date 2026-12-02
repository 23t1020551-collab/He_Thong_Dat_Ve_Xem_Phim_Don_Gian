<%-- Chi tiết 1 vé (theo ảnh mẫu 13): thẻ vé viền vàng, poster trái,
     thông tin phải, mã vé (QR Code) + tổng tiền vàng, mã QR bên dưới. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Chi tiết vé — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <h1 class="page-title-gold">THÔNG TIN VÉ ĐẶT ĐƯỢC</h1>
    <div class="card card-cinema ticket-card mx-auto p-4" style="max-width: 760px">
        <div class="row g-4">
            <div class="col-md-4">
                <%-- Model Ve khong co poster (chi co o Phim) nen dung anh mac dinh. --%>
                <img src="https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=300"
                     class="ticket-poster" alt="Poster ${ve.tenPhim}">
            </div>
            <div class="col-md-8">
                <h5 class="card-title-gold">${ve.tenPhim}</h5>
                <p class="mb-1">
                    <c:choose>
                        <c:when test="${ve.trangThaiThanhToan == 'DA_THANH_TOAN'}">
                            <span class="badge bg-success">Đã thanh toán</span>
                        </c:when>
                        <c:when test="${ve.trangThaiThanhToan == 'CHO_THANH_TOAN'}">
                            <span class="badge bg-warning text-dark">Chờ xác nhận chuyển khoản</span>
                        </c:when>
                        <c:when test="${ve.trangThaiThanhToan == 'DA_HUY'}">
                            <span class="badge bg-danger">Đã hủy</span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge bg-secondary">${ve.trangThaiThanhToan}</span>
                        </c:otherwise>
                    </c:choose>
                </p>
                <p class="mb-1"><strong>Rạp chiếu:</strong> ${ve.tenRap} &ndash; ${ve.diaChiRap}</p>
                <p class="mb-1"><strong>Suất chiếu:</strong> ${ve.ngayChieu} &middot; ${ve.gioBatDau}</p>
                <p class="mb-1"><strong>Phòng chiếu:</strong> ${ve.tenPhong}</p>
                <p class="mb-1"><strong>Số ghế:</strong> ${ve.maSoGhe}
                    <c:choose>
                        <c:when test="${ve.loaiGhe == 'VIP'}">(VIP)</c:when>
                        <c:when test="${ve.loaiGhe == 'DOI'}">(Đôi)</c:when>
                        <c:otherwise>(Thường)</c:otherwise>
                    </c:choose>
                </p>
                <p class="mb-1 text-muted">Mã hóa đơn: #${ve.maHoaDon}</p>
                <hr>
                <p class="mb-1">Mã vé (QR Code): ${ve.maVeQr}</p>
                <p class="mb-0"><strong class="text-gold">TỔNG TIỀN: <fmt:formatNumber value="${ve.giaVe}" pattern="#,##0"/> đ</strong></p>
            </div>
        </div>
        <div class="text-center mt-4">
            <div class="qr-box">
                <img class="qr-img"
                     src="${pageContext.request.contextPath}/qr-ve?maVe=${ve.maVe}"
                     alt="Mã QR vé ${ve.maVe}">
            </div>
        </div>
    </div>
    <p class="mt-4 text-center no-print">
        <button class="btn btn-gold" type="button" onclick="window.print()">&#128424; In vé</button>
        <a class="btn btn-gold" href="${pageContext.request.contextPath}/history">Về lịch sử đặt vé</a>
    </p>
</main>
<jsp:include page="/includes/footer.jsp"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
