package Servlet;
 
import DAO.PhieuPhatDAO;
import DAO.ChiTietPhieuMuonDAO;
import Model.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
 
@WebServlet("/phieuphat/*")
public class PhieuPhatServlet extends HttpServlet {
 
    private PhieuPhatDAO phieuPhatDAO = new PhieuPhatDAO();
    private ChiTietPhieuMuonDAO chiTietDAO = new ChiTietPhieuMuonDAO();
 
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        req.setCharacterEncoding("UTF-8");
        String pathInfo = req.getPathInfo();
 
        if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/list")) {
            listPhieuPhat(req, resp);
        } else if (pathInfo.equals("/add")) {
            showFormAdd(req, resp);
        } else if (pathInfo.equals("/detail")) {
            detailPhieuPhat(req, resp);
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
            insertPhieuPhat(req, resp);
        } else if (pathInfo.equals("/thanhtoan")) {
            thanhToanPhieuPhat(req, resp);
        }
    }
 
    private void listPhieuPhat(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String trangThai = req.getParameter("trangThai");
        List<PhieuPhat> danhSach;
 
        if (trangThai != null && !trangThai.trim().isEmpty()) {
            danhSach = phieuPhatDAO.findByTrangThaiThanhToan(trangThai.trim());
        } else {
            danhSach = phieuPhatDAO.loadAll();
        }
 
        req.setAttribute("danhSachPhieuPhat", danhSach);
        req.setAttribute("trangThaiFilter", trangThai);
        req.getRequestDispatcher("/WEB-INF/views/phieuphat/list.jsp").forward(req, resp);
    }
 
    private void showFormAdd(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        // Truyền vào thông tin chi tiết phiếu mượn để lập phiếu phạt
        String maCuonSach = req.getParameter("maCuonSach");
        String maSach = req.getParameter("maSach");
        String soPhieu = req.getParameter("soPhieu");
 
        req.setAttribute("maCuonSach", maCuonSach);
        req.setAttribute("maSach", maSach);
        req.setAttribute("soPhieu", soPhieu);
        req.getRequestDispatcher("/WEB-INF/views/phieuphat/form.jsp").forward(req, resp);
    }
 
    private void detailPhieuPhat(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maPhieuPhat = req.getParameter("maPhieuPhat");
        PhieuPhat pp = phieuPhatDAO.findById(maPhieuPhat);
 
        if (pp == null) {
            resp.sendRedirect(req.getContextPath() + "/phieuphat/list");
            return;
        }
 
        req.setAttribute("phieuPhat", pp);
        req.getRequestDispatcher("/WEB-INF/views/phieuphat/detail.jsp").forward(req, resp);
    }
 
    private void insertPhieuPhat(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        try {
            String maCuonSach = req.getParameter("maCuonSach");
            String maSach = req.getParameter("maSach");
            String soPhieu = req.getParameter("soPhieu");
            String lyDo = req.getParameter("lyDoPhat");
            String soTienStr = req.getParameter("soTienPhat");
 
            ChiTietPhieuMuonId ctId = new ChiTietPhieuMuonId(maCuonSach, maSach, soPhieu);
            ChiTietPhieuMuon ct = chiTietDAO.findById(ctId);
 
            if (ct == null) {
                req.getSession().setAttribute("errorMsg", "Không tìm thấy chi tiết phiếu mượn!");
                resp.sendRedirect(req.getContextPath() + "/phieuphat/list");
                return;
            }
 
            PhieuPhat pp = new PhieuPhat();
            pp.setMaPhieuPhat("PP" + System.currentTimeMillis());
            pp.setChiTietPhieuMuon(ct);
            pp.setLyDoPhat(lyDo);
            pp.setSoTienPhat(new BigDecimal(soTienStr));
            pp.setTrangThaiThanhToan("Chưa thanh toán");
 
            boolean ok = phieuPhatDAO.insert(pp);
 
            if (ok) {
                req.getSession().setAttribute("successMsg", "Lập phiếu phạt thành công!");
                resp.sendRedirect(req.getContextPath() + "/phieuphat/list");
            } else {
                req.setAttribute("error", "Lập phiếu phạt thất bại!");
                req.getRequestDispatcher("/WEB-INF/views/phieuphat/form.jsp").forward(req, resp);
            }
 
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/phieuphat/form.jsp").forward(req, resp);
        }
    }
 
    // Cập nhật trạng thái thanh toán
    private void thanhToanPhieuPhat(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maPhieuPhat = req.getParameter("maPhieuPhat");
        PhieuPhat pp = phieuPhatDAO.findById(maPhieuPhat);
 
        if (pp != null) {
            pp.setTrangThaiThanhToan("Đã thanh toán");
            phieuPhatDAO.update(pp);
            req.getSession().setAttribute("successMsg", "Thanh toán phiếu phạt thành công!");
        } else {
            req.getSession().setAttribute("errorMsg", "Không tìm thấy phiếu phạt!");
        }
 
        resp.sendRedirect(req.getContextPath() + "/phieuphat/list");
    }
}