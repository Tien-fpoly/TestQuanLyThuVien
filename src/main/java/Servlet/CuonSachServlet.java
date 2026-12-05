package Servlet;
 
import DAO.CuonSachDAO;
import DAO.SachDAO;
import Model.CuonSach;
import Model.CuonSachId;
import Model.Sach;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.time.LocalDate;
@WebServlet("/cuonsach/*")
public class CuonSachServlet extends HttpServlet {
 
    private CuonSachDAO cuonSachDAO = new CuonSachDAO();
    private SachDAO sachDAO = new SachDAO();
 
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        req.setCharacterEncoding("UTF-8");
        String pathInfo = req.getPathInfo();
 
        if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/list")) {
            listCuonSach(req, resp);
        } else if (pathInfo.equals("/add")) {
            showFormAdd(req, resp);
        } else if (pathInfo.equals("/edit")) {
            showFormEdit(req, resp);
        } else if (pathInfo.equals("/delete")) {
            deleteCuonSach(req, resp);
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
            insertCuonSach(req, resp);
        } else if (pathInfo.equals("/edit")) {
            updateCuonSach(req, resp);
        }
    }
 
    private void listCuonSach(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String keyword = req.getParameter("keyword");
        String trangThai = req.getParameter("trangThai");
        List<CuonSach> danhSach;
 
        if (trangThai != null && !trangThai.trim().isEmpty()) {
            danhSach = cuonSachDAO.findByTrangThai(trangThai.trim());
        } else if (keyword != null && !keyword.trim().isEmpty()) {
            danhSach = cuonSachDAO.findByName(keyword.trim());
        } else {
            danhSach = cuonSachDAO.loadAll();
        }
 
        req.setAttribute("danhSachCuonSach", danhSach);
        req.setAttribute("keyword", keyword);
        req.setAttribute("trangThaiFilter", trangThai);
        req.getRequestDispatcher("/WEB-INF/views/cuonsach/list.jsp").forward(req, resp);
    }
 
    private void showFormAdd(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        req.setAttribute("danhSachSach", sachDAO.loadAll());
        req.getRequestDispatcher("/WEB-INF/views/cuonsach/form.jsp").forward(req, resp);
    }
 
    private void showFormEdit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maSach = req.getParameter("maSach");
        String maCuonSach = req.getParameter("maCuonSach");
 
        CuonSach cs = cuonSachDAO.findById(new CuonSachId(maSach, maCuonSach));
 
        if (cs == null) {
            resp.sendRedirect(req.getContextPath() + "/cuonsach/list");
            return;
        }
 
        req.setAttribute("cuonSach", cs);
        req.setAttribute("danhSachSach", sachDAO.loadAll());
        req.getRequestDispatcher("/WEB-INF/views/cuonsach/form.jsp").forward(req, resp);
    }
 
    private void insertCuonSach(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            String maSach = req.getParameter("maSach");
            String maCuonSach = req.getParameter("maCuonSach");
            String tinhTrang = req.getParameter("tinhTrang");
            String trangThai = req.getParameter("trangThai");
            String soLuongStr = req.getParameter("soLuong");

            Sach sach = sachDAO.findById(maSach);
            if (sach == null) {
                req.setAttribute("error", "Sách không tồn tại!");
                req.setAttribute("danhSachSach", sachDAO.loadAll());
                req.getRequestDispatcher("/WEB-INF/views/cuonsach/form.jsp").forward(req, resp);
                return;
            }

            int soLuong = 1;
            if (soLuongStr != null && !soLuongStr.trim().isEmpty()) {
                soLuong = Integer.parseInt(soLuongStr.trim());
                if (soLuong < 1) soLuong = 1;
            }

            String tinhTrangCuoi = tinhTrang;
            String trangThaiCuoi = trangThai != null && !trangThai.trim().isEmpty() ? trangThai.trim() : "Có sẵn";
            LocalDate now = LocalDate.now();

            boolean ok = true;
            int daThem = 0;

            for (int i = 0; i < soLuong; i++) {

                // Chỉ dùng mã tự nhập khi thêm đúng 1 cuốn; thêm nhiều cuốn
                // cùng lúc thì luôn tự sinh mã riêng cho từng cuốn để tránh trùng.
                String maCuonSachCuoi = (soLuong == 1 && maCuonSach != null && !maCuonSach.trim().isEmpty())
                        ? maCuonSach.trim()
                        : "CS" + System.currentTimeMillis() + i;

                CuonSachId id = new CuonSachId(maSach, maCuonSachCuoi);

                boolean okThis = cuonSachDAO.insertCuonSach(id, tinhTrangCuoi, trangThaiCuoi, now, now);

                if (okThis) {
                    daThem++;
                } else {
                    ok = false;
                }
            }

            if (daThem > 0) {
                // Đồng bộ lại Sach.SoLuong = số cuốn đang "Có sẵn" (khả dụng để mượn),
                // chỉ tính 1 lần sau khi thêm xong toàn bộ, không tính lặp lại từng cuốn.
                sach.setSoLuong((int) cuonSachDAO.countAvailableBySach(maSach));
                sachDAO.update(sach);
            }

            if (ok) {
                req.getSession().setAttribute("successMsg", "Thêm " + daThem + " cuốn sách thành công!");
                resp.sendRedirect(req.getContextPath() + "/cuonsach/list");
            } else {
                req.setAttribute("error", "Chỉ thêm được " + daThem + "/" + soLuong + " cuốn (có mã bị trùng hoặc lỗi khác)!");
                req.setAttribute("danhSachSach", sachDAO.loadAll());
                req.getRequestDispatcher("/WEB-INF/views/cuonsach/form.jsp").forward(req, resp);
            }

        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.setAttribute("danhSachSach", sachDAO.loadAll());
            req.getRequestDispatcher("/WEB-INF/views/cuonsach/form.jsp").forward(req, resp);
        }
    }
 
    private void updateCuonSach(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        try {
            String maSach = req.getParameter("maSach");
            String maCuonSach = req.getParameter("maCuonSach");
            String tinhTrang = req.getParameter("tinhTrang");
            String trangThai = req.getParameter("trangThai");
 
            CuonSach cs = cuonSachDAO.findById(new CuonSachId(maSach, maCuonSach));
            if (cs == null) {
                req.getSession().setAttribute("errorMsg", "Không tìm thấy cuốn sách!");
                resp.sendRedirect(req.getContextPath() + "/cuonsach/list");
                return;
            }
 
            cs.setTinhTrang(tinhTrang);
            cs.setTrangThai(trangThai);
            cs.setNgayCapNhat(LocalDate.now());
 
            boolean ok = cuonSachDAO.update(cs);
 
            if (ok) {
                // Đồng bộ lại Sach.SoLuong = số cuốn đang "Có sẵn" (khả dụng để mượn)
                Sach sach = sachDAO.findById(maSach);
                if (sach != null) {
                    sach.setSoLuong((int) cuonSachDAO.countAvailableBySach(maSach));
                    sachDAO.update(sach);
                }
            }
 
            req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                    ok ? "Cập nhật cuốn sách thành công!" : "Cập nhật thất bại!");
            resp.sendRedirect(req.getContextPath() + "/cuonsach/list");
 
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.setAttribute("danhSachSach", sachDAO.loadAll());
            req.getRequestDispatcher("/WEB-INF/views/cuonsach/form.jsp").forward(req, resp);
        }
    }
 
    private void deleteCuonSach(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maSach = req.getParameter("maSach");
        String maCuonSach = req.getParameter("maCuonSach");
 
        boolean ok = cuonSachDAO.delete(new CuonSachId(maSach, maCuonSach));
 
        if (ok) {
            // Đồng bộ lại Sach.SoLuong = số cuốn đang "Có sẵn" (khả dụng để mượn)
            Sach sach = sachDAO.findById(maSach);
            if (sach != null) {
                sach.setSoLuong((int) cuonSachDAO.countAvailableBySach(maSach));
                sachDAO.update(sach);
            }
        }
 
        req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                ok ? "Xóa cuốn sách thành công!" : "Xóa cuốn sách thất bại!");
        resp.sendRedirect(req.getContextPath() + "/cuonsach/list");
    }
}