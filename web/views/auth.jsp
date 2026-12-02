<%-- Trang đăng nhập / đăng ký: thẻ chia đôi theo demo Word.
     Trái: khiên ĐH Khoa học Huế (vẽ bằng CSS) + tên rạp.
     Phải: 2 tab Đăng nhập / Đăng ký, tab active theo ${tab}. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Đăng nhập / Đăng ký — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<%-- Trang đăng nhập/đăng ký trong ảnh mẫu không có navbar: card căn giữa màn hình. --%>
<main class="auth-page">
    <div class="container">
    <div class="card card-cinema auth-card mx-auto">
        <div class="row g-0">
            <%-- Cột trái: thương hiệu rạp. --%>
            <div class="col-md-5 auth-brand d-flex flex-column align-items-center justify-content-center text-center p-4">
                <div class="auth-shield">
                    <span class="shield-name">TRƯỜNG ĐẠI HỌC KHOA HỌC HUẾ</span>
                    <span class="shield-name">HUE UNIVERSITY OF SCIENCES</span>
                    <span class="shield-roof"></span>
                    <span class="shield-mark">HUSC</span>
                </div>
                <h2 class="mt-3 mb-1">Cinema</h2>
                <p class="mb-0 text-muted-cinema">Rạp chiếu phim cinema</p>
                <p class="mb-0 text-muted-cinema">77 Nguyễn Huệ, TP. Huế</p>
            </div>
            <%-- Cột phải: tab + form. --%>
            <div class="col-md-7 p-4">
                <div class="auth-tabs">
                    <a href="${pageContext.request.contextPath}/login"
                       class="${tab == 'register' ? '' : 'active'}">Đăng nhập</a>
                    <a href="${pageContext.request.contextPath}/register"
                       class="${tab == 'register' ? 'active' : ''}">Đăng ký</a>
                </div>

                <c:if test="${not empty error}">
                    <div class="alert alert-danger">${error}</div>
                </c:if>

                <c:choose>
                    <%-- Form đăng ký. --%>
                    <c:when test="${tab == 'register'}">
                        <form method="post" action="${pageContext.request.contextPath}/register">
                            <div class="mb-3">
                                <label class="form-label form-label-cinema" for="dk-hoTen">Họ tên</label>
                                <input class="form-control form-control-cinema" type="text"
                                       id="dk-hoTen" name="hoTen" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label form-label-cinema" for="dk-email">Email</label>
                                <input class="form-control form-control-cinema" type="email"
                                       id="dk-email" name="email" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label form-label-cinema" for="dk-sdt">Số điện thoại</label>
                                <input class="form-control form-control-cinema" type="tel"
                                       id="dk-sdt" name="soDienThoai" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label form-label-cinema" for="dk-mk">Mật khẩu</label>
                                <input class="form-control form-control-cinema" type="password"
                                       id="dk-mk" name="matKhau" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label form-label-cinema" for="dk-xn">Xác nhận mật khẩu</label>
                                <input class="form-control form-control-cinema" type="password"
                                       id="dk-xn" name="xacNhan" required>
                            </div>
                            <button class="btn btn-gold w-100" type="submit">Đăng ký</button>
                        </form>
                    </c:when>
                    <%-- Form đăng nhập (mặc định). --%>
                    <c:otherwise>
                        <form method="post" action="${pageContext.request.contextPath}/login">
                            <div class="mb-3">
                                <label class="form-label form-label-cinema" for="dn-email">Email hoặc số điện thoại</label>
                                <input class="form-control form-control-cinema" type="email"
                                       id="dn-email" name="email" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label form-label-cinema" for="dn-mk">Mật khẩu</label>
                                <input class="form-control form-control-cinema" type="password"
                                       id="dn-mk" name="matKhau" required>
                            </div>
                            <button class="btn btn-gold w-100" type="submit">Đăng nhập</button>
                        </form>
                        <p class="mt-3 mb-0"><a href="#" class="text-gold">Quên mật khẩu?</a></p>
                        <p class="mt-2 mb-0 text-muted">Tài khoản thử: admin@gmail.com / 123456
                            hoặc 23t1020551@husc.edu.vn / 123</p>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
    </div>
</main>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
