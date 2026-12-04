<%-- Thống kê doanh thu (theo ảnh mẫu 34): lọc theo khoảng ngày + phim + phòng
     chiếu, 3 thẻ tổng quan (doanh thu / số vé / số suất chiếu), bảng chi tiết
     theo phim có STT + dòng tổng cộng, nút xuất file Excel. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Thống kê doanh thu — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <h1 class="page-title-gold">Thống kê doanh thu</h1>

    <%-- Form lọc: khoảng ngày + phim + phòng chiếu (GET, giữ lại lựa chọn đã chọn). --%>
    <form class="filter-bar row g-2 mb-4" method="get"
          action="${pageContext.request.contextPath}/admin/thong-ke">
        <div class="col-md-2">
            <label class="form-label form-label-cinema" for="tk-tu">Từ ngày</label>
            <input class="form-control form-control-cinema" type="date"
                   id="tk-tu" name="tuNgay" value="${tuNgay}">
        </div>
        <div class="col-md-2">
            <label class="form-label form-label-cinema" for="tk-den">Đến ngày</label>
            <input class="form-control form-control-cinema" type="date"
                   id="tk-den" name="denNgay" value="${denNgay}">
        </div>
        <div class="col-md-3">
            <label class="form-label form-label-cinema" for="tk-phim">Phim</label>
            <select class="form-select form-select-cinema" id="tk-phim" name="maPhim">
                <option value="0">Tất cả</option>
                <c:forEach var="p" items="${dsPhim}">
                    <option value="${p.maPhim}" ${p.maPhim == maPhimChon ? 'selected' : ''}>${p.tenPhim}</option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-3">
            <label class="form-label form-label-cinema" for="tk-phong">Phòng chiếu</label>
            <select class="form-select form-select-cinema" id="tk-phong" name="maPhong">
                <option value="0">Tất cả</option>
                <c:forEach var="ph" items="${dsPhong}">
                    <option value="${ph.maPhong}" ${ph.maPhong == maPhongChon ? 'selected' : ''}>${ph.tenPhong} — ${ph.tenRap}</option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-2 d-flex align-items-end">
            <button class="btn btn-gold w-100" type="submit">Thống kê</button>
        </div>
    </form>

    <div class="row g-4 mb-4">
        <div class="col-6 col-md-4">
            <div class="card card-cinema text-center h-100">
                <div class="card-body">
                    <h2 class="text-gold"><fmt:formatNumber value="${tong.tongDoanhThu}" pattern="#,##0"/> đ</h2>
                    <p class="mb-0">Tổng doanh thu</p>
                </div>
            </div>
        </div>
        <div class="col-6 col-md-4">
            <div class="card card-cinema text-center h-100">
                <div class="card-body">
                    <h2 class="text-gold">${tong.tongVe}</h2>
                    <p class="mb-0">Tổng số vé bán</p>
                </div>
            </div>
        </div>
        <div class="col-6 col-md-4">
            <div class="card card-cinema text-center h-100">
                <div class="card-body">
                    <h2 class="text-gold">${tong.tongSuatChieu}</h2>
                    <p class="mb-0">Tổng suất chiếu</p>
                </div>
            </div>
        </div>
    </div>

    <h2 class="section-title">Doanh thu theo phim</h2>
    <c:choose>
        <c:when test="${empty chiTiet}">
            <p class="text-muted">Không có dữ liệu trong khoảng ngày đã chọn.</p>
        </c:when>
        <c:otherwise>
            <%-- Dòng "Tổng cộng" cộng đúng các số trong bảng (chỉ tiền vé);
                 thẻ Tổng doanh thu ở trên thì gồm cả tiền món ăn nên có thể
                 cao hơn tổng cột này khi có đơn đặt kèm bắp nước. --%>
            <c:set var="tongVeCot" value="0"/>
            <c:set var="tongTienCot" value="0"/>
            <div class="card card-cinema">
            <div class="table-responsive">
                <table class="table table-cinema">
                    <thead>
                        <tr><th>STT</th><th>Phim</th><th class="text-end">Số vé</th><th class="text-end">Doanh thu</th></tr>
                    </thead>
                    <tbody>
                        <c:forEach var="d" items="${chiTiet}" varStatus="st">
                            <c:set var="tongVeCot" value="${tongVeCot + d.soVe}"/>
                            <c:set var="tongTienCot" value="${tongTienCot + d.doanhThu}"/>
                            <tr>
                                <td>${st.index + 1}</td>
                                <td>${d.tenPhim}</td>
                                <td class="text-end">${d.soVe}</td>
                                <td class="text-end"><fmt:formatNumber value="${d.doanhThu}" pattern="#,##0"/> đ</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                    <tfoot>
                        <tr>
                            <th></th><th>Tổng cộng</th>
                            <th class="text-end">${tongVeCot}</th>
                            <th class="text-end"><fmt:formatNumber value="${tongTienCot}" pattern="#,##0"/> đ</th>
                        </tr>
                    </tfoot>
                </table>
            </div>
            </div>
            <p class="text-muted-cinema small mt-2">Bảng trên chỉ tính tiền vé; thẻ Tổng doanh thu ở trên gồm cả tiền món ăn kèm theo vé.</p>
        </c:otherwise>
    </c:choose>

    <%-- Ghe trong theo tung suat chieu (dung chung bo loc ngay/phim/phong o tren).
         Cot Con trong in dam mau vang. Da ban chi tinh ve DA THANH TOAN. --%>
    <h2 class="section-title">Ghế trống theo suất chiếu</h2>
    <c:choose>
        <c:when test="${empty gheTrong}">
            <p class="text-muted">Không có suất chiếu nào trong khoảng đã chọn.</p>
        </c:when>
        <c:otherwise>
            <div class="card card-cinema">
            <div class="table-responsive">
                <table class="table table-cinema">
                    <thead>
                        <tr><th>STT</th><th>Phim</th><th>Ngày</th><th>Giờ</th><th>Phòng</th><th>Rạp</th>
                            <th class="text-end">Tổng ghế</th><th class="text-end">Đã bán</th><th class="text-end">Còn trống</th></tr>
                    </thead>
                    <tbody>
                        <c:forEach var="g" items="${gheTrong}" varStatus="st">
                            <tr>
                                <td>${st.index + 1}</td>
                                <td>${g.tenPhim}</td>
                                <td><fmt:formatDate value="${g.ngayChieu}" pattern="dd/MM/yyyy"/></td>
                                <td><fmt:formatDate value="${g.gioBatDau}" pattern="HH:mm"/></td>
                                <td>${g.tenPhong}</td>
                                <td>${g.tenRap}</td>
                                <td class="text-end">${g.tongGhe}</td>
                                <td class="text-end">${g.daBan}</td>
                                <td class="text-end"><strong class="text-gold">${g.conTrong}</strong></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
            </div>
            <p class="text-muted-cinema small mt-2">Đã bán chỉ tính vé đã thanh toán; ghế đang giữ tạm 5 phút chưa tính là đã bán.</p>
        </c:otherwise>
    </c:choose>

    <%-- Doanh so theo tung suat chieu (chi tinh tien ve, dung chung bo loc).
         Suat chua ban ve nao van hien voi 0. Dong Tong cong cong dung so trong bang. --%>
    <h2 class="section-title">Doanh số theo từng suất chiếu</h2>
    <c:choose>
        <c:when test="${empty doanhThuSuat}">
            <p class="text-muted">Không có suất chiếu nào trong khoảng đã chọn.</p>
        </c:when>
        <c:otherwise>
            <c:set var="tongVeSuat" value="0"/>
            <c:set var="tongTienSuat" value="0"/>
            <div class="card card-cinema">
            <div class="table-responsive">
                <table class="table table-cinema">
                    <thead>
                        <tr><th>STT</th><th>Phim</th><th>Ngày</th><th>Giờ</th><th>Phòng</th><th>Rạp</th>
                            <th class="text-end">Số vé</th><th class="text-end">Doanh thu</th></tr>
                    </thead>
                    <tbody>
                        <c:forEach var="s" items="${doanhThuSuat}" varStatus="st">
                            <c:set var="tongVeSuat" value="${tongVeSuat + s.soVe}"/>
                            <c:set var="tongTienSuat" value="${tongTienSuat + s.doanhThu}"/>
                            <tr>
                                <td>${st.index + 1}</td>
                                <td>${s.tenPhim}</td>
                                <td><fmt:formatDate value="${s.ngayChieu}" pattern="dd/MM/yyyy"/></td>
                                <td><fmt:formatDate value="${s.gioBatDau}" pattern="HH:mm"/></td>
                                <td>${s.tenPhong}</td>
                                <td>${s.tenRap}</td>
                                <td class="text-end">${s.soVe}</td>
                                <td class="text-end"><fmt:formatNumber value="${s.doanhThu}" pattern="#,##0"/> đ</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                    <tfoot>
                        <tr>
                            <th></th><th>Tổng cộng</th><th></th><th></th><th></th><th></th>
                            <th class="text-end">${tongVeSuat}</th>
                            <th class="text-end"><fmt:formatNumber value="${tongTienSuat}" pattern="#,##0"/> đ</th>
                        </tr>
                    </tfoot>
                </table>
            </div>
            </div>
            <p class="text-muted-cinema small mt-2">Bảng này chỉ tính tiền vé.</p>
        </c:otherwise>
    </c:choose>

    <%-- Xuất file Excel (CSV mở bằng Excel) với đúng bộ lọc đang chọn. --%>
    <div class="d-flex justify-content-end mt-4">
        <a class="btn btn-gold"
           href="${pageContext.request.contextPath}/admin/thong-ke-export?tuNgay=${tuNgay}&amp;denNgay=${denNgay}&amp;maPhim=${maPhimChon}&amp;maPhong=${maPhongChon}">Xuất ra file Excel</a>
    </div>
</main>
<jsp:include page="/includes/footer.jsp"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
