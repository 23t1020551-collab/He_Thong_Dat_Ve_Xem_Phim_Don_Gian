<%-- Lịch sử đặt vé (theo ảnh mẫu 15): sidebar tài khoản bên trái,
     bảng giao dịch bên phải, tiêu đề vàng, nút "Xem vé" vàng. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Lịch sử đặt vé — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <a class="btn btn-dark-cinema mb-3" href="${pageContext.request.contextPath}/movies">&larr; Quay lại Trang chủ</a>
    <div class="row g-4">
        <div class="col-md-3">
            <div class="card card-cinema h-100">
                <div class="account-sidebar">
                    <a href="${pageContext.request.contextPath}/profile">Thông tin cá nhân</a>
                    <a class="active" href="${pageContext.request.contextPath}/history">Lịch sử giao dịch</a>
                    <hr>
                    <a class="link-danger-cinema" href="${pageContext.request.contextPath}/logout">Đăng xuất</a>
                </div>
            </div>
        </div>
        <div class="col-md-9">
            <div class="card card-cinema p-4 h-100">
                <h1 class="card-title-gold">Lịch sử giao dịch</h1>
                <c:choose>
                    <c:when test="${empty dsVe}">
                        <p class="text-muted">Bạn chưa đặt vé nào.
                            <a href="${pageContext.request.contextPath}/movies">Đặt vé ngay</a>
                        </p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-cinema">
                                <thead>
                                    <tr>
                                        <th>Phim</th><th>Ngày chiếu</th><th>Giờ</th>
                                        <th>Phòng</th><th>Ghế</th>
                                        <th class="text-end">Giá</th><th>Mã hóa đơn</th><th>Trạng thái</th><th></th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="v" items="${dsVe}">
                                        <tr>
                                            <td>${v.tenPhim}</td>
                                            <td>${v.ngayChieu}</td>
                                            <td>${v.gioBatDau}</td>
                                            <td>${v.tenPhong}</td>
                                            <td>${v.maSoGhe}</td>
                                            <td class="text-end"><fmt:formatNumber value="${v.giaVe}" pattern="#,##0"/> đ</td>
                                            <td>#${v.maHoaDon}</td>
                                            <td>
                                                <%-- "Thông báo" trạng thái đơn: nhan vien xac nhan
                                                     da nhan tien thi doi tu Cho xac nhan -> Da thanh toan. --%>
                                                <c:choose>
                                                    <c:when test="${v.trangThaiThanhToan == 'DA_THANH_TOAN'}">
                                                        <span class="badge bg-success">Đã thanh toán</span>
                                                    </c:when>
                                                    <c:when test="${v.trangThaiThanhToan == 'CHO_THANH_TOAN'}">
                                                        <span class="badge bg-warning text-dark">Chờ xác nhận</span>
                                                    </c:when>
                                                    <c:when test="${v.trangThaiThanhToan == 'DA_HUY'}">
                                                        <span class="badge bg-danger">Đã hủy</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-secondary">${v.trangThaiThanhToan}</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-nowrap">
                                                <c:if test="${v.trangThaiThanhToan == 'CHO_THANH_TOAN'}">
                                                    <a class="btn btn-gold btn-sm"
                                                       href="${pageContext.request.contextPath}/cho-chuyen-khoan?maHoaDon=${v.maHoaDon}">Thanh toán</a>
                                                </c:if>
                                                <a class="btn btn-gold btn-sm"
                                                   href="${pageContext.request.contextPath}/chi-tiet-ve?id=${v.maVe}">Xem vé</a>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</main>
<jsp:include page="/includes/footer.jsp"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
