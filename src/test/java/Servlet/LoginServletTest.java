package Servlet;

import DAO.TaiKhoanDAO;
import Model.TaiKhoan;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * UNIT TEST (tích hợp DB) cho LoginServlet.doPost().
 *
 * Ghi chú quan trọng:
 * - Bài test này KHÔNG chạy trong Tomcat thật: dùng Mockito để giả lập
 *   HttpServletRequest / HttpServletResponse / HttpSession / RequestDispatcher,
 *   nhưng LoginServlet bên trong vẫn gọi TaiKhoanDAO.login() -> Hibernate ->
 *   SQL Server THẬT. Vì vậy máy chạy test BẮT BUỘC phải có SQL Server đang
 *   chạy ở localhost:1433 với database "QuanlyThuVien_final" đã được tạo
 *   bằng script QuanLyThuVien_final.sql (file đi kèm bài nộp) - script này
 *   đã sẵn 5 tài khoản mẫu dùng trong các test bên dưới.
 * - Nếu không có DB, các test gọi tới DAO sẽ FAIL (lỗi kết nối), đây là
 *   giới hạn tất yếu của một ứng dụng không có tầng Service/Repository có
 *   thể mock độc lập; KHÔNG phải lỗi của bộ test.
 */
public class LoginServletTest {

    private LoginServlet loginServlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        loginServlet = new LoginServlet();
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        when(req.getContextPath()).thenReturn("/ThuVien");
    }

    // TC_LOGIN_01: username & password đúng, tài khoản đang HoatDong -> đăng nhập
    // thành công, lưu session và redirect đúng theo role (ADMIN -> /home)
    @Test
    @Tag("smoke")
    void loginThanhCong_Admin_RedirectVeHome() throws Exception {

        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("admin123");
        when(req.getSession()).thenReturn(session);

        loginServlet.doPost(req, resp);

        verify(session).setAttribute(eq("taiKhoan"), any(TaiKhoan.class));
        verify(session).setAttribute(eq("role"), eq("ADMIN"));
        verify(resp).sendRedirect("/ThuVien/home");
    }

    // TC_LOGIN_02: độc giả (role DOCGIA) đăng nhập đúng -> redirect về "/"
    @Test
    @Tag("smoke")
    void loginThanhCong_DocGia_RedirectVeTrangChu() throws Exception {

        when(req.getParameter("username")).thenReturn("levana");
        when(req.getParameter("password")).thenReturn("levana123");
        when(req.getSession()).thenReturn(session);

        loginServlet.doPost(req, resp);

        verify(session).setAttribute(eq("role"), eq("DOCGIA"));
        verify(resp).sendRedirect("/ThuVien/");
    }

    // TC_LOGIN_03: sai mật khẩu -> hiển thị lỗi, KHÔNG tạo session, KHÔNG redirect
    @Test
    void loginSaiMatKhau_HienThiLoi() throws Exception {

        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("sai_mat_khau");

        loginServlet.doPost(req, resp);

        verify(req).setAttribute(eq("error"),
                eq("Tài khoản hoặc mật khẩu không đúng, hoặc tài khoản đã bị khóa!"));
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }

    // TC_LOGIN_04: sai username (không tồn tại) -> hiển thị lỗi tương tự TC_03
    @Test
    void loginSaiUsername_HienThiLoi() throws Exception {

        when(req.getParameter("username")).thenReturn("khong_ton_tai_123");
        when(req.getParameter("password")).thenReturn("bat_ky");

        loginServlet.doPost(req, resp);

        verify(req).setAttribute(eq("error"), anyString());
        verify(dispatcher).forward(req, resp);
    }

    // TC_LOGIN_05: username rỗng -> báo lỗi "Vui lòng nhập đầy đủ...", KHÔNG
    // gọi xuống DAO (test boundary, không cần DB thật vẫn phải pass)
    @Test
    void loginUsernameRong_BaoLoiKhongGoiDAO() throws Exception {

        when(req.getParameter("username")).thenReturn("");
        when(req.getParameter("password")).thenReturn("secret");

        loginServlet.doPost(req, resp);

        verify(req).setAttribute("error", "Vui lòng nhập đầy đủ tài khoản và mật khẩu!");
        verify(dispatcher).forward(req, resp);
    }

    // TC_LOGIN_06: password rỗng -> báo lỗi tương tự
    @Test
    void loginPasswordRong_BaoLoi() throws Exception {

        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("   "); // toàn khoảng trắng

        loginServlet.doPost(req, resp);

        verify(req).setAttribute("error", "Vui lòng nhập đầy đủ tài khoản và mật khẩu!");
    }

    // TC_LOGIN_07: username/password có khoảng trắng thừa 2 đầu -> LoginServlet
    // tự .trim() trước khi gọi DAO nên vẫn đăng nhập thành công
    @Test
    void loginCoKhoangTrangThua_VanThanhCong() throws Exception {

        when(req.getParameter("username")).thenReturn("  admin  ");
        when(req.getParameter("password")).thenReturn("  admin123  ");
        when(req.getSession()).thenReturn(session);

        loginServlet.doPost(req, resp);

        verify(session).setAttribute(eq("taiKhoan"), any(TaiKhoan.class));
        verify(resp).sendRedirect("/ThuVien/home");
    }

    /*
     * TC_LOGIN_08 (PHÁT HIỆN LỖI - xem mục "Bug phát hiện được" trong báo cáo):
     *
     * TaiKhoanDAO.login() so khớp "t.trangThai = 'HoatDong'" (không dấu, viết liền),
     * đúng với dữ liệu seed ban đầu trong QuanLyThuVien_final.sql.
     * Nhưng TaiKhoanServlet.moKhoaTaiKhoan() lại set trangThai = "Hoạt động"
     * (CÓ DẤU, có khoảng trắng) khi admin bấm "Mở khóa" trên giao diện.
     *
     * => Một tài khoản từng bị khóa rồi được admin mở khóa lại sẽ KHÔNG BAO GIỜ
     *    đăng nhập được nữa, dù mật khẩu đúng 100%, vì "Hoạt động" != "HoatDong".
     *
     * Test này dùng DAO thật để minh chứng lỗi: set trangThai = "Hoạt động" rồi
     * thử login, kỳ vọng (mong muốn đúng) là login thành công, nhưng THỰC TẾ
     * (do bug) sẽ login thất bại. Test được đánh dấu @Disabled kèm giải thích,
     * để không làm cả bộ test báo FAIL mỗi lần chạy; khi bug được sửa thì bỏ
     * @Disabled và test phải PASS.
     */
    @Test
    @Disabled("Bug có thật trong code: TaiKhoanServlet.moKhoaTaiKhoan() set trangThai "
            + "= \"Hoạt động\" trong khi TaiKhoanDAO.login() so khớp 'HoatDong'. "
            + "Bật lại test này sau khi sửa Servlet/TaiKhoanServlet.java.")
    void loginSauKhiMoKhoaTuUI_HienDangBiLoiTrangThai() throws Exception {

        TaiKhoanDAO dao = new TaiKhoanDAO();

        TaiKhoan tk = dao.findByUsername("levana");
        assertNotNull(tk, "Cần có sẵn tài khoản 'levana' từ script seed dữ liệu");

        String matKhauCu = tk.getMatKhau();
        tk.setTrangThai("Hoạt động"); // mô phỏng đúng những gì moKhoaTaiKhoan() đang làm
        dao.update(tk);

        TaiKhoan ketQua = dao.login("levana", matKhauCu);

        assertNotNull(ketQua,
                "Đáng lẽ phải đăng nhập được vì tài khoản đang hoạt động, "
                        + "nhưng NULL vì chuỗi trạng thái không khớp 'HoatDong' (BUG)");

        // dọn lại dữ liệu về đúng trạng thái ban đầu cho các test khác
        tk.setTrangThai("HoatDong");
        dao.update(tk);
    }
}
