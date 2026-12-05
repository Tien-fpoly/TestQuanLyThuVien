package Servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

@WebServlet("/images/books/*")
public class ImageServlet extends HttpServlet {

    // Thư mục CỐ ĐỊNH lưu ảnh sách mới upload, nằm NGOÀI thư mục deploy của
    // Eclipse/Maven để không bị build/publish lại xóa mất ảnh.
    public static final String UPLOAD_DIR = "D:/ThuVien-uploads/images/books/";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String fileName = req.getPathInfo(); // dạng "/tenfile.jpg"

        if (fileName == null || fileName.equals("/")) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        fileName = fileName.substring(1); // bỏ dấu "/" ở đầu

        File file = new File(UPLOAD_DIR + fileName);

        if (file.exists() && file.isFile()) {
            // Ảnh mới upload -> đọc từ thư mục cố định ngoài project
            String contentType = getServletContext().getMimeType(file.getName());
            resp.setContentType(contentType != null ? contentType : "application/octet-stream");
            resp.setContentLengthLong(file.length());

            try (FileInputStream in = new FileInputStream(file);
                 OutputStream out = resp.getOutputStream()) {
                in.transferTo(out);
            }
            return;
        }

        // Không có trong thư mục upload -> thử ảnh có sẵn đóng gói cùng project
        // (VD no-image.png, ảnh mẫu có sẵn từ trước)
        try (InputStream in = getServletContext().getResourceAsStream("/images/books/" + fileName)) {

            if (in == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            String contentType = getServletContext().getMimeType(fileName);
            resp.setContentType(contentType != null ? contentType : "application/octet-stream");

            try (OutputStream out = resp.getOutputStream()) {
                in.transferTo(out);
            }
        }
    }
}