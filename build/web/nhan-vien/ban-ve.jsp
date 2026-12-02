<%-- Ban ve tai quay, 2 buoc giong khach dat online:
     Buoc 1 (chua chon phim): luoi poster cac phim co suat chieu tu hom nay
       tro di — khach tai quay nhin vao man hinh nay cung nhan vien de chon phim.
     Buoc 2 (da chon phim, ?maPhim=): cac suat chieu sap toi cua phim do,
       moi suat la 1 nut "Chon ghe" (POST de bat co ban quay).
     Sau do nhan vien chon ghe -> chon bap nuoc -> xac nhan -> checkout
     nhu khach (luong cu), don ghi vao tai khoan "Khach vang lai".
     Khach tra tien mat tai quay, hoac quet ma VietQR o buoc thanh toan. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<fmt:setLocale value="vi_VN"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Bán vé tại quầy — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <h1 class="page-title-gold">Bán vé tại quầy</h1>
    <c:choose>
        <%-- Buoc 2: da chon phim — hien cac suat chieu sap toi cua phim do. --%>
        <c:when test="${not empty phim}">
            <p>
                <a href="${pageContext.request.contextPath}/nhan-vien/ban-ve">&larr; Chọn phim khác</a>
            </p>
            <h2 class="section-title">${phim.tenPhim}</h2>
            <p class="text-muted">${phim.theLoai} &middot; ${phim.thoiLuong} phút</p>
            <c:choose>
                <c:when test="${empty dsSuat}">
                    <p class="text-muted">Phim này không còn suất chiếu nào từ hôm nay trở đi.</p>
                </c:when>
                <c:otherwise>
                    <p class="text-muted">Chọn suất chiếu cho khách (suất gần nhất lên trước):</p>
                    <div class="row g-3">
                        <c:forEach var="s" items="${dsSuat}">
                            <div class="col-md-6">
                                <div class="card card-cinema p-3 h-100">
                                    <div class="d-flex justify-content-between align-items-center flex-wrap gap-2">
                                        <div>
                                            <strong class="text-gold"><fmt:formatDate value="${s.ngayChieu}" pattern="EEEE, dd/MM/yyyy"/></strong><br>
                                            <span><fmt:formatDate value="${s.gioBatDau}" pattern="HH:mm"/> &middot; ${s.tenRap}, ${s.tenPhong}</span><br>
                                            <span class="text-muted">Giá vé: <fmt:formatNumber value="${s.giaVe}" pattern="#,##0"/> đ</span>
                                        </div>
                                        <form method="post" action="${pageContext.request.contextPath}/nhan-vien/ban-ve" class="m-0">
                                            <input type="hidden" name="maSuatChieu" value="${s.maSuatChieu}">
                                            <button class="btn btn-gold" type="submit">Chọn ghế</button>
                                        </form>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </c:when>
        <%-- Buoc 1: luoi poster cac phim co suat chieu tu hom nay tro di. --%>
        <c:otherwise>
            <p class="text-muted">Khách tại quầy nhìn vào màn hình này cùng nhân viên: bấm vào poster để chọn phim, rồi chọn suất chiếu, rồi chọn ghế như khách đặt online. Đơn bán tại quầy ghi vào tài khoản “Khách vãng lai” — khách trả tiền mặt tại quầy hoặc quét mã VietQR ở bước thanh toán.</p>
            <c:choose>
                <c:when test="${empty dsPhim}">
                    <p class="text-muted">Không có suất chiếu nào từ hôm nay trở đi. Nhờ quản trị thêm suất chiếu trước.</p>
                </c:when>
                <c:otherwise>
                    <div class="row g-4">
                        <c:forEach var="p" items="${dsPhim}">
                            <div class="col-6 col-md-4 col-lg-3">
                                <a class="text-decoration-none"
                                   href="${pageContext.request.contextPath}/nhan-vien/ban-ve?maPhim=${p.maPhim}">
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
                                        <div class="movie-meta">${p.theLoai} &middot; ${p.thoiLuong} phút &middot;
                                            <c:choose>
                                                <c:when test="${p.trangThai == 'DANG_CHIEU'}">Đang chiếu</c:when>
                                                <c:when test="${p.trangThai == 'SAP_CHIEU'}">Sắp chiếu</c:when>
                                                <c:otherwise>Ngừng chiếu</c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>
                                </a>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
