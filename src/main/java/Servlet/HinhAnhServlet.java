package Servlet;

import DAO.HinhAnhDAO;
import DAO.SachDAO;
import Model.HinhAnh;
import Model.Sach;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.Part;

@WebServlet("/hinhanh/*")
@MultipartConfig(
	    fileSizeThreshold = 1024 * 1024,
	    maxFileSize = 5 * 1024 * 1024,
	    maxRequestSize = 20 * 1024 * 1024
	)
public class HinhAnhServlet extends HttpServlet {

    private HinhAnhDAO hinhAnhDAO = new HinhAnhDAO();
    private SachDAO sachDAO = new SachDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String pathInfo = req.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/list")) {
            listHinhAnh(req, resp);
        } else if (pathInfo.equals("/theo-sach")) {
            listByBook(req, resp);
        } else if (pathInfo.equals("/add")) {
            showFormAdd(req, resp);
        } else if (pathInfo.equals("/delete")) {
            deleteHinhAnh(req, resp);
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
            insertHinhAnh(req, resp);
        }
    }

    private void listHinhAnh(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String keyword = req.getParameter("keyword");
        List<HinhAnh> danhSach = keyword != null && !keyword.trim().isEmpty()
                ? hinhAnhDAO.findByName(keyword.trim())
                : hinhAnhDAO.loadAll();

        req.setAttribute("danhSachHinhAnh", danhSach);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/hinhanh/list.jsp").forward(req, resp);
    }

    // Xem toàn bộ hình ảnh của 1 cuốn sách (dùng ở trang chi tiết sách)
    private void listByBook(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String maSach = req.getParameter("maSach");
        List<HinhAnh> danhSach = hinhAnhDAO.findBySach(maSach);

        req.setAttribute("danhSachHinhAnh", danhSach);
        req.setAttribute("maSach", maSach);
        req.getRequestDispatcher("/WEB-INF/views/hinhanh/theo-sach.jsp").forward(req, resp);
    }

    private void showFormAdd(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setAttribute("danhSachSach", sachDAO.loadAll());
        req.getRequestDispatcher("/WEB-INF/views/hinhanh/form.jsp").forward(req, resp);
    }

    private void insertHinhAnh(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            String maHinhAnh = req.getParameter("maHinhAnh");
            String maSach = req.getParameter("maSach");

            Sach sach = sachDAO.findById(maSach);
            if (sach == null) {
                req.setAttribute("error", "Sách không tồn tại!");
                req.setAttribute("danhSachSach", sachDAO.loadAll());
                req.getRequestDispatcher("/WEB-INF/views/hinhanh/form.jsp").forward(req, resp);
                return;
            }

            // Đọc file ảnh thật được upload (trước đây chỉ nhận tên text, không lưu file)
            Part imagePart = req.getPart("imageFile");

            if (imagePart == null || imagePart.getSize() == 0) {
                req.setAttribute("error", "Vui lòng chọn một file ảnh để upload!");
                req.setAttribute("danhSachSach", sachDAO.loadAll());
                req.getRequestDispatcher("/WEB-INF/views/hinhanh/form.jsp").forward(req, resp);
                return;
            }

            String tenHinhAnh = saveImage(imagePart, req);

            HinhAnh ha = new HinhAnh();
            ha.setMaHinhAnh(maHinhAnh != null && !maHinhAnh.trim().isEmpty()
                    ? maHinhAnh.trim() : "HA" + System.currentTimeMillis());
            ha.setTenHinhAnh(tenHinhAnh);
            ha.setSach(sach);

            boolean ok = hinhAnhDAO.insert(ha);

            if (ok) {
                req.getSession().setAttribute("successMsg", "Thêm hình ảnh thành công!");
                resp.sendRedirect(req.getContextPath() + "/hinhanh/theo-sach?maSach=" + maSach);
            } else {
                req.setAttribute("error", "Thêm hình ảnh thất bại!");
                req.setAttribute("danhSachSach", sachDAO.loadAll());
                req.getRequestDispatcher("/WEB-INF/views/hinhanh/form.jsp").forward(req, resp);
            }

        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.setAttribute("danhSachSach", sachDAO.loadAll());
            req.getRequestDispatcher("/WEB-INF/views/hinhanh/form.jsp").forward(req, resp);
        }
    }

 // Upload ảnh — lưu vào /images/books (giống ảnh bìa Sach, do SachServlet đang dùng)
    private String saveImage(Part part, HttpServletRequest req) throws IOException {

        String originalName = Paths.get(part.getSubmittedFileName()).getFileName().toString();

        String extension = "";
        int index = originalName.lastIndexOf(".");
        if (index >= 0) {
            extension = originalName.substring(index);
        }

        String fileName = UUID.randomUUID().toString() + extension;

        String uploadPath = req.getServletContext().getRealPath("/images/books");

        File folder = new File(uploadPath);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        part.write(uploadPath + File.separator + fileName);

        return fileName;
    }

    private void deleteHinhAnh(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String maHinhAnh = req.getParameter("maHinhAnh");
        HinhAnh ha = hinhAnhDAO.findById(maHinhAnh);
        String maSach = ha != null && ha.getSach() != null ? ha.getSach().getMaSach() : null;

        boolean ok = hinhAnhDAO.delete(maHinhAnh);
        req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                ok ? "Xóa hình ảnh thành công!" : "Xóa hình ảnh thất bại!");

        if (maSach != null) {
            resp.sendRedirect(req.getContextPath() + "/hinhanh/theo-sach?maSach=" + maSach);
        } else {
            resp.sendRedirect(req.getContextPath() + "/hinhanh/list");
        }
    }
}