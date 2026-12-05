package Servlet;
 
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import DAO.DocGiaDAO;
import DAO.HoaDonChiTietDAO;
import DAO.HoaDonDAO;
import DAO.NhanVienDAO;
import DAO.SachDAO;
import Model.HoaDon;
import Model.HoaDonChiTiet;
import Model.HoaDonChiTietId;
import Model.Sach;
import Model.TaiKhoan;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
 
@WebServlet("/hoadon/*")
public class HoaDonServlet extends HttpServlet {
 
    private HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private HoaDonChiTietDAO chiTietDAO = new HoaDonChiTietDAO();
    private DocGiaDAO docGiaDAO = new DocGiaDAO();
    private NhanVienDAO nhanVienDAO = new NhanVienDAO();
    private SachDAO sachDAO = new SachDAO();
 
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        req.setCharacterEncoding("UTF-8");
        String pathInfo = req.getPathInfo();
 
        if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/list")) {
            listHoaDon(req, resp);
        } else if (pathInfo.equals("/add")) {
            showFormAdd(req, resp);
        } else if (pathInfo.equals("/detail")) {
            detailHoaDon(req, resp);
        } else if (pathInfo.equals("/cua-toi")) {
            hoaDonCuaToi(req, resp);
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
            insertHoaDon(req, resp);
        } else if (pathInfo.equals("/xacnhan")) {
        	xacNhanDaGiao(req, resp);
        } else if (pathInfo.equals("/duyet")) {
        	duyetDon(req, resp);
        } else if (pathInfo.equals("/dalayhang")) {
        	danhDauDaLayHang(req, resp);
        } else if (pathInfo.equals("/huy")) {
        	huyDon(req, resp);
        } else if (pathInfo.equals("/duyethuy")) {
        	duyetHuyDon(req, resp);
        }
    }
 
    private void listHoaDon(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String keyword = req.getParameter("keyword");
        List<HoaDon> danhSach;
 
        if (keyword != null && !keyword.trim().isEmpty()) {
            danhSach = hoaDonDAO.searchWithDetails(keyword.trim());
        } else {
            danhSach = hoaDonDAO.loadAllWithDetails();
        }
 
        req.setAttribute("danhSachHoaDon", danhSach);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/jsp/hoadon/list.jsp").forward(req, resp);
    }
 
    private void showFormAdd(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        req.setAttribute("danhSachDocGia", docGiaDAO.loadAll());
        req.setAttribute("danhSachNhanVien", nhanVienDAO.loadAll());
        req.setAttribute("danhSachSach", sachDAO.loadAll());
        req.getRequestDispatcher("/jsp/hoadon/form.jsp").forward(req, resp);
    }
 
    private void detailHoaDon(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        String maHoaDon = req.getParameter("maHoaDon");
        HoaDon hd = hoaDonDAO.findByIdWithDetails(maHoaDon);
 
        if (hd == null) {
            resp.sendRedirect(req.getContextPath() + "/hoadon/list");
            return;
        }
 
        List<HoaDonChiTiet> chiTiet = chiTietDAO.findByHoaDonWithSach(maHoaDon);
        req.setAttribute("hoaDon", hd);
        req.setAttribute("danhSachChiTiet", chiTiet);
        req.getRequestDispatcher("/jsp/hoadon/detail.jsp").forward(req, resp);
    }
 
    // Độc giả xem hóa đơn của mình
    private void hoaDonCuaToi(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        HttpSession session = req.getSession(false);
        TaiKhoan tk = session != null ? (TaiKhoan) session.getAttribute("taiKhoan") : null;
 
        if (tk == null || tk.getDocGia() == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
 
        List<HoaDon> danhSach = hoaDonDAO.findByDocGiaWithDetails(tk.getDocGia().getMaDG());
        req.setAttribute("danhSachHoaDon", danhSach);
        req.getRequestDispatcher("/jsp/hoadon/cua-toi.jsp").forward(req, resp);
    }
 
    private void insertHoaDon(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
 
        try {
            HttpSession session = req.getSession(false);
            TaiKhoan tk = session != null ? (TaiKhoan) session.getAttribute("taiKhoan") : null;
 
            String maHoaDon = "HD" + System.currentTimeMillis();
            String maDG = req.getParameter("maDG");
            String maNV = req.getParameter("maNV");
            String phuongThucThanhToan = req.getParameter("phuongThucThanhToan");
            String[] dsSach = req.getParameterValues("maSach");
            String[] dsSoLuong = req.getParameterValues("soLuong");
            String[] dsDonGia = req.getParameterValues("donGia");
 
            // Tính tổng tiền
            BigDecimal tongTien = BigDecimal.ZERO;
            if (dsSach != null) {
                for (int i = 0; i < dsSach.length; i++) {
                    BigDecimal donGia = new BigDecimal(dsDonGia[i]);
                    int soLuong = Integer.parseInt(dsSoLuong[i]);
                    tongTien = tongTien.add(donGia.multiply(BigDecimal.valueOf(soLuong)));
                }
            }
 
            HoaDon hd = new HoaDon();
            hd.setMaHoaDon(maHoaDon);
            hd.setNgayLap(LocalDate.now());
            hd.setDocGia(docGiaDAO.findById(maDG));
            hd.setNhanVien(nhanVienDAO.findById(maNV));
            hd.setTongTien(tongTien);
            hd.setPhuongThucThanhToan(phuongThucThanhToan);
            hd.setTrangThai("Đã xác nhận");
 
            boolean ok = hoaDonDAO.insert(hd);
 
            if (ok && dsSach != null) {
                for (int i = 0; i < dsSach.length; i++) {
                    HoaDonChiTietId ctId = new HoaDonChiTietId(maHoaDon, dsSach[i]);
                    HoaDonChiTiet ct = new HoaDonChiTiet();
                    ct.setId(ctId);
                    ct.setHoaDon(hd);
                    ct.setSach(sachDAO.findById(dsSach[i]));
                    ct.setSoLuong(Integer.parseInt(dsSoLuong[i]));
                    ct.setDonGia(new BigDecimal(dsDonGia[i]));
                    ct.setPhuongThucThanhToan(phuongThucThanhToan);
                    chiTietDAO.insert(ct);
 
                    // Trừ số lượng sách
                    Sach sach = sachDAO.findById(dsSach[i]);
                    if (sach != null) {
                        sach.setSoLuong(sach.getSoLuong() - Integer.parseInt(dsSoLuong[i]));
                        sachDAO.update(sach);
                    }
                }
            }
 
            req.getSession().setAttribute("successMsg", "Tạo hóa đơn thành công!");
            resp.sendRedirect(req.getContextPath() + "/hoadon/detail?maHoaDon=" + maHoaDon);
 
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi: " + e.getMessage());
            req.setAttribute("danhSachDocGia", docGiaDAO.loadAll());
            req.setAttribute("danhSachNhanVien", nhanVienDAO.loadAll());
            req.setAttribute("danhSachSach", sachDAO.loadAll());
            req.getRequestDispatcher("/jsp/hoadon/form.jsp").forward(req, resp);
        }
    }
    
 // Độc giả xác nhận đã nhận hàng + thanh toán (tiền mặt) cho hóa đơn của mình
    private void xacNhanDaGiao(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        TaiKhoan tk = session != null ? (TaiKhoan) session.getAttribute("taiKhoan") : null;

        if (tk == null || tk.getDocGia() == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String maHoaDon = req.getParameter("maHoaDon");
        boolean ok = hoaDonDAO.xacNhanDaGiao(maHoaDon, tk.getDocGia().getMaDG());

        req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                ok ? "Xác nhận đã nhận hàng và thanh toán thành công!" : "Xác nhận thất bại, vui lòng thử lại!");
        resp.sendRedirect(req.getContextPath() + "/hoadon/detail?maHoaDon=" + maHoaDon);
    }

    // Thủ thư/admin duyệt đơn hàng (Chờ xác nhận -> Đã duyệt)
    private void duyetDon(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        TaiKhoan tk = session != null ? (TaiKhoan) session.getAttribute("taiKhoan") : null;

        String maHoaDon = req.getParameter("maHoaDon");
        String maNV = (tk != null && tk.getNhanVien() != null) ? tk.getNhanVien().getMaNV() : null;

        boolean ok = hoaDonDAO.duyetDon(maHoaDon, maNV);

        req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                ok ? "Duyệt đơn hàng thành công!" : "Duyệt đơn thất bại, vui lòng thử lại!");
        resp.sendRedirect(req.getContextPath() + "/hoadon/detail?maHoaDon=" + maHoaDon);
    }

    // Thủ thư/admin đánh dấu shipper đã lấy hàng (Đã duyệt -> Đang giao)
    private void danhDauDaLayHang(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String maHoaDon = req.getParameter("maHoaDon");
        boolean ok = hoaDonDAO.danhDauDaLayHang(maHoaDon);

        req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                ok ? "Đã ghi nhận shipper lấy hàng, đơn chuyển sang Đang giao!" : "Cập nhật thất bại, vui lòng thử lại!");
        resp.sendRedirect(req.getContextPath() + "/hoadon/detail?maHoaDon=" + maHoaDon);
    }

    // Độc giả tự hủy đơn hàng của mình (chỉ khi Chờ xác nhận hoặc Đã duyệt)
    private void huyDon(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        TaiKhoan tk = session != null ? (TaiKhoan) session.getAttribute("taiKhoan") : null;

        if (tk == null || tk.getDocGia() == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String maHoaDon = req.getParameter("maHoaDon");
        String lyDoHuy = req.getParameter("lyDoHuy");

        if (lyDoHuy == null || lyDoHuy.trim().isEmpty()) {
            req.getSession().setAttribute("errorMsg", "Vui lòng nhập lý do hủy đơn!");
            resp.sendRedirect(req.getContextPath() + "/hoadon/detail?maHoaDon=" + maHoaDon);
            return;
        }

        boolean ok = hoaDonDAO.huyDon(maHoaDon, tk.getDocGia().getMaDG(), lyDoHuy.trim());

        req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                ok ? "Yêu cầu hủy đơn đã được ghi nhận!" : "Hủy đơn thất bại (đơn có thể đã được giao cho shipper)!");
        resp.sendRedirect(req.getContextPath() + "/hoadon/detail?maHoaDon=" + maHoaDon);
    }

    // Thủ thư/admin duyệt yêu cầu hủy đơn CHUYỂN KHOẢN (Chờ duyệt hủy -> Đã hủy,
    // hoàn kho + hoàn tiền vào ví độc giả)
    private void duyetHuyDon(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String maHoaDon = req.getParameter("maHoaDon");
        boolean ok = hoaDonDAO.duyetHuyDon(maHoaDon);

        req.getSession().setAttribute(ok ? "successMsg" : "errorMsg",
                ok ? "Đã duyệt hủy đơn, tiền đã được hoàn vào ví của độc giả!" : "Duyệt hủy thất bại, vui lòng thử lại!");
        resp.sendRedirect(req.getContextPath() + "/hoadon/detail?maHoaDon=" + maHoaDon);
    }
}