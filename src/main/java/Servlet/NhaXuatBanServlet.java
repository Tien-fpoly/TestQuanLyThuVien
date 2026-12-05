package Servlet;
 
import DAO.NhaXuatBanDAO;
import Model.NhaXuatBan;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
 
@WebServlet("/nhaxuatban/*")
public class NhaXuatBanServlet extends HttpServlet {
 
    private NhaXuatBanDAO nhaXuatBanDAO = new NhaXuatBanDAO();
 
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        req.setCharacterEncoding("UTF-8");
        String pathInfo = req.getPathInfo();
 
        if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/list")) {
            listNhaXuatBan(req, resp);
        } else if (pathInfo.equals("/add")) {
            req.getRequestDispatcher("/WEB-INF/views/nhaxuatban/form.jsp").forward(req, resp);
        } else if (pathInfo.equals("/edit")) {
            showFormEdit(req, resp);
        } else if (pathInfo.equals("/delete")) {
            deleteNhaXuatBan(req, resp);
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
            insertNhaXuatBan(req, resp);
        } else if (pathInfo.equals("/edit")) {
            updateNhaXuatBan(req, resp);
        }
    }
 
    private void listNhaXuatBan(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String keyword = req.getParameter("keyword");
        List<NhaXuatBan> danhSach = keyword != null && !keyword.trim().isEmpty()
                ? nhaXuatBanDAO.findByName(keyword.trim())
                : nhaXuatBanDAO.loadAll();
 
        req.setAttribute("danhSachNXB", danhSach);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/nhaxuatban/list.jsp").forward(req, resp);
    }
 
    private void showFormEdit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maNXB = req.getParameter("maNXB");
        NhaXuatBan nxb = nhaXuatBanDAO.findById(maNXB);
 
        if (nxb == null) {
            resp.sendRedirect(req.getContextPath() + "/nhaxuatban/list");
            return;
        }
 
        req.setAttribute("nhaXuatBan", nxb);
        req.getRequestDispatcher("/WEB-INF/views/nhaxuatban/form.jsp").forward(req, resp);
    }
 
    private void insertNhaXuatBan(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        try {
            boolean ok = nhaXuatBanDAO.insert(buildFromRequest(req));
            req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                    ok ? "Thêm nhà xuất bản thành công!" : "Thêm nhà xuất bản thất bại!");
            resp.sendRedirect(req.getContextPath() + "/nhaxuatban/list");
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/nhaxuatban/form.jsp").forward(req, resp);
        }
    }
 
    private void updateNhaXuatBan(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        try {
            boolean ok = nhaXuatBanDAO.update(buildFromRequest(req));
            req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                    ok ? "Cập nhật nhà xuất bản thành công!" : "Cập nhật thất bại!");
            resp.sendRedirect(req.getContextPath() + "/nhaxuatban/list");
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/nhaxuatban/form.jsp").forward(req, resp);
        }
    }
 
    private void deleteNhaXuatBan(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maNXB = req.getParameter("maNXB");
        boolean ok = nhaXuatBanDAO.delete(maNXB);
 
        req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                ok ? "Xóa nhà xuất bản thành công!" : "Xóa nhà xuất bản thất bại! Có thể NXB đang có sách liên kết.");
        resp.sendRedirect(req.getContextPath() + "/nhaxuatban/list");
    }
 
    private NhaXuatBan buildFromRequest(HttpServletRequest req) {
        NhaXuatBan nxb = new NhaXuatBan();
        nxb.setMaNXB(req.getParameter("maNXB"));
        nxb.setTenNXB(req.getParameter("tenNXB"));
        return nxb;
    }
}