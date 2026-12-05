package Servlet;
 
import DAO.DocGiaDAO;
import DAO.LoaiDocGiaDAO;
import Model.DocGia;
import Model.LoaiDocGia;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
 
@WebServlet("/docgia/*")
public class DocGiaServlet extends HttpServlet {
 
    private DocGiaDAO docGiaDAO = new DocGiaDAO();
    private LoaiDocGiaDAO loaiDocGiaDAO = new LoaiDocGiaDAO();
 
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        req.setCharacterEncoding("UTF-8");
        String pathInfo = req.getPathInfo();
 
        if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/list")) {
            listDocGia(req, resp);
        } else if (pathInfo.equals("/add")) {
            showFormAdd(req, resp);
        } else if (pathInfo.equals("/edit")) {
            showFormEdit(req, resp);
        } else if (pathInfo.equals("/delete")) {
            deleteDocGia(req, resp);
        } else if (pathInfo.equals("/detail")) {
            detailDocGia(req, resp);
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
            insertDocGia(req, resp);
        } else if (pathInfo.equals("/edit")) {
            updateDocGia(req, resp);
        }
    }
 
    private void listDocGia(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String keyword = req.getParameter("keyword");
        List<DocGia> danhSach;
 
        if (keyword != null && !keyword.trim().isEmpty()) {
            danhSach = docGiaDAO.findByName(keyword.trim());
        } else {
            danhSach = docGiaDAO.loadAll();
        }
 
        req.setAttribute("danhSachDocGia", danhSach);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/docgia/list.jsp").forward(req, resp);
    }
 
    private void showFormAdd(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        req.setAttribute("danhSachLoai", loaiDocGiaDAO.loadAll());
        req.getRequestDispatcher("/WEB-INF/views/docgia/form.jsp").forward(req, resp);
    }
 
    private void showFormEdit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maDG = req.getParameter("maDG");
        DocGia dg = docGiaDAO.findById(maDG);
 
        if (dg == null) {
            resp.sendRedirect(req.getContextPath() + "/docgia/list");
            return;
        }
 
        req.setAttribute("docGia", dg);
        req.setAttribute("danhSachLoai", loaiDocGiaDAO.loadAll());
        req.getRequestDispatcher("/WEB-INF/views/docgia/form.jsp").forward(req, resp);
    }
 
    private void detailDocGia(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maDG = req.getParameter("maDG");
        DocGia dg = docGiaDAO.findByIdWithLoai(maDG);
 
        if (dg == null) {
            resp.sendRedirect(req.getContextPath() + "/docgia/list");
            return;
        }
 
        req.setAttribute("docGia", dg);
        req.getRequestDispatcher("/WEB-INF/views/docgia/detail.jsp").forward(req, resp);
    }
 
    private void insertDocGia(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        try {
            DocGia dg = buildDocGiaFromRequest(req);
            boolean ok = docGiaDAO.insert(dg);
 
            if (ok) {
                req.getSession().setAttribute("successMsg", "Thêm độc giả thành công!");
                resp.sendRedirect(req.getContextPath() + "/docgia/list");
            } else {
                req.setAttribute("error", "Thêm độc giả thất bại!");
                req.setAttribute("danhSachLoai", loaiDocGiaDAO.loadAll());
                req.getRequestDispatcher("/WEB-INF/views/docgia/form.jsp").forward(req, resp);
            }
 
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.setAttribute("danhSachLoai", loaiDocGiaDAO.loadAll());
            req.getRequestDispatcher("/WEB-INF/views/docgia/form.jsp").forward(req, resp);
        }
    }
 
    private void updateDocGia(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        try {
            DocGia dg = buildDocGiaFromRequest(req);
            boolean ok = docGiaDAO.update(dg);
 
            if (ok) {
                req.getSession().setAttribute("successMsg", "Cập nhật độc giả thành công!");
                resp.sendRedirect(req.getContextPath() + "/docgia/list");
            } else {
                req.setAttribute("error", "Cập nhật thất bại!");
                req.setAttribute("docGia", dg);
                req.setAttribute("danhSachLoai", loaiDocGiaDAO.loadAll());
                req.getRequestDispatcher("/WEB-INF/views/docgia/form.jsp").forward(req, resp);
            }
 
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.setAttribute("danhSachLoai", loaiDocGiaDAO.loadAll());
            req.getRequestDispatcher("/WEB-INF/views/docgia/form.jsp").forward(req, resp);
        }
    }
 
    private void deleteDocGia(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maDG = req.getParameter("maDG");
        boolean ok = docGiaDAO.delete(maDG);
 
        if (ok) {
            req.getSession().setAttribute("successMsg", "Xóa độc giả thành công!");
        } else {
            req.getSession().setAttribute("errorMsg", "Xóa độc giả thất bại!");
        }
 
        resp.sendRedirect(req.getContextPath() + "/docgia/list");
    }
 
    private DocGia buildDocGiaFromRequest(HttpServletRequest req) {
 
        String maDG = req.getParameter("maDG");
        String tenDG = req.getParameter("tenDG");
        String diaChi = req.getParameter("diaChi");
        String ngaySinhStr = req.getParameter("ngaySinh");
        String gioiTinh = req.getParameter("gioiTinh");
        String email = req.getParameter("email");
        String maLoaiDG = req.getParameter("maLoaiDG");
 
        DocGia dg = new DocGia();
        dg.setMaDG(maDG);
        dg.setTenDG(tenDG);
        dg.setDiaChi(diaChi);
        dg.setGioiTinh(gioiTinh);
        dg.setEmail(email);
 
        if (ngaySinhStr != null && !ngaySinhStr.isEmpty()) {
            dg.setNgaySinh(LocalDate.parse(ngaySinhStr));
        }
 
        if (maLoaiDG != null && !maLoaiDG.isEmpty()) {
            dg.setLoaiDocGia(loaiDocGiaDAO.findById(maLoaiDG));
        }
 
        return dg;
    }
}