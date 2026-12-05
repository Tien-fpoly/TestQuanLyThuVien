package Servlet;

import DAO.ThongKeDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;

@WebServlet("/thongke/*")
public class ThongKeServlet extends HttpServlet {

    private ThongKeDAO thongKeDAO = new ThongKeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        int thang;
        int nam;

        try {
            thang = Integer.parseInt(req.getParameter("thang"));
        } catch (Exception e) {
            thang = LocalDate.now().getMonthValue();
        }

        try {
            nam = Integer.parseInt(req.getParameter("nam"));
        } catch (Exception e) {
            nam = LocalDate.now().getYear();
        }

        if (thang < 1 || thang > 12) {
            thang = LocalDate.now().getMonthValue();
        }

        YearMonth ym = YearMonth.of(nam, thang);
        LocalDate dauThang = ym.atDay(1);
        LocalDate cuoiThang = ym.atEndOfMonth();

        req.setAttribute("soSachThem", thongKeDAO.demSachThemTrongThang(dauThang, cuoiThang));
        req.setAttribute("soSachDaMuon", thongKeDAO.demSachDaMuonTrongThang(dauThang, cuoiThang));
        req.setAttribute("soSachDaBan", thongKeDAO.demSachDaBanTrongThang(dauThang, cuoiThang));
        req.setAttribute("soSachHong", thongKeDAO.demSachHongTrongThang(dauThang, cuoiThang));
        req.setAttribute("soSachMat", thongKeDAO.demSachMatTrongThang(dauThang, cuoiThang));
        req.setAttribute("doanhThu", thongKeDAO.doanhThuTrongThang(dauThang, cuoiThang));
        req.setAttribute("docGiaHoatDongNhat", thongKeDAO.docGiaHoatDongNhieuNhat(dauThang, cuoiThang));

        req.setAttribute("thangChon", thang);
        req.setAttribute("namChon", nam);

        req.getRequestDispatcher("/WEB-INF/views/thongke/list.jsp").forward(req, resp);
    }
}