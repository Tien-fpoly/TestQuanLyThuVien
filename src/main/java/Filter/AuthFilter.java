package Filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;

// Mirror lại đúng cơ chế AuthFilter của dự án PolyCafe:
// - Chặn truy cập chưa đăng nhập
// - DOCGIA chỉ được vào các URL thuộc phạm vi của chính mình
// - ADMIN/THUTHU không bị chặn (project gốc chưa phân quyền chi tiết
//   giữa 2 role này ở bất kỳ servlet nào, nên không tự suy diễn thêm)
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getRequestURI().substring(req.getContextPath().length());

        // Chuẩn hóa path: bỏ dấu gạch chéo cuối (trừ root)
        if (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }

        // Cho qua file tĩnh (css/js/ảnh...)
        if (path.contains(".")) {
            chain.doFilter(request, response); return;
        }

        // URL công khai - không cần đăng nhập
        // (giống /menu của PolyCafe: trang chủ + xem chi tiết sách + giỏ hàng)
        if (path.equals("/login") || path.equals("/login-google") || path.equals("/logout")
                || path.isEmpty() || path.equals("/") || path.equals("/home")
                || path.equals("/sach/detail")
                || path.startsWith("/cart")
                || path.startsWith("/sepay/webhook")) {
            chain.doFilter(request, response); return;
        }

        HttpSession session = req.getSession(false);
        String role = (session != null) ? (String) session.getAttribute("role") : null;

        // Chưa đăng nhập -> về trang login
        if (role == null) {
            resp.sendRedirect(req.getContextPath() + "/login"); return;
        }

        // Độc giả: chỉ được vào các thao tác thuộc về chính mình
        // (mượn sách, xem/hủy yêu cầu, xem/lập hóa đơn của mình)
        if ("DOCGIA".equals(role)) {
        	if (path.startsWith("/hoadon/add") || path.startsWith("/hoadon/cua-toi") || path.startsWith("/hoadon/detail")
                    || path.startsWith("/hoadon/xacnhan") || path.startsWith("/hoadon/huy")
                    || path.startsWith("/yeucaumuon/gui") || path.startsWith("/yeucaumuon/cua-toi") || path.startsWith("/yeucaumuon/huy")
                    || path.startsWith("/phieumuon/dang-muon")
                    || path.startsWith("/sepay/waiting") || path.startsWith("/sepay/status")
                    || path.startsWith("/vi/")) {
                chain.doFilter(request, response); return;
            }
            resp.sendRedirect(req.getContextPath() + "/"); return;
        }

        // ADMIN / THUTHU: cho qua (project gốc không phân quyền chi tiết hơn)
        chain.doFilter(request, response);
    }

    @Override public void init(FilterConfig fc) {}
    @Override public void destroy() {}
}