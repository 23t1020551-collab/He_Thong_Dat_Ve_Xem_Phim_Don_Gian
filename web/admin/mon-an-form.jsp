<%-- Form thêm / sửa món ăn (admin).
     Khi sửa, ${monAn} có dữ liệu; khi thêm, ${monAn} rỗng. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${empty monAn.maMonAn ? 'Thêm món ăn' : 'Sửa món ăn'} — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <h1 class="page-title-gold">${empty monAn.maMonAn ? 'Thêm món ăn' : 'Sửa món ăn'}</h1>
    <div class="card card-cinema form-card-gold mx-auto p-4" style="max-width: 720px">
        <c:if test="${not empty error}">
            <div class="alert alert-danger">${error}</div>
        </c:if>
        <form method="post" action="${pageContext.request.contextPath}/admin/mon-an-form">
            <input type="hidden" name="maMonAn" value="${monAn.maMonAn}">
            <div class="mb-3">
                <label class="form-label form-label-cinema" for="ma-ten">Tên món</label>
                <input class="form-control form-control-cinema" type="text"
                       id="ma-ten" name="tenMon" value="${monAn.tenMon}" required>
            </div>
            <div class="row">
                <div class="col-md-6 mb-3">
                    <label class="form-label form-label-cinema" for="ma-gia">Giá (đ)</label>
                    <input class="form-control form-control-cinema" type="number" min="1" step="1000"
                           id="ma-gia" name="gia" value="${monAn.gia}" required>
                </div>
                <div class="col-md-6 mb-3">
                    <label class="form-label form-label-cinema" for="ma-sl">Tồn kho</label>
                    <input class="form-control form-control-cinema" type="number" min="0"
                           id="ma-sl" name="soLuong" value="${monAn.soLuong}">
                </div>
            </div>
            <div class="mb-3">
                <label class="form-label form-label-cinema" for="ma-ha">Hình ảnh (link ảnh)</label>
                <input class="form-control form-control-cinema" type="text"
                       id="ma-ha" name="hinhAnh" value="${monAn.hinhAnh}">
            </div>
            <div class="mb-3">
                <label class="form-label form-label-cinema" for="ma-mt">Mô tả</label>
                <textarea class="form-control form-control-cinema" id="ma-mt"
                          name="moTa" rows="3">${monAn.moTa}</textarea>
            </div>
            <div class="mb-3">
                <label class="form-label form-label-cinema" for="ma-tt">Trạng thái</label>
                <select class="form-select form-select-cinema" id="ma-tt" name="trangThai">
                    <option value="1" ${monAn.trangThai == 1 ? 'selected' : ''}>Đang bán</option>
                    <option value="0" ${monAn.trangThai == 0 ? 'selected' : ''}>Ngừng bán</option>
                </select>
            </div>
            <div class="d-flex gap-2 mt-4">
                <button class="btn btn-gold" type="submit">${empty monAn.maMonAn ? 'Thêm món' : 'Lưu'}</button>
                <a class="btn btn-ghost" href="${pageContext.request.contextPath}/admin/mon-an">Hủy</a>
            </div>
        </form>
    </div>
</main>
<jsp:include page="/includes/footer.jsp"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
