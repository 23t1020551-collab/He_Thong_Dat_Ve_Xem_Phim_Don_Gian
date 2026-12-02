<%-- Chọn ghế (theo ảnh mẫu 06): thẻ lớn, tiêu đề giữa, thanh "Màn hình",
     lưới ghế nhóm theo hàng (ký tự đầu của maSoGhe: A, B, C...).
     Ghế định danh bằng maGhe (maSoGhe bị trùng trong DB, chỉ dùng để hiển thị).
     THUONG trắng, VIP vàng, DOI viền vàng đậm, đã bán xám (khóa),
     đang giữ (người khác) cam (khóa), ghế của tôi xanh lá (chọn sẵn).
     Giữ ghế 5 phút chỉ bắt đầu khi bấm "Tiếp tục" (giữ ở server), nên trang
     này không có thanh đếm ngược — đếm ngược hiện ở trang xác nhận. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Chọn ghế — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <a class="btn btn-dark-cinema mb-3" href="${pageContext.request.contextPath}/movie-detail?id=${suatChieu.maPhim}">&larr; Quay lại Lịch chiếu</a>

    <div class="card card-cinema p-4">
        <h1 class="section-title section-title--center text-center">CHỌN GHẾ &ndash; ${suatChieu.tenPhong}</h1>
        <p class="text-center text-muted-cinema">
            ${suatChieu.tenPhim} &middot; ${suatChieu.ngayChieu} &middot; ${suatChieu.gioBatDau} &ndash; ${suatChieu.gioKetThuc}
            &middot; ${suatChieu.tenRap}
        </p>

        <form method="post" action="${pageContext.request.contextPath}/chon-ghe">
            <input type="hidden" name="maSuatChieu" value="${suatChieu.maSuatChieu}">

            <div class="seat-map">
                <div class="screen-bar">MÀN HÌNH</div>
                <c:set var="hangHienTai" value=""/>
                <c:forEach var="g" items="${dsGhe}">
                    <c:set var="hang" value="${fn:substring(g.maSoGhe, 0, 1)}"/>
                    <%-- Sang hàng mới: đóng hàng cũ, mở hàng mới. --%>
                    <c:if test="${hang != hangHienTai}">
                        <c:if test="${hangHienTai != ''}"></div></c:if>
                        <div class="seat-row"><span class="seat-row-label">${hang}</span>
                        <c:set var="hangHienTai" value="${hang}"/>
                    </c:if>

                    <%-- Lớp theo loại ghế. --%>
                    <c:set var="lopGhe" value="seat"/>
                    <c:if test="${g.loaiGhe == 'VIP'}">
                        <c:set var="lopGhe" value="${lopGhe} seat-vip"/>
                    </c:if>
                    <c:if test="${g.loaiGhe == 'DOI'}">
                        <c:set var="lopGhe" value="${lopGhe} seat-couple"/>
                    </c:if>
                    <%-- Giá từng ghế (đưa vào data-gia để JS tính tạm tổng tiền). --%>
                    <c:choose>
                        <c:when test="${g.loaiGhe == 'VIP'}">
                            <c:set var="giaGhe" value="${suatChieu.giaVe + 20000}"/>
                        </c:when>
                        <c:when test="${g.loaiGhe == 'DOI'}">
                            <c:set var="giaGhe" value="${suatChieu.giaVe * 2}"/>
                        </c:when>
                        <c:otherwise>
                            <c:set var="giaGhe" value="${suatChieu.giaVe}"/>
                        </c:otherwise>
                    </c:choose>
                    <%-- Trạng thái ghế: đã bán / của tôi / đang giữ / trống. --%>
                    <c:set var="ttGhe" value=""/>
                    <c:set var="voHieu" value=""/>
                    <c:set var="chonSan" value=""/>
                    <c:choose>
                        <c:when test="${gheDaBan.contains(g.maGhe)}">
                            <c:set var="ttGhe" value=" seat-sold"/>
                            <c:set var="voHieu" value="disabled"/>
                        </c:when>
                        <c:when test="${gheCuaToi.contains(g.maGhe)}">
                            <c:set var="ttGhe" value=" seat-mine"/>
                            <c:set var="chonSan" value="checked"/>
                        </c:when>
                        <c:when test="${gheDangGiu.contains(g.maGhe)}">
                            <c:set var="ttGhe" value=" seat-held"/>
                            <c:set var="voHieu" value="disabled"/>
                        </c:when>
                    </c:choose>

                    <label class="${lopGhe}${ttGhe}">
                        <input type="checkbox" name="ghe" value="${g.maGhe}"
                               data-gia="${giaGhe}" ${voHieu} ${chonSan}>
                        <span class="seat-box">${g.maSoGhe}</span>
                    </label>
                </c:forEach>
                <c:if test="${hangHienTai != ''}"></div></c:if>
            </div>

            <%-- Chú thích màu ghế (giá lấy từ giá vé thật của suất chiếu). --%>
            <div class="seat-legend mt-4">
                <span><span class="swatch swatch-normal"></span>Ghế thường (<fmt:formatNumber value="${suatChieu.giaVe}" pattern="#,##0"/> đ)</span>
                <span><span class="swatch swatch-vip"></span>Ghế VIP (<fmt:formatNumber value="${suatChieu.giaVe + 20000}" pattern="#,##0"/> đ)</span>
                <span><span class="swatch swatch-couple"></span>Ghế đôi (<fmt:formatNumber value="${suatChieu.giaVe * 2}" pattern="#,##0"/> đ)</span>
                <span><span class="swatch swatch-selected"></span>Ghế đang chọn</span>
                <span><span class="swatch swatch-mine"></span>Ghế của tôi</span>
                <span><span class="swatch swatch-held"></span>Đang giữ</span>
                <span><span class="swatch swatch-sold"></span>Đã bán</span>
            </div>

            <div class="seat-summary">
                <div>Ghế đã chọn: <strong id="ten-ghe-chon" class="text-gold">Chưa chọn</strong></div>
                <div class="d-flex align-items-center gap-3">
                    <div>Tổng tiền: <strong class="text-gold" id="tam-tinh">0 đ</strong></div>
                    <button class="btn btn-gold" type="submit">Tiếp tục</button>
                </div>
            </div>
        </form>
    </div>
</main>
<jsp:include page="/includes/footer.jsp"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
// Tô màu ghế đang chọn + hiện tên ghế đã chọn + tính tạm tổng tiền
// (tính chính thức ở server).
(function () {
    var boxes = document.querySelectorAll('input[name="ghe"]');
    var tenGhe = document.getElementById('ten-ghe-chon');
    var tamTinh = document.getElementById('tam-tinh');
    function capNhat() {
        var ten = [], tong = 0;
        boxes.forEach(function (cb) {
            cb.closest('label').classList.toggle('seat-selected', cb.checked);
            if (cb.checked) {
                var box = cb.closest('label').querySelector('.seat-box');
                if (box) { ten.push(box.textContent.trim()); }
                tong += Number(cb.getAttribute('data-gia') || 0);
            }
        });
        tenGhe.textContent = ten.length ? ten.join(', ') : 'Chưa chọn';
        tamTinh.textContent = tong.toLocaleString('vi-VN') + ' đ';
    }
    boxes.forEach(function (cb) { cb.addEventListener('change', capNhat); });
    capNhat();
})();
</script>
</body>
</html>
