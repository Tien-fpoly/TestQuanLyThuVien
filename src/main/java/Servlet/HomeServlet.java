package Servlet;

import DAO.SachDAO;
import Model.Sach;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

@WebServlet({"/", "/home"})
public class HomeServlet extends HttpServlet {

    private SachDAO sachDAO = new SachDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Do mapping "/" nên servlet này bắt luôn mọi request không
        // khớp servlet nào khác, kể cả file tĩnh (ảnh, icon...) chưa có
        // servlet riêng phục vụ. Nếu path trông giống file tĩnh (có dấu
        // "." trong tên, ví dụ /images/logo/favicon.svg) thì tự đọc và
        // trả file đó ra, thay vì forward nhầm về home.jsp.
        String path = request.getRequestURI().substring(request.getContextPath().length());

        if (path.contains(".")) {
            try (InputStream in = getServletContext().getResourceAsStream(path)) {

                if (in == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                String contentType = getServletContext().getMimeType(path);
                response.setContentType(contentType != null ? contentType : "application/octet-stream");

                try (OutputStream out = response.getOutputStream()) {
                    in.transferTo(out);
                }
            }
            return;
        }

        List<Sach> danhSachSach = sachDAO.loadAll();

        request.setAttribute("danhSachSach", danhSachSach);

        request.getRequestDispatcher("/jsp/home.jsp")
                .forward(request, response);
    }
}