// Filter bao ve toan bo ung dung: chan cac trang can dang nhap.
// - Cho qua khong can login: trang chu (/), /movies, /movie-detail,
//   /login, /register, /logout va file tinh /css/*.
// - /qr-ve KHONG cho qua tu do (can login, QRVeServlet tu kiem tra
//   quyen xem ve de khong lo anh QR ve cua nguoi khac).
// - Cac duong dan con lai: chua login -> redirect /login.
// - KHONG check ADMIN o filter (moi servlet /admin/* tu check bang
//   AuthHelper.isAdmin, vi admin va khach deu di qua cung filter).
package filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import utils.AuthHelper;

@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        // Duong dan khong kem contextPath, vi du "/movies", "/admin/movies".
        String path = request.getRequestURI()
                .substring(request.getContextPath().length());

        if (duocQuaKhongCanLogin(path) || AuthHelper.isLogin(request.getSession(false))) {
            chain.doFilter(req, res);
        } else {
            response.sendRedirect(request.getContextPath() + "/login");
        }
    }

    // Cac duong dan cong khai (xem phim, dang nhap/dang ky, file CSS).
    private boolean duocQuaKhongCanLogin(String path) {
        if (path.isEmpty() || "/".equals(path)) {
            return true; // Trang chu
        }
        if ("/login".equals(path) || "/register".equals(path)
                || "/logout".equals(path) || "/movies".equals(path)
                || "/movie-detail".equals(path)) {
            return true;
        }
        // File tinh trong /css/ (khong chan CSS cua trang cong khai).
        return path.startsWith("/css/");
    }
}
