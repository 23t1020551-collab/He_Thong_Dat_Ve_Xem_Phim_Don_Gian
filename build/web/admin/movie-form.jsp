<%-- Form thêm / sửa phim (theo hộp thoại "Thêm phim" ảnh admin 05:
     thẻ viền vàng, tiêu đề vàng, form trái + xem trước poster phải).
     Khi sửa, ${phim} có dữ liệu; khi thêm, ${phim} rỗng. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${empty phim.maPhim ? 'Thêm phim' : 'Sửa phim'} — Cinema</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cinema.css?v=2">
</head>
<body>
<jsp:include page="/includes/navbar.jsp"/>
<main class="container py-4">
    <h1 class="page-title-gold">${empty phim.maPhim ? 'Thêm phim' : 'Sửa phim'}</h1>
    <div class="card card-cinema form-card-gold mx-auto p-4" style="max-width: 920px">
        <c:if test="${not empty error}">
            <div class="alert alert-danger">${error}</div>
        </c:if>
        <form method="post" action="${pageContext.request.contextPath}/admin/movie-form">
            <input type="hidden" name="maPhim" value="${phim.maPhim}">
            <div class="row g-4">
                <div class="col-md-8">
                    <div class="mb-3">
                        <label class="form-label form-label-cinema" for="mf-ten">Tên phim</label>
                        <input class="form-control form-control-cinema" type="text"
                               id="mf-ten" name="tenPhim" value="${phim.tenPhim}" required>
                    </div>
                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label class="form-label form-label-cinema" for="mf-qg">Quốc gia</label>
                            <input class="form-control form-control-cinema" type="text"
                                   id="mf-qg" name="quocGia" value="${phim.quocGia}">
                        </div>
                        <div class="col-md-6 mb-3">
                            <label class="form-label form-label-cinema" for="mf-dd">Đạo diễn</label>
                            <input class="form-control form-control-cinema" type="text"
                                   id="mf-dd" name="daoDien" value="${phim.daoDien}">
                        </div>
                    </div>
                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label class="form-label form-label-cinema" for="mf-nkc">Ngày khởi chiếu</label>
                            <input class="form-control form-control-cinema" type="date"
                                   id="mf-nkc" name="ngayKhoiChieu" value="${phim.ngayKhoiChieu}">
                        </div>
                        <div class="col-md-6 mb-3">
                            <label class="form-label form-label-cinema" for="mf-thoi">Thời lượng (phút)</label>
                            <input class="form-control form-control-cinema" type="number" min="1"
                                   id="mf-thoi" name="thoiLuong" value="${phim.thoiLuong}" required>
                        </div>
                    </div>
                    <div class="mb-3">
                        <label class="form-label form-label-cinema" for="mf-tl">Thể loại</label>
                        <input class="form-control form-control-cinema" type="text"
                               id="mf-tl" name="theLoai" value="${phim.theLoai}" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label form-label-cinema" for="mf-dv">Diễn viên</label>
                        <input class="form-control form-control-cinema" type="text"
                               id="mf-dv" name="dienVien" value="${phim.dienVien}">
                    </div>
                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label class="form-label form-label-cinema" for="mf-tuoi">Giới hạn tuổi</label>
                            <input class="form-control form-control-cinema" type="number" min="0"
                                   id="mf-tuoi" name="gioiHanTuoi" value="${phim.gioiHanTuoi}">
                        </div>
                        <div class="col-md-6 mb-3">
                            <label class="form-label form-label-cinema" for="mf-tt">Trạng thái</label>
                            <select class="form-select form-select-cinema" id="mf-tt" name="trangThai">
                                <option value="DANG_CHIEU" ${phim.trangThai == 'DANG_CHIEU' ? 'selected' : ''}>Đang chiếu</option>
                                <option value="SAP_CHIEU" ${phim.trangThai == 'SAP_CHIEU' ? 'selected' : ''}>Sắp chiếu</option>
                                <option value="NGUNG_CHIEU" ${phim.trangThai == 'NGUNG_CHIEU' ? 'selected' : ''}>Ngừng chiếu</option>
                            </select>
                        </div>
                    </div>
                    <div class="mb-3">
                        <label class="form-label form-label-cinema" for="mf-mt">Mô tả</label>
                        <textarea class="form-control form-control-cinema" id="mf-mt"
                                  name="moTa" rows="4">${phim.moTa}</textarea>
                    </div>
                    <div class="mb-3">
                        <label class="form-label form-label-cinema" for="mf-tr">Trailer (link YouTube)</label>
                        <input class="form-control form-control-cinema" type="url"
                               id="mf-tr" name="trailer" value="${phim.trailer}">
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="mb-3">
                        <label class="form-label form-label-cinema" for="mf-ps">Poster (link ảnh)</label>
                        <input class="form-control form-control-cinema" type="text"
                               id="mf-ps" name="poster" value="${phim.poster}">
                    </div>
                    <div class="poster-frame">
                        <c:choose>
                            <c:when test="${not empty phim.poster}">
                                <%-- Link ngoai dung luon; file trong project thi them contextPath. --%>
                                <c:choose>
                                    <c:when test="${fn:startsWith(phim.poster, 'http')}">
                                        <img src="${phim.poster}" alt="Poster hiện tại">
                                    </c:when>
                                    <c:otherwise>
                                        <img src="${pageContext.request.contextPath}/${phim.poster}" alt="Poster hiện tại">
                                    </c:otherwise>
                                </c:choose>
                            </c:when>
                            <c:otherwise>
                                <span class="text-muted-cinema">Chưa có poster</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
            <div class="d-flex gap-2 mt-4">
                <button class="btn btn-gold" type="submit">${empty phim.maPhim ? 'Thêm Phim' : 'Lưu'}</button>
                <a class="btn btn-ghost" href="${pageContext.request.contextPath}/admin/movies">Hủy</a>
            </div>
        </form>
    </div>
</main>
<jsp:include page="/includes/footer.jsp"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
