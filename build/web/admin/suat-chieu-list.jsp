<%-- Quản lý suất chiếu: bảng danh sách + thêm / xóa. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Quản lý suất chiếu — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <h1 class="page-title-gold">Liệt kê suất chiếu</h1>
    <div class="mb-3">
        <a class="btn btn-gold" href="${pageContext.request.contextPath}/admin/suat-chieu-form">Thêm suất chiếu</a>
    </div>
    <c:choose>
        <c:when test="${empty dsSuatChieu}">
            <p class="text-muted">Chưa có suất chiếu nào.</p>
        </c:when>
        <c:otherwise>
            <div class="card card-cinema">
            <div class="table-responsive">
                <table class="table table-cinema">
                    <thead>
                        <tr>
                            <th>ID</th><th>Phim</th><th>Ngày chiếu</th><th>Giờ</th>
                            <th>Phòng</th><th>Rạp</th><th class="text-end">Giá vé</th><th></th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="s" items="${dsSuatChieu}">
                            <tr>
                                <td>${s.maSuatChieu}</td>
                                <td>${s.tenPhim}</td>
                                <td>${s.ngayChieu}</td>
                                <td>${s.gioBatDau} &ndash; ${s.gioKetThuc}</td>
                                <td>${s.tenPhong}</td>
                                <td>${s.tenRap}</td>
                                <td class="text-end"><fmt:formatNumber value="${s.giaVe}" pattern="#,##0"/> đ</td>
                                <td>
                                    <a class="btn btn-danger-cinema btn-sm"
                                       href="${pageContext.request.contextPath}/admin/suat-chieu?action=xoa&amp;id=${s.maSuatChieu}"
                                       onclick="return confirm('Xóa suất chiếu này?')">Xóa</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
            </div>
        </c:otherwise>
    </c:choose>
</main>
<jsp:include page="/includes/footer.jsp"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
