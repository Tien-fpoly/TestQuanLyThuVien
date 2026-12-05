package Servlet;

import DAO.DocGiaDAO;
import DAO.TaiKhoanDAO;
import Model.DocGia;
import Model.TaiKhoan;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.json.JSONObject;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

@WebServlet("/login-google")
public class GoogleLoginServlet extends HttpServlet {

    // Client ID lấy từ Google Cloud Console (bước 0) - THAY bằng Client ID thật của bạn
	private static final String GOOGLE_CLIENT_ID = "551895422435-um6e31r45eqtknodof3qbra4ikb9so80.apps.googleusercontent.com";

    private DocGiaDAO docGiaDAO = new DocGiaDAO();
    private TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String credential = req.getParameter("credential");

        if (credential == null || credential.trim().isEmpty()) {
            req.setAttribute("error", "Đăng nhập Google thất bại!");
            req.getRequestDispatcher("/jsp/login.jsp").forward(req, resp);
            return;
        }

        try {
            // Google's tokeninfo endpoint tự kiểm tra chữ ký + hạn sử dụng của
            // token, mình chỉ cần đối chiếu lại "aud" để chắc chắn token này
            // được cấp cho đúng app của mình, không phải app khác.
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://oauth2.googleapis.com/tokeninfo?id_token=" + credential))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                req.setAttribute("error", "Token Google không hợp lệ hoặc đã hết hạn!");
                req.getRequestDispatcher("/jsp/login.jsp").forward(req, resp);
                return;
            }

            JSONObject json = new JSONObject(response.body());

            String aud = json.optString("aud", "");
            boolean emailVerified = "true".equals(json.optString("email_verified", "false"));

            if (!GOOGLE_CLIENT_ID.equals(aud) || !emailVerified) {
                req.setAttribute("error", "Xác thực Google thất bại!");
                req.getRequestDispatcher("/jsp/login.jsp").forward(req, resp);
                return;
            }

            String email = json.optString("email", "");
            String ten = json.optString("name", email);
            String avatar = json.optString("picture", "");

            if (email.isEmpty()) {
                req.setAttribute("error", "Không lấy được email từ tài khoản Google!");
                req.getRequestDispatcher("/jsp/login.jsp").forward(req, resp);
                return;
            }

            // Tìm độc giả theo email, chưa có thì tạo mới
            DocGia dg = docGiaDAO.findByEmail(email);

            if (dg == null) {
                dg = new DocGia();
                dg.setMaDG("DG" + System.currentTimeMillis());
                dg.setTenDG(ten);
                dg.setEmail(email);
                dg.setAvatar(avatar);
                docGiaDAO.insert(dg);
            }

            // Tìm tài khoản gắn với độc giả này, chưa có thì tạo mới với role DOCGIA
            TaiKhoan tk = taiKhoanDAO.findByDocGia(dg.getMaDG());

            if (tk == null) {
                tk = new TaiKhoan();
                tk.setMaTK("TK" + System.currentTimeMillis());
                tk.setTenDangNhap(email);
                // Đăng nhập Google không dùng mật khẩu, sinh chuỗi ngẫu nhiên cho
                // đủ ràng buộc NOT NULL; không ai đăng nhập được bằng chuỗi này qua form thường.
                tk.setMatKhau(UUID.randomUUID().toString());
                tk.setRole("DOCGIA");
                tk.setDocGia(dg);
                tk.setTrangThai("HoatDong");
                taiKhoanDAO.insert(tk);
            }

            if (!"HoatDong".equals(tk.getTrangThai())) {
                req.setAttribute("error", "Tài khoản đã bị khóa!");
                req.getRequestDispatcher("/jsp/login.jsp").forward(req, resp);
                return;
            }

            HttpSession session = req.getSession();
            session.setAttribute("taiKhoan", tk);
            session.setAttribute("role", tk.getRole());

            resp.sendRedirect(req.getContextPath() + "/");

        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi đăng nhập Google: " + e.getMessage());
            req.getRequestDispatcher("/jsp/login.jsp").forward(req, resp);
        }
    }
}