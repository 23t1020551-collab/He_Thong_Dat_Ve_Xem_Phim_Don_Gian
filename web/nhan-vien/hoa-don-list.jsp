<%-- Danh sách hóa đơn cho nhân viên: xem tất cả đơn + xác nhận / hủy
     đơn đang chờ thanh toán (nhân viên làm việc này bằng tài khoản
     NHAN_VIEN của mình, không dùng tài khoản admin). --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Hóa đơn — Nhân viên — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <h1 class="page-title-gold">Danh sách hóa đơn</h1>
    <c:choose>
        <c:when test="${empty dsHoaDon}">
            <p class="text-muted">Chưa có hóa đơn nào.</p>
        </c:when>
        <c:otherwise>
            <div class="card card-cinema">
            <div class="table-responsive">
                <table class="table table-cinema">
                    <thead>
                        <tr>
                            <th>Mã HĐ</th><th>Khách hàng</th><th>SĐT</th><th>Ngày đặt</th>
                            <th class="text-end">Số vé</th><th class="text-end">Tổng tiền</th>
                            <th>Phương thức</th><th>Trạng thái</th><th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="hd" items="${dsHoaDon}">
                            <tr>
                                <td>#${hd.maHoaDon}</td>
                                <td>${hd.hoTenKhach}</td>
                                <td>${hd.soDienThoaiKhach}</td>
                                <td><fmt:formatDate value="${hd.ngayDat}" pattern="dd/MM/yyyy HH:mm"/></td>
                                <td class="text-end">${hd.soLuongVe}</td>
                                <td class="text-end"><fmt:formatNumber value="${hd.tongTien}" pattern="#,##0"/> đ</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${hd.phuongThucThanhToan == 'TIEN_MAT'}">Tiền mặt tại quầy</c:when>
                                        <c:when test="${hd.phuongThucThanhToan == 'CHUYEN_KHOAN'}">Chuyển khoản</c:when>
                                        <c:otherwise>${hd.phuongThucThanhToan}</c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${hd.trangThaiThanhToan == 'DA_THANH_TOAN'}">
                                            <span class="badge bg-success">Đã thanh toán</span>
                                        </c:when>
                                        <c:when test="${hd.trangThaiThanhToan == 'CHO_THANH_TOAN'}">
                                            <span class="badge bg-warning text-dark">Chờ thanh toán</span>
                                        </c:when>
                                        <c:when test="${hd.trangThaiThanhToan == 'DA_HUY'}">
                                            <span class="badge bg-secondary">Đã hủy</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-secondary">${hd.trangThaiThanhToan}</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:if test="${hd.trangThaiThanhToan == 'CHO_THANH_TOAN'}">
                                        <a class="btn btn-gold btn-sm"
                                           href="${pageContext.request.contextPath}/nhan-vien/hoa-don?action=xac-nhan&id=${hd.maHoaDon}"
                                           onclick="return confirm('Đã nhận đủ ${hd.tongTien} đ cho đơn #${hd.maHoaDon}?')">Xác nhận đã nhận tiền</a>
                                        <a class="btn btn-outline-danger btn-sm"
                                           href="${pageContext.request.contextPath}/nhan-vien/hoa-don?action=huy&id=${hd.maHoaDon}"
                                           onclick="return confirm('Hủy đơn #${hd.maHoaDon}? Ghế của đơn sẽ được mở lại.')">Hủy</a>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
            </div>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
