<%-- Trang chủ: thanh tìm kiếm + lưới poster phim.
     Hiển thị tất cả phim trong ${dsPhim} (không lọc theo ngày). --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Trang chủ — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <%-- Thanh dat ve nhanh chi hien cho khach (admin khong dat ve). --%>
    <c:if test="${sessionScope.user.vaiTro != 'ADMIN'}">
    <%-- Thanh dat ve nhanh (nhu anh demo): chon rap -> phim -> ngay -> suat chieu -> Dat ve.
         Doi 1 o chon thi form tu gui lai (onchange) de nap danh sach o ke tiep. --%>
    <form class="filter-bar row g-2 mb-4" method="get"
          action="${pageContext.request.contextPath}/movies">
        <input type="hidden" name="q" value="${tuKhoa}">
        <input type="hidden" name="theLoai" value="${theLoaiChon}">
        <div class="col-md-3">
            <select class="form-select form-select-cinema" name="maRap" onchange="this.form.submit()">
                <option value="0">Chọn rạp</option>
                <c:forEach var="r" items="${dsRap}">
                    <option value="${r.maRap}" ${r.maRap == rapChon ? 'selected' : ''}>${r.tenRap}</option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-3">
            <select class="form-select form-select-cinema" name="maPhim" onchange="this.form.submit()">
                <option value="0">Chọn phim</option>
                <c:forEach var="p" items="${dsPhimNhanh}">
                    <option value="${p.maPhim}" ${p.maPhim == maPhimChon ? 'selected' : ''}>${p.tenPhim}</option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-2">
            <select class="form-select form-select-cinema" name="ngay" onchange="this.form.submit()">
                <option value="">Chọn ngày</option>
                <c:forEach var="n" items="${dsNgay}">
                    <option value="${n}" ${n == ngayChon ? 'selected' : ''}><fmt:formatDate value="${n}" pattern="dd/MM/yyyy"/></option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-2">
            <select class="form-select form-select-cinema" name="maSuatChieu">
                <option value="0">Chọn suất chiếu</option>
                <c:forEach var="s" items="${dsSuat}">
                    <option value="${s.maSuatChieu}" ${s.maSuatChieu == suatChon ? 'selected' : ''}><fmt:formatDate value="${s.gioBatDau}" pattern="HH:mm"/> - ${s.tenPhong}</option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-2">
            <button class="btn btn-gold w-100" type="submit" name="datVe" value="1">Đặt vé</button>
        </div>
    </form>
    <c:if test="${not empty thongBao}">
        <p class="field-error">${thongBao}</p>
    </c:if>
    <p class="text-muted-cinema small mb-4">Chọn rạp, phim, ngày, suất chiếu theo thứ tự nào cũng được, rồi bấm Đặt vé.</p>
    </c:if>

    <h1 class="section-title">PHIM ĐANG CHIẾU</h1>

    <%-- Thanh tìm kiếm: từ khóa + lọc thể loại. --%>
    <form class="filter-bar row g-2 mb-4" method="get"
          action="${pageContext.request.contextPath}/movies">
        <div class="col-md-7">
            <input class="form-control form-control-cinema" type="search" name="q"
                   placeholder="Tìm tên phim..." value="${tuKhoa}">
        </div>
        <div class="col-md-3">
            <select class="form-select form-select-cinema" name="theLoai">
                <option value="">Tất cả thể loại</option>
                <c:forEach var="tl" items="${dsTheLoai}">
                    <option value="${tl}" ${tl == theLoaiChon ? 'selected' : ''}>${tl}</option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-2">
            <button class="btn btn-gold w-100" type="submit">Tìm kiếm</button>
        </div>
    </form>

    <c:choose>
        <c:when test="${empty dsPhim}">
            <p class="text-muted">Không tìm thấy phim nào.</p>
        </c:when>
        <c:otherwise>
            <div class="row g-4">
                <c:forEach var="p" items="${dsPhim}">
                    <div class="col-6 col-md-4 col-lg-3">
                        <a class="text-decoration-none"
                           href="${pageContext.request.contextPath}/movie-detail?id=${p.maPhim}">
                            <div class="card card-cinema movie-card h-100">
                                <%-- Poster thật nếu có, không thì ảnh mặc định (khung 2:3 cố định). --%>
                                <c:choose>
                                    <c:when test="${not empty p.poster}">
                                        <%-- Poster la link ngoai (http...) thi dung luon; poster la file
                                             trong project (assets/...) thi them contextPath vao truoc
                                             de chay dung du app chay o context nao. --%>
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
</main>
<jsp:include page="/includes/footer.jsp"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
