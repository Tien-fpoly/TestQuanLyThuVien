package Servlet;
 
import DAO.LoaiDocGiaDAO;
import Model.LoaiDocGia;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
 
@WebServlet("/loaidocgia/*")
public class LoaiDocGiaServlet extends HttpServlet {
 
    private LoaiDocGiaDAO loaiDocGiaDAO = new LoaiDocGiaDAO();
 
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        req.setCharacterEncoding("UTF-8");
        String pathInfo = req.getPathInfo();
 
        if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/list")) {
            listLoaiDocGia(req, resp);
        } else if (pathInfo.equals("/add")) {
            req.getRequestDispatcher("/WEB-INF/views/loaidocgia/form.jsp").forward(req, resp);
        } else if (pathInfo.equals("/edit")) {
            showFormEdit(req, resp);
        } else if (pathInfo.equals("/delete")) {
            deleteLoaiDocGia(req, resp);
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
            insertLoaiDocGia(req, resp);
        } else if (pathInfo.equals("/edit")) {
            updateLoaiDocGia(req, resp);
        }
    }
 
    private void listLoaiDocGia(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String keyword = req.getParameter("keyword");
        List<LoaiDocGia> danhSach = keyword != null && !keyword.trim().isEmpty()
                ? loaiDocGiaDAO.findByName(keyword.trim())
                : loaiDocGiaDAO.loadAll();
 
        req.setAttribute("danhSachLoaiDocGia", danhSach);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/loaidocgia/list.jsp").forward(req, resp);
    }
 
    private void showFormEdit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maLoaiDG = req.getParameter("maLoaiDG");
        LoaiDocGia loai = loaiDocGiaDAO.findById(maLoaiDG);
 
        if (loai == null) {
            resp.sendRedirect(req.getContextPath() + "/loaidocgia/list");
            return;
        }
 
        req.setAttribute("loaiDocGia", loai);
        req.getRequestDispatcher("/WEB-INF/views/loaidocgia/form.jsp").forward(req, resp);
    }
 
    private void insertLoaiDocGia(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        try {
            boolean ok = loaiDocGiaDAO.insert(buildFromRequest(req));
            req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                    ok ? "Thêm loại độc giả thành công!" : "Thêm loại độc giả thất bại!");
            resp.sendRedirect(req.getContextPath() + "/loaidocgia/list");
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/loaidocgia/form.jsp").forward(req, resp);
        }
    }
 
    private void updateLoaiDocGia(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        try {
            boolean ok = loaiDocGiaDAO.update(buildFromRequest(req));
            req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                    ok ? "Cập nhật loại độc giả thành công!" : "Cập nhật thất bại!");
            resp.sendRedirect(req.getContextPath() + "/loaidocgia/list");
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/loaidocgia/form.jsp").forward(req, resp);
        }
    }
 
    private void deleteLoaiDocGia(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maLoaiDG = req.getParameter("maLoaiDG");
        boolean ok = loaiDocGiaDAO.delete(maLoaiDG);
 
        req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                ok ? "Xóa loại độc giả thành công!" : "Xóa loại độc giả thất bại! Có thể đang có độc giả liên kết.");
        resp.sendRedirect(req.getContextPath() + "/loaidocgia/list");
    }
 
    private LoaiDocGia buildFromRequest(HttpServletRequest req) {
        LoaiDocGia loai = new LoaiDocGia();
        loai.setMaLoaiDG(req.getParameter("maLoaiDG"));
        loai.setTenLoaiDG(req.getParameter("tenLoaiDG"));
 
        String soSachStr = req.getParameter("soSachToiDa");
        String soNgayStr = req.getParameter("soNgayToiDa");
 
        loai.setSoSachToiDa(soSachStr != null && !soSachStr.trim().isEmpty()
                ? Integer.valueOf(soSachStr.trim()) : null);
        loai.setSoNgayToiDa(soNgayStr != null && !soNgayStr.trim().isEmpty()
                ? Integer.valueOf(soNgayStr.trim()) : null);
 
        return loai;
    }
}