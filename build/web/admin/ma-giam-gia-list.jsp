<%-- Quản lý mã giảm giá: bảng danh sách + thêm / sửa / tắt / bật lại. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Liệt kê mã giảm giá — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <h1 class="page-title-gold">Liệt kê mã giảm giá</h1>
    <div class="mb-3">
        <a class="btn btn-gold" href="${pageContext.request.contextPath}/admin/ma-giam-gia-form">Thêm mã giảm giá</a>
    </div>
    <div class="card card-cinema">
    <div class="table-responsive">
        <table class="table table-cinema">
            <thead>
                <tr>
                    <th>Mã code</th><th>Giảm</th><th>Đơn tối thiểu</th><th>Số lượng</th>
                    <th>Hiệu lực</th><th>Trạng thái</th><th></th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="m" items="${dsMa}">
                    <tr>
                        <td><strong>${m.maCode}</strong></td>
                        <td>${m.phanTramGiam}%</td>
                        <td class="text-end"><fmt:formatNumber value="${m.giaTriDonToiThieu}" pattern="#,##0"/> đ</td>
                        <td>${m.soLuong}</td>
                        <td>
                            <fmt:formatDate value="${m.ngayBatDau}" pattern="dd/MM/yyyy"/>
                            <c:if test="${not empty m.ngayKetThuc}"> - <fmt:formatDate value="${m.ngayKetThuc}" pattern="dd/MM/yyyy"/></c:if>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${m.trangThai == 1}">
                                    <span class="badge bg-warning text-dark">Đang áp dụng</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge bg-secondary">Đã tắt</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td class="text-nowrap">
                            <a class="btn btn-outline-gold btn-sm"
                               href="${pageContext.request.contextPath}/admin/ma-giam-gia-form?id=${m.maKhuyenMai}">Sửa</a>
                            <c:choose>
                                <c:when test="${m.trangThai == 1}">
                                    <a class="btn btn-danger-cinema btn-sm"
                                       href="${pageContext.request.contextPath}/admin/ma-giam-gia?action=ngung&amp;id=${m.maKhuyenMai}"
                                       onclick="return confirm('Tắt mã giảm giá này?')">Tắt</a>
                                </c:when>
                                <c:otherwise>
                                    <a class="btn btn-gold btn-sm"
                                       href="${pageContext.request.contextPath}/admin/ma-giam-gia?action=bat&amp;id=${m.maKhuyenMai}">Bật lại</a>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
    </div>
</main>
<jsp:include page="/includes/footer.jsp"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
