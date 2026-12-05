package Servlet;
 
import DAO.TaiKhoanDAO;
import DAO.DocGiaDAO;
import DAO.NhanVienDAO;
import Model.TaiKhoan;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
 
@WebServlet("/taikhoan/*")
public class TaiKhoanServlet extends HttpServlet {
 
    private TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    private DocGiaDAO docGiaDAO = new DocGiaDAO();
    private NhanVienDAO nhanVienDAO = new NhanVienDAO();
 
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        req.setCharacterEncoding("UTF-8");
        String pathInfo = req.getPathInfo();
 
        if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/list")) {
            listTaiKhoan(req, resp);
        } else if (pathInfo.equals("/add")) {
            showFormAdd(req, resp);
        } else if (pathInfo.equals("/edit")) {
            showFormEdit(req, resp);
        } else if (pathInfo.equals("/delete")) {
            deleteTaiKhoan(req, resp);
        } else if (pathInfo.equals("/khoa")) {
            khoaTaiKhoan(req, resp);
        } else if (pathInfo.equals("/mokhoa")) {
            moKhoaTaiKhoan(req, resp);
        } else if (pathInfo.equals("/doi-mat-khau")) {
            req.getRequestDispatcher("/WEB-INF/views/taikhoan/doi-mat-khau.jsp").forward(req, resp);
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
            insertTaiKhoan(req, resp);
        } else if (pathInfo.equals("/edit")) {
            updateTaiKhoan(req, resp);
        } else if (pathInfo.equals("/doi-mat-khau")) {
            doiMatKhau(req, resp);
        }
    }
 
    private void listTaiKhoan(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String keyword = req.getParameter("keyword");
        List<TaiKhoan> danhSach = keyword != null && !keyword.trim().isEmpty()
                ? taiKhoanDAO.findByName(keyword.trim())
                : taiKhoanDAO.loadAll();
 
        req.setAttribute("danhSachTaiKhoan", danhSach);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/taikhoan/list.jsp").forward(req, resp);
    }
 
    private void showFormAdd(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        req.setAttribute("danhSachDocGia", docGiaDAO.loadAll());
        req.setAttribute("danhSachNhanVien", nhanVienDAO.loadAll());
        req.getRequestDispatcher("/WEB-INF/views/taikhoan/form.jsp").forward(req, resp);
    }
 
    private void showFormEdit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maTK = req.getParameter("maTK");
        TaiKhoan tk = taiKhoanDAO.findById(maTK);
 
        if (tk == null) {
            resp.sendRedirect(req.getContextPath() + "/taikhoan/list");
            return;
        }
 
        req.setAttribute("editTaiKhoan", tk);
        req.setAttribute("danhSachDocGia", docGiaDAO.loadAll());
        req.setAttribute("danhSachNhanVien", nhanVienDAO.loadAll());
        req.getRequestDispatcher("/WEB-INF/views/taikhoan/form.jsp").forward(req, resp);
    }
 
    private void insertTaiKhoan(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        try {
            String username = req.getParameter("tenDangNhap");
 
            if (taiKhoanDAO.findByUsername(username.trim()) != null) {
                req.setAttribute("error", "Tên đăng nhập đã tồn tại!");
                req.setAttribute("danhSachDocGia", docGiaDAO.loadAll());
                req.setAttribute("danhSachNhanVien", nhanVienDAO.loadAll());
                req.getRequestDispatcher("/WEB-INF/views/taikhoan/form.jsp").forward(req, resp);
                return;
            }
 
            TaiKhoan tk = buildFromRequest(req, "TK" + System.currentTimeMillis());
            boolean ok = taiKhoanDAO.insert(tk);
 
            req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                    ok ? "Tạo tài khoản thành công!" : "Tạo tài khoản thất bại!");
 
            if (ok) {
                resp.sendRedirect(req.getContextPath() + "/taikhoan/list");
            } else {
                req.setAttribute("danhSachDocGia", docGiaDAO.loadAll());
                req.setAttribute("danhSachNhanVien", nhanVienDAO.loadAll());
                req.getRequestDispatcher("/WEB-INF/views/taikhoan/form.jsp").forward(req, resp);
            }
 
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.setAttribute("danhSachDocGia", docGiaDAO.loadAll());
            req.setAttribute("danhSachNhanVien", nhanVienDAO.loadAll());
            req.getRequestDispatcher("/WEB-INF/views/taikhoan/form.jsp").forward(req, resp);
        }
    }
 
    private void updateTaiKhoan(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maTK = req.getParameter("maTK");
 
        try {
            TaiKhoan tk = buildFromRequest(req, maTK);
 
            // Không cho đổi mật khẩu ở form sửa thông thường; giữ mật khẩu cũ
            TaiKhoan oldTk = taiKhoanDAO.findById(maTK);
            if (oldTk != null) {
                tk.setMatKhau(oldTk.getMatKhau());
            }
 
            boolean ok = taiKhoanDAO.update(tk);
 
            req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                    ok ? "Cập nhật tài khoản thành công!" : "Cập nhật thất bại!");
            resp.sendRedirect(req.getContextPath() + "/taikhoan/list");
 
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.setAttribute("danhSachDocGia", docGiaDAO.loadAll());
            req.setAttribute("danhSachNhanVien", nhanVienDAO.loadAll());
            req.getRequestDispatcher("/WEB-INF/views/taikhoan/form.jsp").forward(req, resp);
        }
    }
 
    private void deleteTaiKhoan(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maTK = req.getParameter("maTK");
        boolean ok = taiKhoanDAO.delete(maTK);
 
        req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                ok ? "Xóa tài khoản thành công!" : "Xóa tài khoản thất bại!");
        resp.sendRedirect(req.getContextPath() + "/taikhoan/list");
    }
 
    // Khóa tài khoản (đổi TrangThai -> "Bị khóa")
    private void khoaTaiKhoan(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        setTrangThai(req, resp, "Bị khóa", "Khóa tài khoản thành công!");
    }
 
    // Mở khóa tài khoản (đổi TrangThai -> "Hoạt động")
    private void moKhoaTaiKhoan(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        setTrangThai(req, resp, "Hoạt động", "Mở khóa tài khoản thành công!");
    }
 
    private void setTrangThai(HttpServletRequest req, HttpServletResponse resp,
            String trangThai, String successMsg) throws IOException {
 
        String maTK = req.getParameter("maTK");
        TaiKhoan tk = taiKhoanDAO.findById(maTK);
 
        if (tk != null) {
            tk.setTrangThai(trangThai);
            boolean ok = taiKhoanDAO.update(tk);
            req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                    ok ? successMsg : "Cập nhật trạng thái thất bại!");
        } else {
            req.getSession().setAttribute("errorMsg", "Không tìm thấy tài khoản!");
        }
 
        resp.sendRedirect(req.getContextPath() + "/taikhoan/list");
    }
 
    // Đổi mật khẩu (người dùng tự đổi mật khẩu của mình)
    private void doiMatKhau(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        HttpSession session = req.getSession(false);
        TaiKhoan tk = session != null ? (TaiKhoan) session.getAttribute("taiKhoan") : null;
 
        if (tk == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
 
        String matKhauCu = req.getParameter("matKhauCu");
        String matKhauMoi = req.getParameter("matKhauMoi");
        String xacNhanMatKhau = req.getParameter("xacNhanMatKhau");
 
        if (matKhauCu == null || !matKhauCu.equals(tk.getMatKhau())) {
            req.setAttribute("error", "Mật khẩu cũ không đúng!");
            req.getRequestDispatcher("/WEB-INF/views/taikhoan/doi-mat-khau.jsp").forward(req, resp);
            return;
        }
 
        if (matKhauMoi == null || matKhauMoi.trim().isEmpty()
                || !matKhauMoi.equals(xacNhanMatKhau)) {
            req.setAttribute("error", "Mật khẩu mới không hợp lệ hoặc không khớp!");
            req.getRequestDispatcher("/WEB-INF/views/taikhoan/doi-mat-khau.jsp").forward(req, resp);
            return;
        }
 
        boolean ok = taiKhoanDAO.changePassword(tk.getMaTK(), matKhauMoi);
 
        if (ok) {
            tk.setMatKhau(matKhauMoi);
            session.setAttribute("taiKhoan", tk);
            req.getSession().setAttribute("successMsg", "Đổi mật khẩu thành công!");
            resp.sendRedirect(req.getContextPath() + "/");
        } else {
            req.setAttribute("error", "Đổi mật khẩu thất bại, vui lòng thử lại!");
            req.getRequestDispatcher("/WEB-INF/views/taikhoan/doi-mat-khau.jsp").forward(req, resp);
        }
    }
 
    private TaiKhoan buildFromRequest(HttpServletRequest req, String maTK) {
 
        String tenDangNhap = req.getParameter("tenDangNhap");
        String matKhau = req.getParameter("matKhau");
        String role = req.getParameter("role");
        String maDG = req.getParameter("maDG");
        String maNV = req.getParameter("maNV");
        String trangThai = req.getParameter("trangThai");
 
        TaiKhoan tk = new TaiKhoan();
        tk.setMaTK(maTK);
        tk.setTenDangNhap(tenDangNhap);
        tk.setMatKhau(matKhau);
        tk.setRole(role);
        tk.setTrangThai(trangThai != null && !trangThai.trim().isEmpty() ? trangThai.trim() : "HoatDong");
 
        if (maDG != null && !maDG.trim().isEmpty()) {
            tk.setDocGia(docGiaDAO.findById(maDG.trim()));
        }
        if (maNV != null && !maNV.trim().isEmpty()) {
            tk.setNhanVien(nhanVienDAO.findById(maNV.trim()));
        }
 
        return tk;
    }
}