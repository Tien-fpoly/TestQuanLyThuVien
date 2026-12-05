package Servlet;
 
import DAO.TheLoaiDAO;
import Model.TheLoai;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
 
@WebServlet("/theloai/*")
public class TheLoaiServlet extends HttpServlet {
 
    private TheLoaiDAO theLoaiDAO = new TheLoaiDAO();
 
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        req.setCharacterEncoding("UTF-8");
        String pathInfo = req.getPathInfo();
 
        if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/list")) {
            listTheLoai(req, resp);
        } else if (pathInfo.equals("/add")) {
            req.getRequestDispatcher("/WEB-INF/views/theloai/form.jsp").forward(req, resp);
        } else if (pathInfo.equals("/edit")) {
            showFormEdit(req, resp);
        } else if (pathInfo.equals("/delete")) {
            deleteTheLoai(req, resp);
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
            insertTheLoai(req, resp);
        } else if (pathInfo.equals("/edit")) {
            updateTheLoai(req, resp);
        }
    }
 
    private void listTheLoai(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String keyword = req.getParameter("keyword");
        List<TheLoai> danhSach = keyword != null && !keyword.trim().isEmpty()
                ? theLoaiDAO.findByName(keyword.trim())
                : theLoaiDAO.loadAll();
 
        req.setAttribute("danhSachTheLoai", danhSach);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/theloai/list.jsp").forward(req, resp);
    }
 
    private void showFormEdit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maTheLoai = req.getParameter("maTheLoai");
        TheLoai tl = theLoaiDAO.findById(maTheLoai);
 
        if (tl == null) {
            resp.sendRedirect(req.getContextPath() + "/theloai/list");
            return;
        }
 
        req.setAttribute("theLoai", tl);
        req.getRequestDispatcher("/WEB-INF/views/theloai/form.jsp").forward(req, resp);
    }
 
    private void insertTheLoai(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        try {
            boolean ok = theLoaiDAO.insert(buildFromRequest(req));
            req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                    ok ? "Thêm thể loại thành công!" : "Thêm thể loại thất bại!");
            resp.sendRedirect(req.getContextPath() + "/theloai/list");
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/theloai/form.jsp").forward(req, resp);
        }
    }
 
    private void updateTheLoai(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        try {
            boolean ok = theLoaiDAO.update(buildFromRequest(req));
            req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                    ok ? "Cập nhật thể loại thành công!" : "Cập nhật thất bại!");
            resp.sendRedirect(req.getContextPath() + "/theloai/list");
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/theloai/form.jsp").forward(req, resp);
        }
    }
 
    private void deleteTheLoai(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maTheLoai = req.getParameter("maTheLoai");
        boolean ok = theLoaiDAO.delete(maTheLoai);
 
        req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                ok ? "Xóa thể loại thành công!" : "Xóa thể loại thất bại! Có thể thể loại đang có sách liên kết.");
        resp.sendRedirect(req.getContextPath() + "/theloai/list");
    }
 
    private TheLoai buildFromRequest(HttpServletRequest req) {
        TheLoai tl = new TheLoai();
        tl.setMaTheLoai(req.getParameter("maTheLoai"));
        tl.setTenTheLoai(req.getParameter("tenTheLoai"));
        return tl;
    }
}