package Servlet;
 
import DAO.NhanVienDAO;
import Model.NhanVien;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
 
@WebServlet("/nhanvien/*")
public class NhanVienServlet extends HttpServlet {
 
    private NhanVienDAO nhanVienDAO = new NhanVienDAO();
 
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        req.setCharacterEncoding("UTF-8");
        String pathInfo = req.getPathInfo();
 
        if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/list")) {
            listNhanVien(req, resp);
        } else if (pathInfo.equals("/add")) {
            req.getRequestDispatcher("/WEB-INF/views/nhanvien/form.jsp").forward(req, resp);
        } else if (pathInfo.equals("/edit")) {
            showFormEdit(req, resp);
        } else if (pathInfo.equals("/delete")) {
            deleteNhanVien(req, resp);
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
            insertNhanVien(req, resp);
        } else if (pathInfo.equals("/edit")) {
            updateNhanVien(req, resp);
        }
    }
 
    private void listNhanVien(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String keyword = req.getParameter("keyword");
        List<NhanVien> danhSach = keyword != null && !keyword.trim().isEmpty()
                ? nhanVienDAO.findByName(keyword.trim())
                : nhanVienDAO.loadAll();
 
        req.setAttribute("danhSachNhanVien", danhSach);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/nhanvien/list.jsp").forward(req, resp);
    }
 
    private void showFormEdit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        NhanVien nv = nhanVienDAO.findById(req.getParameter("maNV"));
        if (nv == null) { resp.sendRedirect(req.getContextPath() + "/nhanvien/list"); return; }
        req.setAttribute("nhanVien", nv);
        req.getRequestDispatcher("/WEB-INF/views/nhanvien/form.jsp").forward(req, resp);
    }
 
    private void insertNhanVien(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        try {
            boolean ok = nhanVienDAO.insert(buildFromRequest(req));
            req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                    ok ? "Thêm nhân viên thành công!" : "Thêm nhân viên thất bại!");
            resp.sendRedirect(req.getContextPath() + "/nhanvien/list");
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/nhanvien/form.jsp").forward(req, resp);
        }
    }
 
    private void updateNhanVien(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        try {
            boolean ok = nhanVienDAO.update(buildFromRequest(req));
            req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                    ok ? "Cập nhật thành công!" : "Cập nhật thất bại!");
            resp.sendRedirect(req.getContextPath() + "/nhanvien/list");
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/nhanvien/form.jsp").forward(req, resp);
        }
    }
 
    private void deleteNhanVien(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        boolean ok = nhanVienDAO.delete(req.getParameter("maNV"));
        req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                ok ? "Xóa thành công!" : "Xóa thất bại!");
        resp.sendRedirect(req.getContextPath() + "/nhanvien/list");
    }
 
    private NhanVien buildFromRequest(HttpServletRequest req) {
        NhanVien nv = new NhanVien();
        nv.setMaNV(req.getParameter("maNV"));
        nv.setTenNV(req.getParameter("tenNV"));
        nv.setDiaChi(req.getParameter("diaChi"));
        nv.setGioiTinh(req.getParameter("gioiTinh"));
        nv.setDienThoai(req.getParameter("dienThoai"));
        nv.setEmail(req.getParameter("email"));
        String ns = req.getParameter("ngaySinh");
        if (ns != null && !ns.isEmpty()) nv.setNgaySinh(LocalDate.parse(ns));
        return nv;
    }
}