<%-- Trang chủ admin: chỉ lưới poster phim, chia 2 mục PHIM ĐANG CHIẾU
     (trên) và PHIM SẮP CHIẾU (dưới). Không có thanh đặt vé nhanh,
     không có thanh tìm kiếm — admin quản lý bằng menu ☰ trên navbar.
     Bấm vào poster để xem chi tiết phim (không có nút đặt vé). --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Trang chủ quản trị — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <h1 class="section-title">PHIM ĐANG CHIẾU</h1>
    <c:choose>
        <c:when test="${empty dsDangChieu}">
            <p class="text-muted">Chưa có phim đang chiếu.</p>
        </c:when>
        <c:otherwise>
            <div class="row g-4 mb-5">
                <c:forEach var="p" items="${dsDangChieu}">
                    <div class="col-6 col-md-4 col-lg-3">
                        <a class="text-decoration-none"
                           href="${pageContext.request.contextPath}/movie-detail?id=${p.maPhim}">
                            <div class="card card-cinema movie-card h-100">
                                <c:choose>
                                    <c:when test="${not empty p.poster}">
                                        <c:choose>
                                            <c:when test="${fn:startsWith(p.poster, 'http')}">
                                                <img src="${p.poster}" class="poster-img"
                                                     alt="Poster ${p.tenPhim}">
                                            </c:when>
                                            <c:otherwise>
                                                <img src="${pageContext.request.contextPath}/${p.poster}" class="poster-img"
                                                     alt="Poster ${p.tenPhim}">
                                            </c:otherwise>
                                        </c:choose>
                                    </c:when>
                                    <c:otherwise>
                                        <img src="https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=300"
                                             class="poster-img" alt="Poster ${p.tenPhim}">
                                    </c:otherwise>
                                </c:choose>
                                <div class="movie-name">${p.tenPhim}</div>
                                <div class="movie-meta">${p.theLoai} &middot; ${p.thoiLuong} phút</div>
                            </div>
                        </a>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>

    <h1 class="section-title">PHIM SẮP CHIẾU</h1>
    <c:choose>
        <c:when test="${empty dsSapChieu}">
            <p class="text-muted">Chưa có phim sắp chiếu.</p>
        </c:when>
        <c:otherwise>
            <div class="row g-4">
                <c:forEach var="p" items="${dsSapChieu}">
                    <div class="col-6 col-md-4 col-lg-3">
                        <a class="text-decoration-none"
                           href="${pageContext.request.contextPath}/movie-detail?id=${p.maPhim}">
                            <div class="card card-cinema movie-card h-100">
                                <c:choose>
                                    <c:when test="${not empty p.poster}">
                                        <c:choose>
                                            <c:when test="${fn:startsWith(p.poster, 'http')}">
                                                <img src="${p.poster}" class="poster-img"
                                                     alt="Poster ${p.tenPhim}">
                                            </c:when>
                                            <c:otherwise>
                                                <img src="${pageContext.request.contextPath}/${p.poster}" class="poster-img"
                                                     alt="Poster ${p.tenPhim}">
                                            </c:otherwise>
                                        </c:choose>
                                    </c:when>
                                    <c:otherwise>
                                        <img src="https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=300"
                                             class="poster-img" alt="Poster ${p.tenPhim}">
                                    </c:otherwise>
                                </c:choose>
                                <div class="movie-name">${p.tenPhim}</div>
                                <div class="movie-meta">${p.theLoai} &middot; ${p.thoiLuong} phút</div>
                            </div>
                        </a>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</main>
<jsp:include page="/includes/footer.jsp"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
