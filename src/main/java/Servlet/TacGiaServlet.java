package Servlet;
 
import DAO.TacGiaDAO;
import Model.TacGia;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
 
@WebServlet("/tacgia/*")
public class TacGiaServlet extends HttpServlet {
 
    private TacGiaDAO tacGiaDAO = new TacGiaDAO();
 
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        req.setCharacterEncoding("UTF-8");
        String pathInfo = req.getPathInfo();
 
        if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/list")) {
            listTacGia(req, resp);
        } else if (pathInfo.equals("/add")) {
            req.getRequestDispatcher("/WEB-INF/views/tacgia/form.jsp").forward(req, resp);
        } else if (pathInfo.equals("/edit")) {
            showFormEdit(req, resp);
        } else if (pathInfo.equals("/delete")) {
            deleteTacGia(req, resp);
        } else if (pathInfo.equals("/detail")) {
            detailTacGia(req, resp);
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
            insertTacGia(req, resp);
        } else if (pathInfo.equals("/edit")) {
            updateTacGia(req, resp);
        }
    }
 
    private void listTacGia(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String keyword = req.getParameter("keyword");
        List<TacGia> danhSach = keyword != null && !keyword.trim().isEmpty()
                ? tacGiaDAO.findByName(keyword.trim())
                : tacGiaDAO.loadAll();
 
        req.setAttribute("danhSachTacGia", danhSach);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/tacgia/list.jsp").forward(req, resp);
    }
 
    private void showFormEdit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maTG = req.getParameter("maTG");
        TacGia tg = tacGiaDAO.findById(maTG);
 
        if (tg == null) {
            resp.sendRedirect(req.getContextPath() + "/tacgia/list");
            return;
        }
 
        req.setAttribute("tacGia", tg);
        req.getRequestDispatcher("/WEB-INF/views/tacgia/form.jsp").forward(req, resp);
    }
 
    private void detailTacGia(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maTG = req.getParameter("maTG");
        TacGia tg = tacGiaDAO.findById(maTG);
 
        if (tg == null) {
            resp.sendRedirect(req.getContextPath() + "/tacgia/list");
            return;
        }
 
        req.setAttribute("tacGia", tg);
        req.getRequestDispatcher("/WEB-INF/views/tacgia/detail.jsp").forward(req, resp);
    }
 
    private void insertTacGia(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        try {
            boolean ok = tacGiaDAO.insert(buildFromRequest(req));
            req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                    ok ? "Thêm tác giả thành công!" : "Thêm tác giả thất bại!");
            resp.sendRedirect(req.getContextPath() + "/tacgia/list");
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/tacgia/form.jsp").forward(req, resp);
        }
    }
 
    private void updateTacGia(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        try {
            boolean ok = tacGiaDAO.update(buildFromRequest(req));
            req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                    ok ? "Cập nhật tác giả thành công!" : "Cập nhật thất bại!");
            resp.sendRedirect(req.getContextPath() + "/tacgia/list");
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/tacgia/form.jsp").forward(req, resp);
        }
    }
 
    private void deleteTacGia(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maTG = req.getParameter("maTG");
        boolean ok = tacGiaDAO.delete(maTG);
 
        req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                ok ? "Xóa tác giả thành công!" : "Xóa tác giả thất bại! Có thể tác giả đang có sách liên kết.");
        resp.sendRedirect(req.getContextPath() + "/tacgia/list");
    }
 
    private TacGia buildFromRequest(HttpServletRequest req) {
        TacGia tg = new TacGia();
        tg.setMaTG(req.getParameter("maTG"));
        tg.setTenTG(req.getParameter("tenTG"));
        return tg;
    }
}