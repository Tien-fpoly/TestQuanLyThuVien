package Servlet;

import DAO.TaiKhoanDAO;
import Model.TaiKhoan;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    // GET: hiện trang login
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Nếu đã đăng nhập rồi thì redirect về trang chủ
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("taiKhoan") != null) {
            resp.sendRedirect(req.getContextPath() + "/");
            return;
        }

        req.getRequestDispatcher("/jsp/login.jsp").forward(req, resp);
    }

    // POST: xử lý đăng nhập
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String username = req.getParameter("username");
        String password = req.getParameter("password");

        // Validate không được để trống
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            req.setAttribute("error", "Vui lòng nhập đầy đủ tài khoản và mật khẩu!");
            req.getRequestDispatcher("/jsp/login.jsp").forward(req, resp);
            return;
        }

        TaiKhoan tk = taiKhoanDAO.login(username.trim(), password.trim());

        if (tk == null) {
            req.setAttribute("error", "Tài khoản hoặc mật khẩu không đúng, hoặc tài khoản đã bị khóa!");
            req.getRequestDispatcher("/jsp/login.jsp").forward(req, resp);
            return;
        }

        // Lưu vào session
        HttpSession session = req.getSession();
        session.setAttribute("taiKhoan", tk);
        session.setAttribute("role", tk.getRole());

        // Phân quyền redirect theo role
        // /admin/dashboard và /thuthu/dashboard KHÔNG có servlet nào xử lý
       
        // đang hoạt động thật (/sach/list) cho tới khi có dashboard riêng.
        switch (tk.getRole()) {
            case "ADMIN":
            case "THUTHU":
                resp.sendRedirect(req.getContextPath() + "/home");
                break;
            case "DOCGIA":
            default:
                resp.sendRedirect(req.getContextPath() + "/");
                break;
        }
    }
}