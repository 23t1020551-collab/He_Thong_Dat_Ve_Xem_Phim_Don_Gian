<%-- Hồ sơ cá nhân (theo ảnh mẫu 14): sidebar tài khoản bên trái,
     form thông tin bên phải, tiêu đề vàng, nút vàng "Lưu thông tin". --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Hồ sơ — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <a class="btn btn-dark-cinema mb-3" href="${pageContext.request.contextPath}/movies">&larr; Quay lại Trang chủ</a>
    <div class="row g-4">
        <div class="col-md-3">
            <div class="card card-cinema h-100">
                <div class="account-sidebar">
                    <a class="active" href="${pageContext.request.contextPath}/profile">Thông tin cá nhân</a>
                    <a href="${pageContext.request.contextPath}/history">Lịch sử giao dịch</a>
                    <hr>
                    <a class="link-danger-cinema" href="${pageContext.request.contextPath}/logout">Đăng xuất</a>
                </div>
            </div>
        </div>
        <div class="col-md-9">
            <div class="card card-cinema p-4 h-100">
                <h1 class="card-title-gold">Thông tin cá nhân</h1>
                <c:if test="${not empty thongBao}">
                    <div class="alert alert-success">${thongBao}</div>
                </c:if>
                <form method="post" action="${pageContext.request.contextPath}/profile">
                    <div class="mb-3">
                        <label class="form-label form-label-cinema">Email</label>
                        <input class="form-control form-control-cinema" type="email"
                               value="${sessionScope.user.email}" disabled>
                    </div>
                    <div class="mb-3">
                        <label class="form-label form-label-cinema" for="hs-hoTen">Họ và tên</label>
                        <input class="form-control form-control-cinema" type="text"
                               id="hs-hoTen" name="hoTen"
                               value="${sessionScope.user.hoTen}" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label form-label-cinema" for="hs-sdt">Số điện thoại</label>
                        <input class="form-control form-control-cinema" type="tel"
                               id="hs-sdt" name="soDienThoai"
                               value="${sessionScope.user.soDienThoai}" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label form-label-cinema" for="hs-gt">Giới tính</label>
                        <select class="form-select form-select-cinema" id="hs-gt" name="gioiTinh">
                            <option value="NAM" ${sessionScope.user.gioiTinh == 'NAM' ? 'selected' : ''}>Nam</option>
                            <option value="NU" ${sessionScope.user.gioiTinh == 'NU' ? 'selected' : ''}>Nữ</option>
                            <option value="KHAC" ${sessionScope.user.gioiTinh == 'KHAC' ? 'selected' : ''}>Khác</option>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label class="form-label form-label-cinema" for="hs-ns">Ngày sinh</label>
                        <input class="form-control form-control-cinema" type="date"
                               id="hs-ns" name="ngaySinh"
                               value="${sessionScope.user.ngaySinh}">
                    </div>
                    <button class="btn btn-gold" type="submit">Lưu thông tin</button>
                </form>
            </div>
        </div>
    </div>
</main>
<jsp:include page="/includes/footer.jsp"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
