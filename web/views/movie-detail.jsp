<%-- Chi tiết phim (theo ảnh mẫu 04, 05): thẻ lớn chứa poster + thông tin,
     tiêu đề vàng in hoa, badge, info-row; lịch chiếu nhóm theo ngày,
     mỗi suất là nút giờ. Hiển thị tất cả suất trong ${suatChieu}. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- Ngôn ngữ Việt cho tên thứ (Thứ Hai... Chủ Nhật) và dấu phân cách số kiểu Việt (90.000). --%>
<fmt:setLocale value="vi_VN"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${movie.tenPhim} — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <a class="btn btn-dark-cinema mb-3" href="${pageContext.request.contextPath}/movies">&larr; Quay lại Trang chủ</a>

    <div class="card card-cinema p-4 mb-4">
        <div class="row g-4">
            <div class="col-md-4">
                <c:choose>
                    <c:when test="${not empty movie.poster}">
                        <%-- Link ngoai dung luon; file trong project thi them contextPath. --%>
                        <c:choose>
                            <c:when test="${fn:startsWith(movie.poster, 'http')}">
                                <img src="${movie.poster}" class="detail-poster" alt="Poster ${movie.tenPhim}">
                            </c:when>
                            <c:otherwise>
                                <img src="${pageContext.request.contextPath}/${movie.poster}" class="detail-poster" alt="Poster ${movie.tenPhim}">
                            </c:otherwise>
                        </c:choose>
                    </c:when>
                    <c:otherwise>
                        <img src="https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=600"
                             class="detail-poster" alt="Poster ${movie.tenPhim}">
                    </c:otherwise>
                </c:choose>
            </div>
            <div class="col-md-8">
                <h1 class="movie-title">${movie.tenPhim}</h1>
                <div class="d-flex flex-wrap gap-2 my-3">
                    <span class="badge-cinema">${movie.thoiLuong} phút</span>
                    <c:if test="${not empty movie.ngayKhoiChieu}">
                        <span class="badge-cinema">Khởi chiếu: <fmt:formatDate value="${movie.ngayKhoiChieu}" pattern="dd/MM/yyyy"/></span>
                    </c:if>
                    <c:if test="${not empty movie.gioiHanTuoi}">
                        <span class="badge-cinema">T${movie.gioiHanTuoi}</span>
                    </c:if>
                    <%-- Diem trung binh that tu bang danh_gia (0 luot thi ghi nhan,
                         khong bia so diem ao). --%>
                    <c:choose>
                        <c:when test="${soLuotDanhGia > 0}">
                            <span class="badge-cinema">★ <fmt:formatNumber value="${diemTrungBinh}" pattern="0.0"/> (${soLuotDanhGia} đánh giá)</span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge-cinema">★ Chưa có đánh giá</span>
                        </c:otherwise>
                    </c:choose>
                    <c:choose>
                        <c:when test="${movie.trangThai == 'DANG_CHIEU'}">
                            <span class="badge-cinema">Đang chiếu</span>
                        </c:when>
                        <c:when test="${movie.trangThai == 'SAP_CHIEU'}">
                            <span class="badge-cinema">Sắp chiếu</span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge-cinema">Ngừng chiếu</span>
                        </c:otherwise>
                    </c:choose>
                </div>
                <%-- Chi hien dong co du lieu (tranh dong trong khi dao dien/dien vien NULL). --%>
                <c:if test="${not empty movie.quocGia}">
                <div class="info-row">
                    <span class="info-label">Quốc gia:</span>
                    <span class="info-value">${movie.quocGia}</span>
                </div>
                </c:if>
                <div class="info-row">
                    <span class="info-label">Thể loại:</span>
                    <span class="info-value">${movie.theLoai}</span>
                </div>
                <c:if test="${not empty movie.daoDien}">
                <div class="info-row">
                    <span class="info-label">Đạo diễn:</span>
                    <span class="info-value">${movie.daoDien}</span>
                </div>
                </c:if>
                <c:if test="${not empty movie.dienVien}">
                <div class="info-row">
                    <span class="info-label">Diễn viên:</span>
                    <span class="info-value">${movie.dienVien}</span>
                </div>
                </c:if>
                <c:if test="${not empty movie.moTa}">
                    <p class="mt-3 mb-3">${movie.moTa}</p>
                </c:if>
                <div class="d-flex flex-wrap gap-2 mt-3">
                    <%-- Nut vang bat/tat muc LICH CHIEU ben duoi (mac dinh an, xem ham hienLichChieu). --%>
                    <%-- Nut dat ve (xem suat chieu) chi hien cho khach; admin khong dat ve. --%>
                    <c:if test="${sessionScope.user.vaiTro != 'ADMIN'}">
                    <button type="button" class="btn btn-gold" id="btn-xem-suat-chieu"
                            onclick="hienLichChieu()">${param.xem == '1' ? 'Ẩn lịch chiếu' : 'Xem suất chiếu'}</button>
                    </c:if>
                    <c:if test="${not empty movie.trailer}">
                        <a class="btn btn-outline-gold" href="${movie.trailer}" target="_blank"
                           rel="noopener">Xem trailer</a>
                    </c:if>
                </div>
            </div>
        </div>
    </div>

    <%-- Muc LICH CHIEU mac dinh AN, chi hien khi bam nut vang ben tren.
         Sau khi bam nut loc ngay (trang tai lai voi ?xem=1) thi giu nguyen trang thai mo. --%>
    <c:if test="${sessionScope.user.vaiTro != 'ADMIN'}">
    <div id="lich-chieu"<c:if test="${param.xem != '1'}"> style="display:none"</c:if>>
    <h2 class="section-title">LỊCH CHIẾU</h2>
    <%-- Nut ngay (nhu anh mau 05): "Tat ca" + tung ngay co suat chieu, bam de loc danh sach ben duoi. --%>
    <c:if test="${not empty dsNgay}">
        <div class="d-flex flex-wrap gap-2 mb-4">
            <a class="showtime-date ${empty ngayChon ? 'active' : ''}"
               href="${pageContext.request.contextPath}/movie-detail?id=${movie.maPhim}&xem=1">Tất cả</a>
            <c:forEach var="n" items="${dsNgay}">
                <a class="showtime-date ${n == ngayChon ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/movie-detail?id=${movie.maPhim}&ngay=${n}&xem=1"><fmt:formatDate value="${n}" pattern="EEEE - dd/MM"/></a>
            </c:forEach>
        </div>
    </c:if>
    <c:choose>
        <c:when test="${empty suatChieu}">
            <p class="text-muted-cinema">Chưa có suất chiếu.</p>
        </c:when>
        <c:otherwise>
            <%-- Nhom suat theo ngay roi theo rap (danh sach da sap xep ngay, rap, gio o DAO). --%>
            <c:set var="ngayHienTai" value=""/>
            <c:set var="rapHienTai" value=""/>
            <c:forEach var="s" items="${suatChieu}">
                <c:if test="${s.ngayChieu != ngayHienTai or s.tenRap != rapHienTai}">
                    <c:if test="${rapHienTai != ''}"></div></div></c:if>
                    <c:if test="${s.ngayChieu != ngayHienTai}">
                        <c:set var="ngayHienTai" value="${s.ngayChieu}"/>
                        <p class="mt-3 mb-2"><strong>Ngày <fmt:formatDate value="${s.ngayChieu}" pattern="dd/MM/yyyy"/></strong></p>
                    </c:if>
                    <c:set var="rapHienTai" value="${s.tenRap}"/>
                    <div class="card card-cinema p-3 mb-4">
                        <div class="mb-2"><strong class="text-gold">${s.tenRap}</strong>
                            <c:if test="${not empty s.diaChi}">
                                <div class="text-muted-cinema small">${s.diaChi}</div>
                            </c:if>
                        </div>
                        <div>
                </c:if>
                <a class="showtime-btn"
                   href="${pageContext.request.contextPath}/chon-ghe?maSuatChieu=${s.maSuatChieu}"><fmt:formatDate value="${s.gioBatDau}" pattern="HH:mm"/><small>${s.tenPhong} &middot; <fmt:formatNumber value="${s.giaVe}" pattern="#,##0"/> đ</small></a>
            </c:forEach>
            <c:if test="${rapHienTai != ''}"></div></div></c:if>
        </c:otherwise>
    </c:choose>
    </div>
    </c:if>

    <%-- Muc DANH GIA: liet ke danh gia cua phim (moi nhat len truoc).
         Form gui danh gia chi hien cho KHACH_HANG da dang nhap; moi tai khoan
         danh gia 1 phim toi da 1 lan (danh gia lai se cap nhat ban cu).
         Khach chua dang nhap thay dong moi dang nhap; ADMIN / NHAN_VIEN
         khong thay form (khong danh gia). --%>
    <h2 class="section-title mt-4">ĐÁNH GIÁ</h2>
    <c:choose>
        <c:when test="${empty dsDanhGia}">
            <p class="text-muted-cinema">Chưa có đánh giá nào cho phim này.</p>
        </c:when>
        <c:otherwise>
            <c:forEach var="dg" items="${dsDanhGia}">
                <div class="card card-cinema p-3 mb-3">
                    <div class="d-flex flex-wrap gap-2 align-items-center">
                        <strong class="text-gold">${dg.soSao}/5 ★</strong>
                        <strong>${dg.hoTen}</strong>
                        <span class="text-muted-cinema small"><fmt:formatDate value="${dg.ngayDanhGia}" pattern="dd/MM/yyyy HH:mm"/></span>
                    </div>
                    <p class="mb-0 mt-2">${dg.noiDung}</p>
                </div>
            </c:forEach>
        </c:otherwise>
    </c:choose>
    <c:choose>
        <c:when test="${not empty sessionScope.user and sessionScope.user.vaiTro == 'KHACH_HANG'}">
            <div class="card card-cinema p-3">
                <form method="post" action="${pageContext.request.contextPath}/danh-gia">
                    <input type="hidden" name="maPhim" value="${movie.maPhim}">
                    <div class="row g-2 align-items-end">
                        <div class="col-md-3">
                            <label class="form-label form-label-cinema" for="dg-sao">Số sao</label>
                            <select class="form-select form-select-cinema" id="dg-sao" name="soSao">
                                <option value="5" selected>5 sao — Rất hay</option>
                                <option value="4">4 sao — Hay</option>
                                <option value="3">3 sao — Bình thường</option>
                                <option value="2">2 sao — Dở</option>
                                <option value="1">1 sao — Rất dở</option>
                            </select>
                        </div>
                        <div class="col-md-7">
                            <label class="form-label form-label-cinema" for="dg-nd">Nhận xét của bạn</label>
                            <textarea class="form-control form-control-cinema" id="dg-nd" name="noiDung"
                                      rows="2" maxlength="500" required
                                      placeholder="Viết cảm nhận của bạn về phim này..."></textarea>
                        </div>
                        <div class="col-md-2">
                            <button class="btn btn-gold w-100" type="submit">Gửi đánh giá</button>
                        </div>
                    </div>
                </form>
            </div>
        </c:when>
        <c:when test="${empty sessionScope.user}">
            <p class="text-muted-cinema">Đăng nhập để đánh giá phim này.
                <a href="${pageContext.request.contextPath}/login">Đăng nhập</a></p>
        </c:when>
    </c:choose>
</main>
<jsp:include page="/includes/footer.jsp"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
// An/hien muc LICH CHIEU khi bam nut vang "Xem suat chieu" (mac dinh an).
// Bam lan 1: hien muc lich chieu va cuon toi; bam lan nua: an di.
function hienLichChieu() {
    var box = document.getElementById('lich-chieu');
    var btn = document.getElementById('btn-xem-suat-chieu');
    if (box.style.display === 'none') {
        box.style.display = 'block';
        btn.textContent = 'Ẩn lịch chiếu';
        box.scrollIntoView({behavior: 'smooth'});
    } else {
        box.style.display = 'none';
        btn.textContent = 'Xem suất chiếu';
    }
}
</script>
</body>
</html>
