<%-- Trang chờ chuyển khoản: hiện mã VietQR để khách quét bằng app ngân hàng.
     Số tiền + nội dung đã điền sẵn trong mã (nội dung "DATVE<mã HĐ>" để
     nhân viên đối soát). Tiền chỉ trừ khi khách bấm xác nhận trong app
     ngân hàng; trang này chỉ hiển thị mã. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Chuyển khoản — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <div class="card card-cinema mx-auto p-4 text-center" style="max-width: 560px">
        <h1 class="page-title-gold">Quét mã để chuyển khoản</h1>
        <%-- Thong bao khi thanh toan VNPay that bai roi quay ve day (param ?loi=...). --%>
        <c:if test="${not empty param.loi}">
            <div class="alert alert-danger text-start"><c:out value="${param.loi}"/></div>
        </c:if>
        <c:choose>
            <c:when test="${laDonBanQuay}">
                <p class="text-muted">Đơn bán tại quầy, mã hóa đơn: <strong>#${hoaDon.maHoaDon}</strong>.
                    Cho khách quét mã bên dưới, thấy tiền về tài khoản ngân hàng của rạp
                    (nội dung <strong>${noiDungCk}</strong>) rồi bấm “Đã nhận được tiền” để in vé.</p>
            </c:when>
            <c:otherwise>
                <p class="text-muted">Đơn của bạn đã được ghi nhận, mã hóa đơn: <strong>#${hoaDon.maHoaDon}</strong>.
                    Vui lòng chuyển khoản đúng số tiền và nội dung bên dưới để nhân viên đối soát.</p>
            </c:otherwise>
        </c:choose>

        <div class="qr-box mx-auto mb-3">
            <img class="qr-img" src="${qrUrl}" alt="Mã VietQR chuyển khoản">
        </div>

        <div class="text-start mx-auto" style="max-width: 420px">
            <p class="mb-1"><strong>Ngân hàng:</strong> ${tenNganHang}</p>
            <p class="mb-1"><strong>Số tài khoản:</strong> ${soTaiKhoan}</p>
            <p class="mb-1"><strong>Chủ tài khoản:</strong> ${tenTaiKhoan}</p>
            <p class="mb-1"><strong>Số tiền:</strong> <span class="text-gold fw-bold"><fmt:formatNumber value="${hoaDon.tongTien}" pattern="#,##0"/> đ</span></p>
            <p class="mb-1"><strong>Nội dung chuyển khoản:</strong> <span class="text-gold fw-bold">${noiDungCk}</span></p>
        </div>

        <c:choose>
            <c:when test="${laDonBanQuay}">
                <p class="text-muted-cinema small mt-3">Chỉ bấm “Đã nhận được tiền” khi đã thấy tiền về tài khoản ngân hàng của rạp.
                    Đơn sẽ đổi thành <strong>Đã thanh toán</strong> rồi sang trang in vé cho khách.</p>

                <div class="d-flex flex-wrap gap-2 justify-content-center mt-3">
                    <a class="btn btn-gold"
                       href="${pageContext.request.contextPath}/cho-chuyen-khoan?action=xac-nhan&maHoaDon=${hoaDon.maHoaDon}"
                       onclick="return confirm('Đã nhận đủ ${hoaDon.tongTien} đ cho đơn #${hoaDon.maHoaDon}?')">Đã nhận được tiền — Xác nhận &amp; in vé</a>
                    <a class="btn btn-ghost" href="${pageContext.request.contextPath}/nhan-vien/home">Về trang nhân viên</a>
                </div>
            </c:when>
            <c:otherwise>
                <p class="text-muted-cinema small mt-3">Sau khi chuyển khoản, nhân viên sẽ kiểm tra và xác nhận.
                    Đơn sẽ đổi thành <strong>Đã thanh toán</strong> trên trang Lịch sử đặt vé của bạn.</p>

                <div class="d-flex flex-wrap gap-2 justify-content-center mt-3">
                    <a class="btn btn-gold" href="${pageContext.request.contextPath}/thanh-cong?maHoaDon=${hoaDon.maHoaDon}">Tôi đã chuyển khoản</a>
                    <a class="btn btn-ghost" href="${pageContext.request.contextPath}/history">Xem lịch sử đặt vé</a>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</main>
<jsp:include page="/includes/footer.jsp"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
