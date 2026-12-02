<%-- Chon bap nuoc / do an kem (theo anh mau 07): dem nguoc giu ghe,
     luoi the mon an co anh + nut tang giam so luong, nut Bo qua / Dat bap nuoc. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Chọn bắp nước — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <a class="btn btn-dark-cinema mb-3" href="${pageContext.request.contextPath}/chon-ghe?maSuatChieu=${suatChieu.maSuatChieu}">&larr; Quay lại Chọn ghế</a>

    <%-- Dem nguoc thoi gian giu ghe (giong trang xac nhan). --%>
    <div class="countdown-bar mb-4">
        Thời gian chờ giao dịch: <strong id="dem-nguoc">05:00</strong>
    </div>
    <div id="het-gio" class="alert alert-danger" style="display:none">
        Hết thời gian giữ ghế. Vui lòng chọn lại ghế.
        <a class="alert-link" href="${pageContext.request.contextPath}/chon-ghe?maSuatChieu=${suatChieu.maSuatChieu}">Quay lại chọn ghế</a>
    </div>

    <h1 class="page-title-gold text-center">CHỌN MÓN ĂN</h1>

    <form method="post" action="${pageContext.request.contextPath}/chon-mon-an">
        <c:choose>
            <c:when test="${not empty dsMonAn}">
                <div class="row g-3">
                    <c:forEach var="m" items="${dsMonAn}">
                        <div class="col-md-4">
                            <div class="card card-cinema food-card p-3 h-100">
                                <div class="d-flex gap-3">
                                    <%-- Anh mon an: link ngoai dung luon, file trong project
                                         thi them contextPath; chua co anh thi dung anh mac dinh. --%>
                                    <c:choose>
                                        <c:when test="${not empty m.hinhAnh && fn:startsWith(m.hinhAnh, 'http')}">
                                            <img src="${m.hinhAnh}" alt="${m.tenMon}" style="width: 80px; height: 80px; object-fit: cover; border-radius: 8px;">
                                        </c:when>
                                        <c:when test="${not empty m.hinhAnh}">
                                            <img src="${pageContext.request.contextPath}/${m.hinhAnh}" alt="${m.tenMon}" style="width: 80px; height: 80px; object-fit: cover; border-radius: 8px;">
                                        </c:when>
                                        <c:otherwise>
                                            <img src="https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=300" alt="${m.tenMon}" style="width: 80px; height: 80px; object-fit: cover; border-radius: 8px;">
                                        </c:otherwise>
                                    </c:choose>
                                    <div>
                                        <div class="fw-bold">${m.tenMon}</div>
                                        <c:if test="${not empty m.moTa}">
                                            <div class="text-muted small">${m.moTa}</div>
                                        </c:if>
                                        <div class="text-gold fw-bold"><fmt:formatNumber value="${m.gia}" pattern="#,##0"/> VND</div>
                                        <div class="d-flex align-items-center gap-1 mt-2">
                                            <button type="button" class="qty-btn" onclick="doiSoLuong(${m.maMonAn}, -1)">&minus;</button>
                                            <input class="qty-input mon-an-input" type="number"
                                                   name="monAn_${m.maMonAn}" id="monAn_${m.maMonAn}"
                                                   value="${empty monAnDaChon[m.maMonAn] ? 0 : monAnDaChon[m.maMonAn]}"
                                                   min="0" max="10" data-gia="${m.gia}">
                                            <button type="button" class="qty-btn" onclick="doiSoLuong(${m.maMonAn}, 1)">+</button>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:when>
            <c:otherwise>
                <p class="text-muted text-center">Chưa có món ăn nào. Thêm món vào bảng mon_an để hiện ở đây.</p>
            </c:otherwise>
        </c:choose>

        <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mt-4">
            <a class="btn btn-ghost" href="${pageContext.request.contextPath}/chon-mon-an?boQua=1">Bỏ qua</a>
            <div class="d-flex align-items-center gap-3">
                <span>Tiền bắp nước: <strong class="text-gold" id="tien-mon-an">0 VND</strong></span>
                <button id="nut-dat-mon-an" class="btn btn-gold" type="submit">Đặt bắp nước</button>
            </div>
        </div>
    </form>
</main>
<jsp:include page="/includes/footer.jsp"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
// Dem nguoc tu moc het han giu ghe do server gui (hetHanMillis, epoch millis).
(function () {
    var hetHan = ${empty hetHanMillis ? 0 : hetHanMillis};
    var dongHo = document.getElementById('dem-nguoc');
    var hetGio = document.getElementById('het-gio');
    var nut = document.getElementById('nut-dat-mon-an');
    function capNhat() {
        var con = hetHan - Date.now();
        if (con <= 0) {
            dongHo.textContent = '00:00';
            hetGio.style.display = 'block';
            nut.disabled = true;
            clearInterval(timer);
            return;
        }
        var phut = Math.floor(con / 60000);
        var giay = Math.floor((con % 60000) / 1000);
        dongHo.textContent = (phut < 10 ? '0' : '') + phut + ':' + (giay < 10 ? '0' : '') + giay;
    }
    var timer = setInterval(capNhat, 1000);
    capNhat();
})();
</script>
<script>
// Cap nhat tien bap nuoc khi doi so luong mon an.
function capNhatTienMonAn() {
    var tong = 0;
    document.querySelectorAll('.mon-an-input').forEach(function (o) {
        var sl = parseInt(o.value, 10);
        if (isNaN(sl) || sl < 0) { sl = 0; o.value = 0; }
        if (sl > 10) { sl = 10; o.value = 10; }
        tong += sl * parseFloat(o.dataset.gia);
    });
    document.getElementById('tien-mon-an').textContent = tong.toLocaleString('vi-VN') + ' VND';
}
function doiSoLuong(maMonAn, doi) {
    var o = document.getElementById('monAn_' + maMonAn);
    var sl = parseInt(o.value, 10);
    if (isNaN(sl)) { sl = 0; }
    o.value = Math.min(10, Math.max(0, sl + doi));
    capNhatTienMonAn();
}
document.querySelectorAll('.mon-an-input').forEach(function (o) {
    o.addEventListener('input', capNhatTienMonAn);
    o.addEventListener('change', capNhatTienMonAn);
});
capNhatTienMonAn();
</script>
</body>
</html>
