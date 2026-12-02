<%-- Quản lý phim: bảng danh sách + thêm / sửa / ngừng chiếu. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Quản lý phim — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <h1 class="page-title-gold">Liệt kê danh sách phim</h1>
    <div class="mb-3">
        <a class="btn btn-gold" href="${pageContext.request.contextPath}/admin/movie-form">Thêm phim</a>
    </div>
    <div class="card card-cinema">
    <div class="table-responsive">
        <table class="table table-cinema">
            <thead>
                <tr>
                    <th>Poster</th><th>Tên phim</th><th>Thể loại</th><th>Thời lượng</th>
                    <th>Đạo diễn</th><th>Trạng thái</th><th></th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="p" items="${dsPhim}">
                    <tr>
                        <td>
                            <c:choose>
                                <c:when test="${not empty p.poster}">
                                    <%-- Link ngoai dung luon; file trong project thi them contextPath. --%>
                                    <c:choose>
                                        <c:when test="${fn:startsWith(p.poster, 'http')}">
                                            <img src="${p.poster}" alt="Poster ${p.tenPhim}" style="width: 48px; height: 72px; object-fit: cover; border-radius: 6px;">
                                        </c:when>
                                        <c:otherwise>
                                            <img src="${pageContext.request.contextPath}/${p.poster}" alt="Poster ${p.tenPhim}" style="width: 48px; height: 72px; object-fit: cover; border-radius: 6px;">
                                        </c:otherwise>
                                    </c:choose>
                                </c:when>
                                <c:otherwise>
                                    <img src="https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=100" alt="Poster ${p.tenPhim}" style="width: 48px; height: 72px; object-fit: cover; border-radius: 6px;">
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>${p.tenPhim}</td>
                        <td>${p.theLoai}</td>
                        <td>${p.thoiLuong} phút</td>
                        <td>${p.daoDien}</td>
                        <td>
                            <c:choose>
                                <c:when test="${p.trangThai == 'DANG_CHIEU'}">
                                    <span class="badge bg-warning text-dark">Đang chiếu</span>
                                </c:when>
                                <c:when test="${p.trangThai == 'SAP_CHIEU'}">
                                    <span class="badge bg-info text-dark">Sắp chiếu</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge bg-secondary">Ngừng chiếu</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td class="text-nowrap">
                            <a class="btn btn-outline-gold btn-sm"
                               href="${pageContext.request.contextPath}/admin/movie-form?id=${p.maPhim}">Sửa</a>
                            <c:if test="${p.trangThai == 'SAP_CHIEU'}">
                                <a class="btn btn-gold btn-sm"
                                   href="${pageContext.request.contextPath}/admin/movies?action=chieu&amp;id=${p.maPhim}">Cho chiếu</a>
                            </c:if>
                            <c:if test="${p.trangThai == 'NGUNG_CHIEU'}">
                                <a class="btn btn-gold btn-sm"
                                   href="${pageContext.request.contextPath}/admin/movies?action=chieu&amp;id=${p.maPhim}">Chiếu lại</a>
                            </c:if>
                            <c:if test="${p.trangThai != 'NGUNG_CHIEU'}">
                                <a class="btn btn-danger-cinema btn-sm"
                                   href="${pageContext.request.contextPath}/admin/movies?action=ngung&amp;id=${p.maPhim}"
                                   onclick="return confirm('Ngừng chiếu phim này?')">Ngừng chiếu</a>
                            </c:if>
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
