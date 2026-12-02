<%-- Form thêm / sửa mã giảm giá (admin).
     Khi sửa, ${ma} có dữ liệu; khi thêm, ${ma} rỗng.
     Ma code là UNIQUE nên không được trùng mã đã có. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${empty ma.maKhuyenMai ? 'Thêm mã giảm giá' : 'Sửa mã giảm giá'} — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <h1 class="page-title-gold">${empty ma.maKhuyenMai ? 'Thêm mã giảm giá' : 'Sửa mã giảm giá'}</h1>
    <div class="card card-cinema form-card-gold mx-auto p-4" style="max-width: 720px">
        <c:if test="${not empty error}">
            <div class="alert alert-danger">${error}</div>
        </c:if>
        <form method="post" action="${pageContext.request.contextPath}/admin/ma-giam-gia-form">
            <input type="hidden" name="maKhuyenMai" value="${ma.maKhuyenMai}">
            <div class="row">
                <div class="col-md-6 mb-3">
                    <label class="form-label form-label-cinema" for="mg-code">Mã code</label>
                    <input class="form-control form-control-cinema" type="text"
                           id="mg-code" name="maCode" value="${ma.maCode}" required>
                </div>
                <div class="col-md-6 mb-3">
                    <label class="form-label form-label-cinema" for="mg-giam">Giảm (%)</label>
                    <input class="form-control form-control-cinema" type="number" min="1" max="100"
                           id="mg-giam" name="phanTramGiam" value="${ma.phanTramGiam}" required>
                </div>
            </div>
            <div class="row">
                <div class="col-md-6 mb-3">
                    <label class="form-label form-label-cinema" for="mg-min">Đơn tối thiểu (đ)</label>
                    <input class="form-control form-control-cinema" type="number" min="0" step="1000"
                           id="mg-min" name="giaTriDonToiThieu" value="${ma.giaTriDonToiThieu}">
                </div>
                <div class="col-md-6 mb-3">
                    <label class="form-label form-label-cinema" for="mg-sl">Số lượng</label>
                    <input class="form-control form-control-cinema" type="number" min="0"
                           id="mg-sl" name="soLuong" value="${ma.soLuong}">
                </div>
            </div>
            <div class="row">
                <div class="col-md-6 mb-3">
                    <label class="form-label form-label-cinema" for="mg-bd">Ngày bắt đầu</label>
                    <input class="form-control form-control-cinema" type="date"
                           id="mg-bd" name="ngayBatDau" value="${ma.ngayBatDau}">
                </div>
                <div class="col-md-6 mb-3">
                    <label class="form-label form-label-cinema" for="mg-kt">Ngày kết thúc</label>
                    <input class="form-control form-control-cinema" type="date"
                           id="mg-kt" name="ngayKetThuc" value="${ma.ngayKetThuc}">
                </div>
            </div>
            <div class="mb-3">
                <label class="form-label form-label-cinema" for="mg-tt">Trạng thái</label>
                <select class="form-select form-select-cinema" id="mg-tt" name="trangThai">
                    <option value="1" ${ma.trangThai == 1 ? 'selected' : ''}>Đang áp dụng</option>
                    <option value="0" ${ma.trangThai == 0 ? 'selected' : ''}>Đã tắt</option>
                </select>
            </div>
            <div class="d-flex gap-2 mt-4">
                <button class="btn btn-gold" type="submit">${empty ma.maKhuyenMai ? 'Thêm mã' : 'Lưu'}</button>
                <a class="btn btn-ghost" href="${pageContext.request.contextPath}/admin/ma-giam-gia">Hủy</a>
            </div>
        </form>
    </div>
</main>
<jsp:include page="/includes/footer.jsp"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
