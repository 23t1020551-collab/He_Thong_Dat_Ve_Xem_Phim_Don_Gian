<%-- Quản lý món ăn: bảng danh sách + thêm / sửa / ngừng bán / bán lại. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Liệt kê danh mục món ăn — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <h1 class="page-title-gold">Liệt kê danh mục món ăn</h1>
    <div class="mb-3">
        <a class="btn btn-gold" href="${pageContext.request.contextPath}/admin/mon-an-form">Thêm món ăn</a>
    </div>
    <div class="card card-cinema">
    <div class="table-responsive">
        <table class="table table-cinema">
            <thead>
                <tr>
                    <th>Ảnh</th><th>Tên món</th><th>Giá</th><th>Tồn kho</th>
                    <th>Trạng thái</th><th></th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="m" items="${dsMonAn}">
                    <tr>
                        <td>
                            <c:choose>
                                <c:when test="${not empty m.hinhAnh}">
                                    <img src="${m.hinhAnh}" alt="Ảnh ${m.tenMon}" style="width: 64px; height: 48px; object-fit: cover; border-radius: 6px;">
                                </c:when>
                                <c:otherwise>
                                    <img src="https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=200" alt="Ảnh ${m.tenMon}" style="width: 64px; height: 48px; object-fit: cover; border-radius: 6px;">
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>${m.tenMon}</td>
                        <td class="text-end"><fmt:formatNumber value="${m.gia}" pattern="#,##0"/> đ</td>
                        <td>${m.soLuong}</td>
                        <td>
                            <c:choose>
                                <c:when test="${m.trangThai == 1}">
                                    <span class="badge bg-warning text-dark">Đang bán</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge bg-secondary">Ngừng bán</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td class="text-nowrap">
                            <a class="btn btn-outline-gold btn-sm"
                               href="${pageContext.request.contextPath}/admin/mon-an-form?id=${m.maMonAn}">Sửa</a>
                            <c:choose>
                                <c:when test="${m.trangThai == 1}">
                                    <a class="btn btn-danger-cinema btn-sm"
                                       href="${pageContext.request.contextPath}/admin/mon-an?action=ngung&amp;id=${m.maMonAn}"
                                       onclick="return confirm('Ngừng bán món này?')">Ngừng bán</a>
                                </c:when>
                                <c:otherwise>
                                    <a class="btn btn-gold btn-sm"
                                       href="${pageContext.request.contextPath}/admin/mon-an?action=ban&amp;id=${m.maMonAn}">Bán lại</a>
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
