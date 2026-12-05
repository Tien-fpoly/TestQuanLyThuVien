package Servlet;
 
import DAO.NgonNguDAO;
import Model.NgonNgu;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
 
@WebServlet("/ngonngu/*")
public class NgonNguServlet extends HttpServlet {
 
    private NgonNguDAO ngonNguDAO = new NgonNguDAO();
 
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        req.setCharacterEncoding("UTF-8");
        String pathInfo = req.getPathInfo();
 
        if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/list")) {
            listNgonNgu(req, resp);
        } else if (pathInfo.equals("/add")) {
            req.getRequestDispatcher("/WEB-INF/views/ngonngu/form.jsp").forward(req, resp);
        } else if (pathInfo.equals("/edit")) {
            showFormEdit(req, resp);
        } else if (pathInfo.equals("/delete")) {
            deleteNgonNgu(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
 
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        req.setCharacterEncoding("UTF-8");
        String pathInfo = req.getPathInfo();
 
        if (pathInfo.equals("/add")) {
            insertNgonNgu(req, resp);
        } else if (pathInfo.equals("/edit")) {
            updateNgonNgu(req, resp);
        }
    }
 
    private void listNgonNgu(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String keyword = req.getParameter("keyword");
        List<NgonNgu> danhSach = keyword != null && !keyword.trim().isEmpty()
                ? ngonNguDAO.findByName(keyword.trim())
                : ngonNguDAO.loadAll();
 
        req.setAttribute("danhSachNgonNgu", danhSach);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/ngonngu/list.jsp").forward(req, resp);
    }
 
    private void showFormEdit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maNgonNgu = req.getParameter("maNgonNgu");
        NgonNgu nn = ngonNguDAO.findById(maNgonNgu);
 
        if (nn == null) {
            resp.sendRedirect(req.getContextPath() + "/ngonngu/list");
            return;
        }
 
        req.setAttribute("ngonNgu", nn);
        req.getRequestDispatcher("/WEB-INF/views/ngonngu/form.jsp").forward(req, resp);
    }
 
    private void insertNgonNgu(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        try {
            boolean ok = ngonNguDAO.insert(buildFromRequest(req));
            req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                    ok ? "Thêm ngôn ngữ thành công!" : "Thêm ngôn ngữ thất bại!");
            resp.sendRedirect(req.getContextPath() + "/ngonngu/list");
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/ngonngu/form.jsp").forward(req, resp);
        }
    }
 
    private void updateNgonNgu(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        try {
            boolean ok = ngonNguDAO.update(buildFromRequest(req));
            req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                    ok ? "Cập nhật ngôn ngữ thành công!" : "Cập nhật thất bại!");
            resp.sendRedirect(req.getContextPath() + "/ngonngu/list");
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/ngonngu/form.jsp").forward(req, resp);
        }
    }
 
    private void deleteNgonNgu(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maNgonNgu = req.getParameter("maNgonNgu");
        boolean ok = ngonNguDAO.delete(maNgonNgu);
 
        req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                ok ? "Xóa ngôn ngữ thành công!" : "Xóa ngôn ngữ thất bại! Có thể ngôn ngữ đang có sách liên kết.");
        resp.sendRedirect(req.getContextPath() + "/ngonngu/list");
    }
 
    private NgonNgu buildFromRequest(HttpServletRequest req) {
        NgonNgu nn = new NgonNgu();
        nn.setMaNgonNgu(req.getParameter("maNgonNgu"));
        nn.setTenNgonNgu(req.getParameter("tenNgonNgu"));
        return nn;
    }
}