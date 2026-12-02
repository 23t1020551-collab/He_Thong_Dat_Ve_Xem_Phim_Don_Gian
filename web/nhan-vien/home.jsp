<%-- Trang nhan vien: don chuyen khoan dang cho xac nhan + ban ve tai quay.
     Nhan vien dang nhap bang tai khoan NHAN_VIEN cua minh (khong dung
     tai khoan admin). Don o day la don khach dat online bang chuyen khoan
     dang cho nhan vien xac nhan da nhan tien. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Trang nhân viên — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <h1 class="page-title-gold">Trang nhân viên</h1>
    <p class="text-muted">Xin chào, ${sessionScope.user.hoTen}. Nhân viên xác nhận chuyển khoản và bán vé tại quầy bằng tài khoản của mình.</p>

    <div class="d-flex gap-2 flex-wrap mb-4">
        <a class="btn btn-gold" href="${pageContext.request.contextPath}/nhan-vien/ban-ve">Bán vé tại quầy</a>
        <a class="btn btn-outline-light" href="${pageContext.request.contextPath}/nhan-vien/hoa-don">Tất cả hóa đơn</a>
    </div>

    <h2 class="section-title">ĐƠN CHỜ XÁC NHẬN CHUYỂN KHOẢN (${fn:length(dsCho)})</h2>
    <c:choose>
        <c:when test="${empty dsCho}">
            <p class="text-muted">Không có đơn nào đang chờ xác nhận.</p>
        </c:when>
        <c:otherwise>
            <div class="card card-cinema">
            <div class="table-responsive">
                <table class="table table-cinema">
                    <thead>
                        <tr>
                            <th>Mã HĐ</th><th>Khách hàng</th><th>SĐT</th><th>Ngày đặt</th>
                            <th class="text-end">Số vé</th><th class="text-end">Tổng tiền</th>
                            <th>Nội dung CK</th><th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="hd" items="${dsCho}">
                            <tr>
                                <td>#${hd.maHoaDon}</td>
                                <td>${hd.hoTenKhach}</td>
                                <td>${hd.soDienThoaiKhach}</td>
                                <td><fmt:formatDate value="${hd.ngayDat}" pattern="dd/MM/yyyy HH:mm"/></td>
                                <td class="text-end">${hd.soLuongVe}</td>
                                <td class="text-end"><fmt:formatNumber value="${hd.tongTien}" pattern="#,##0"/> đ</td>
                                <td><code>DATVE${hd.maHoaDon}</code></td>
                                <td>
                                    <a class="btn btn-gold btn-sm"
                                       href="${pageContext.request.contextPath}/nhan-vien/hoa-don?action=xac-nhan&id=${hd.maHoaDon}"
                                       onclick="return confirm('Đã nhận đủ ${hd.tongTien} đ cho đơn #${hd.maHoaDon}?')">Xác nhận đã nhận tiền</a>
                                    <a class="btn btn-outline-danger btn-sm"
                                       href="${pageContext.request.contextPath}/nhan-vien/hoa-don?action=huy&id=${hd.maHoaDon}"
                                       onclick="return confirm('Hủy đơn #${hd.maHoaDon}? Ghế của đơn sẽ được mở lại.')">Hủy</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
            </div>
            <p class="text-muted mt-2">Kiểm tra tài khoản ngân hàng của rạp (nội dung <code>DATVE&lt;mã HĐ&gt;</code>) rồi bấm “Xác nhận đã nhận tiền” — khách sẽ thấy “Đã thanh toán” trên Lịch sử đặt vé của mình.</p>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
