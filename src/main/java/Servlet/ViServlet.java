package Servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import DAO.ViDAO;
import Model.LichSuVi;
import Model.TaiKhoan;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// Trang "Ví của tôi" cho độc giả: xem số dư hiện tại + lịch sử các lần
// cộng tiền (hoàn tiền hủy đơn) / trừ tiền (nếu có dùng ví để thanh toán).
@WebServlet("/vi/*")
public class ViServlet extends HttpServlet {

    private final ViDAO viDAO = new ViDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        TaiKhoan taiKhoan = session != null ? (TaiKhoan) session.getAttribute("taiKhoan") : null;

        if (taiKhoan == null || taiKhoan.getDocGia() == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String maDG = taiKhoan.getDocGia().getMaDG();

        BigDecimal soDu = viDAO.laySoDu(maDG);
        List<LichSuVi> lichSu = viDAO.layLichSu(maDG);

        req.setAttribute("soDu", soDu);
        req.setAttribute("lichSu", lichSu);

        req.getRequestDispatcher("/WEB-INF/views/docgia/vi.jsp").forward(req, resp);
    }

}