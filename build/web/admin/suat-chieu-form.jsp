<%-- Form thêm suất chiếu: chọn phim, chọn phòng, ngày giờ, giá vé. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Thêm suất chiếu — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <h1 class="page-title-gold">Thêm suất chiếu</h1>
    <div class="card card-cinema form-card-gold mx-auto p-4" style="max-width: 640px">
        <div class="card-body p-0">
            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>
            <form method="post" action="${pageContext.request.contextPath}/admin/suat-chieu-form">
                <div class="mb-3">
                    <label class="form-label form-label-cinema" for="sc-phim">Phim</label>
                    <select class="form-select form-select-cinema" id="sc-phim" name="maPhim" required>
                        <c:forEach var="p" items="${dsPhim}">
                            <option value="${p.maPhim}">${p.tenPhim}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="mb-3">
                    <label class="form-label form-label-cinema" for="sc-phong">Phòng chiếu</label>
                    <select class="form-select form-select-cinema" id="sc-phong" name="maPhong" required>
                        <c:forEach var="ph" items="${dsPhong}">
                            <option value="${ph.maPhong}">${ph.tenPhong} &ndash; ${ph.tenRap} (sức chứa ${ph.sucChua})</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="mb-3">
                    <label class="form-label form-label-cinema" for="sc-ngay">Ngày chiếu</label>
                    <input class="form-control form-control-cinema" type="date"
                           id="sc-ngay" name="ngayChieu" required>
                </div>
                <div class="row">
                    <div class="col-md-6 mb-3">
                        <label class="form-label form-label-cinema" for="sc-bd">Giờ bắt đầu</label>
                        <input class="form-control form-control-cinema" type="time"
                               id="sc-bd" name="gioBatDau" required>
                    </div>
                    <div class="col-md-6 mb-3">
                        <label class="form-label form-label-cinema" for="sc-kt">Giờ kết thúc</label>
                        <input class="form-control form-control-cinema" type="time"
                               id="sc-kt" name="gioKetThuc" required>
                    </div>
                </div>
                <div class="mb-3">
                    <label class="form-label form-label-cinema" for="sc-gia">Giá vé (đ)</label>
                    <input class="form-control form-control-cinema" type="number" min="0" step="1000"
                           id="sc-gia" name="giaVe" value="90000" required>
                </div>
                <button class="btn btn-gold" type="submit">Lưu</button>
                <a class="btn btn-ghost" href="${pageContext.request.contextPath}/admin/suat-chieu">Hủy</a>
            </form>
        </div>
    </div>
</main>
<jsp:include page="/includes/footer.jsp"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
