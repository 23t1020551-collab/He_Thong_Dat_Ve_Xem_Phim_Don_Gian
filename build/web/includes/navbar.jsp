<%-- Thanh điều hướng dùng chung (theo ảnh mẫu 03: logo vàng + nút "Đặt vé ngay",
     ô tìm kiếm ở giữa, tên user + avatar tròn vàng bên phải). --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<nav class="navbar navbar-expand-lg cinema-navbar">
    <div class="container">
        <%-- Chi quan tri vien moi thay nut hamburger mo ngan keo menu chuc nang (anh demo 03). --%>
        <c:if test="${not empty sessionScope.user and sessionScope.user.vaiTro == 'ADMIN'}">
            <button class="btn-hamburger" type="button" onclick="moMenuAdmin()"
                    aria-label="Mở menu quản trị">&#9776;</button>
        </c:if>
        <%-- Logo dan ve trang chu tuong ung vai tro: admin -> /admin/home,
             nhan vien -> /nhan-vien/home, khach -> /movies.
             Nut "Dat ve ngay" chi hien cho khach (admin va nhan vien khong
             dat ve kieu khach le; nhan vien ban ve o trang Ban ve tai quay). --%>
        <c:choose>
            <c:when test="${not empty sessionScope.user and sessionScope.user.vaiTro == 'ADMIN'}">
                <a class="navbar-brand" href="${pageContext.request.contextPath}/admin/home">&#127916; Cinema</a>
            </c:when>
            <c:when test="${not empty sessionScope.user and sessionScope.user.vaiTro == 'NHAN_VIEN'}">
                <a class="navbar-brand" href="${pageContext.request.contextPath}/nhan-vien/home">&#127916; Cinema</a>
            </c:when>
            <c:otherwise>
                <a class="navbar-brand" href="${pageContext.request.contextPath}/movies">&#127916; Cinema</a>
                <a class="btn btn-gold btn-sm ms-2" href="${pageContext.request.contextPath}/movies">Đặt vé ngay</a>
            </c:otherwise>
        </c:choose>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse"
                data-bs-target="#menuChinh" aria-controls="menuChinh"
                aria-expanded="false" aria-label="Mở menu">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="menuChinh">
            <%-- Ô tìm kiếm giữa navbar (gửi về /movies?q=... như thanh lọc trang chủ). --%>
            <form class="d-none d-md-flex mx-auto my-2 my-lg-0" method="get"
                  action="${pageContext.request.contextPath}/movies" role="search">
                <input class="cinema-search" type="search" name="q"
                       placeholder="Tìm phim..." value="${tuKhoa}" aria-label="Tìm phim">
            </form>
            <ul class="navbar-nav ms-auto align-items-center">
                <%-- Trang Dashboard rieng da bo (xem LoginServlet): admin dang nhap
                     vao thang trang chu, chuc nang admin nam het trong ngan keo
                     mo bang nut hamburger (anh demo 03). --%>
                <c:choose>
                    <%-- Chưa đăng nhập: hiện Đăng nhập / Đăng ký. --%>
                    <c:when test="${empty sessionScope.user}">
                        <li class="nav-item">
                            <a class="nav-link" href="${pageContext.request.contextPath}/login">Đăng nhập</a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link" href="${pageContext.request.contextPath}/register">Đăng ký</a>
                        </li>
                    </c:when>
                    <%-- Đã đăng nhập: tên + avatar tròn (chữ cái đầu họ tên), Đăng xuất. --%>
                    <c:otherwise>
                        <%-- Link rieng cho nhan vien: xac nhan chuyen khoan + ban ve tai quay. --%>
                        <c:if test="${sessionScope.user.vaiTro == 'NHAN_VIEN'}">
                            <li class="nav-item">
                                <a class="nav-link" href="${pageContext.request.contextPath}/nhan-vien/hoa-don">Đơn chờ xác nhận</a>
                            </li>
                            <li class="nav-item">
                                <a class="nav-link" href="${pageContext.request.contextPath}/nhan-vien/ban-ve">Bán vé tại quầy</a>
                            </li>
                        </c:if>
                        <li class="nav-item">
                            <a class="nav-link d-flex align-items-center gap-2"
                               href="${pageContext.request.contextPath}/profile">
                                <strong class="text-white">${sessionScope.user.hoTen}</strong>
                                <span class="avatar-circle">${fn:substring(sessionScope.user.hoTen, 0, 1)}</span>
                            </a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link" href="${pageContext.request.contextPath}/logout">Đăng xuất</a>
                        </li>
                    </c:otherwise>
                </c:choose>
            </ul>
        </div>
    </div>
</nav>
<%-- Ngan keo menu chuc nang admin (anh demo 03: truot ra tu trai, nen toi,
     mo bang nut hamburger tren navbar; chi hien khi dang nhap ADMIN). --%>
<c:if test="${not empty sessionScope.user and sessionScope.user.vaiTro == 'ADMIN'}">
    <div class="admin-drawer-overlay" id="adminDrawerOverlay" onclick="dongMenuAdmin()"></div>
    <aside class="admin-drawer" id="adminDrawer" aria-label="Menu chức năng quản trị">
        <div class="admin-drawer-head">
            <span class="admin-drawer-title">Menu chức năng</span>
            <button type="button" class="admin-drawer-close" onclick="dongMenuAdmin()" aria-label="Đóng menu">&#10005;</button>
        </div>
        <a href="${pageContext.request.contextPath}/admin/home">&#127968; Trang chủ hiển thị</a>
        <a href="${pageContext.request.contextPath}/admin/movies">&#127916; Liệt kê danh sách phim</a>
        <a href="${pageContext.request.contextPath}/admin/suat-chieu">&#128340; Liệt kê suất chiếu</a>
        <a href="${pageContext.request.contextPath}/admin/mon-an">&#127871; Liệt kê danh mục món ăn</a>
        <a href="${pageContext.request.contextPath}/admin/ma-giam-gia">&#127915; Liệt kê mã giảm giá</a>
        <a href="${pageContext.request.contextPath}/admin/hoa-don">&#9989; Danh sách đặt vé thành công</a>
        <a href="${pageContext.request.contextPath}/admin/thong-ke">&#128200; Thống kê doanh thu</a>
    </aside>
    <script>
        // Mo / dong ngan keo menu admin (them / bo class, CSS lo phan truot).
        function moMenuAdmin() {
            document.getElementById('adminDrawer').classList.add('mo');
            document.getElementById('adminDrawerOverlay').classList.add('hien');
        }
        function dongMenuAdmin() {
            document.getElementById('adminDrawer').classList.remove('mo');
            document.getElementById('adminDrawerOverlay').classList.remove('hien');
        }
    </script>
</c:if>
<%-- Chatbox hoi dap (nut tron vang goc duoi-phai, co tren moi trang
     nho navbar duoc include chung). --%>
<jsp:include page="/includes/chatbox.jsp"/>
