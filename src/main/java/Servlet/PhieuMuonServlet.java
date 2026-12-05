package Servlet;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import DAO.ChiTietPhieuMuonDAO;
import DAO.CuonSachDAO;
import DAO.DocGiaDAO;
import DAO.NhanVienDAO;
import DAO.PhieuMuonDAO;
import Model.ChiTietPhieuMuon;
import Model.ChiTietPhieuMuonId;
import Model.CuonSach;
import Model.CuonSachId;
import Model.PhieuMuon;
import Model.TaiKhoan;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import DAO.PhieuPhatDAO;
import Model.PhieuPhat;
import java.math.BigDecimal;
@WebServlet("/phieumuon/*")
public class PhieuMuonServlet extends HttpServlet {

	private PhieuMuonDAO phieuMuonDAO = new PhieuMuonDAO();
	private ChiTietPhieuMuonDAO chiTietDAO = new ChiTietPhieuMuonDAO();
	private DocGiaDAO docGiaDAO = new DocGiaDAO();
	private NhanVienDAO nhanVienDAO = new NhanVienDAO();
	private CuonSachDAO cuonSachDAO = new CuonSachDAO();
	private PhieuPhatDAO phieuPhatDAO = new PhieuPhatDAO();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		req.setCharacterEncoding("UTF-8");
		String pathInfo = req.getPathInfo();

		if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/list")) {
			listPhieuMuon(req, resp);
		} else if (pathInfo.equals("/add")) {
			showFormAdd(req, resp);
		} else if (pathInfo.equals("/detail")) {
			detailPhieuMuon(req, resp);
		} else if (pathInfo.equals("/trasach")) {
		    traSach(req, resp);
		} else if (pathInfo.equals("/xacnhancoc")) {
		    xacNhanCoc(req, resp);
		} else if (pathInfo.equals("/dang-muon")) {
		    dangMuonCuaToi(req, resp);
		} else {
		    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		req.setCharacterEncoding("UTF-8");
		String pathInfo = req.getPathInfo();

		if (pathInfo.equals("/add")) {
			insertPhieuMuon(req, resp);
		}
	}

	private void listPhieuMuon(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		String keyword = req.getParameter("keyword");
		String maDG = req.getParameter("maDG");

		List<PhieuMuon> danhSach;
		java.util.Set<String> soPhieuQuaHan = new java.util.HashSet<>(phieuMuonDAO.findSoPhieuQuaHan());
		if (maDG != null && !maDG.trim().isEmpty()) {
			danhSach = phieuMuonDAO.findByDocGia(maDG.trim());
		} else if (keyword != null && !keyword.trim().isEmpty()) {
			danhSach = phieuMuonDAO.findByName(keyword.trim());
		} else {
			danhSach = phieuMuonDAO.loadAll();
		}

		req.setAttribute("danhSachPhieuMuon", danhSach);
		req.setAttribute("keyword", keyword);
		req.setAttribute("soPhieuQuaHan", soPhieuQuaHan);
		req.getRequestDispatcher("/WEB-INF/views/phieumuon/list.jsp").forward(req, resp);

	}

	private void showFormAdd(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		req.setAttribute("danhSachDocGia", docGiaDAO.loadAll());
		req.setAttribute("danhSachNhanVien", nhanVienDAO.loadAll());
		req.setAttribute("danhSachCuonSach", cuonSachDAO.findByTrangThai("Có sẵn"));
		req.getRequestDispatcher("/WEB-INF/views/phieumuon/form.jsp").forward(req, resp);
	}

	private void detailPhieuMuon(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {

		String soPhieu = req.getParameter("soPhieu");
		PhieuMuon pm = phieuMuonDAO.findByIdWithDetails(soPhieu);

		if (pm == null) {
			resp.sendRedirect(req.getContextPath() + "/phieumuon/list");
			return;
		}

		List<ChiTietPhieuMuon> chiTiet = chiTietDAO.findBySoPhieu(soPhieu);
		boolean phieuQuaHan = pm.getNgayHetHan() != null && pm.getNgayHetHan().isBefore(LocalDate.now());
		req.setAttribute("phieuMuon", pm);
		req.setAttribute("danhSachChiTiet", chiTiet);
		req.setAttribute("phieuQuaHan", phieuQuaHan);
		req.getRequestDispatcher("/WEB-INF/views/phieumuon/detail.jsp").forward(req, resp);
	}

	private void insertPhieuMuon(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {

		try {
			String soPhieu = "PM" + System.currentTimeMillis();
			String maDG = req.getParameter("maDG");
			String maNV = req.getParameter("maNV");
			String ngayHetHanStr = req.getParameter("ngayHetHan");
			String[] dsCuonSach = req.getParameterValues("cuonSach"); // maSach|maCuonSach

			PhieuMuon pm = new PhieuMuon();
			pm.setSoPhieu(soPhieu);
			pm.setNgayMuon(LocalDate.now());
			pm.setNgayHetHan(ngayHetHanStr != null ? LocalDate.parse(ngayHetHanStr) : null);
			pm.setDocGia(docGiaDAO.findById(maDG));
			pm.setNhanVien(nhanVienDAO.findById(maNV));

			boolean ok = phieuMuonDAO.insert(pm);

			if (ok && dsCuonSach != null) {
				// Thêm chi tiết phiếu mượn cho từng cuốn sách
				for (String cuon : dsCuonSach) {
					String[] parts = cuon.split("\\|");
					if (parts.length == 2) {
						ChiTietPhieuMuonId ctId = new ChiTietPhieuMuonId(parts[1], parts[0], soPhieu);
						ChiTietPhieuMuon ct = new ChiTietPhieuMuon();
						ct.setId(ctId);
						ct.setPhieuMuon(pm);
						chiTietDAO.insert(ct);

						// Cập nhật trạng thái cuốn sách → "Đang mượn"
						CuonSachId csId = new CuonSachId(parts[0], parts[1]);
						CuonSach cs = cuonSachDAO.findById(csId);
						if (cs != null) {
							cs.setTrangThai("Đang mượn");
							cuonSachDAO.update(cs);
						}
					}
				}
			}

			req.getSession().setAttribute("successMsg", "Tạo phiếu mượn thành công!");
			resp.sendRedirect(req.getContextPath() + "/phieumuon/list");

		} catch (Exception e) {
			e.printStackTrace();
			req.setAttribute("error", "Lỗi: " + e.getMessage());
			req.setAttribute("danhSachDocGia", docGiaDAO.loadAll());
			req.setAttribute("danhSachNhanVien", nhanVienDAO.loadAll());
			req.setAttribute("danhSachCuonSach", cuonSachDAO.findByTrangThai("Có sẵn"));
			req.getRequestDispatcher("/WEB-INF/views/phieumuon/form.jsp").forward(req, resp);
		}
	}

	// Thủ thư xác nhận đã nhận tiền cọc (tiền mặt) khi độc giả đến quầy nhận sách
	private void xacNhanCoc(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {

		TaiKhoan tk = getLoginUser(req);
		// Chỉ thủ thư/nhân viên mới được xác nhận đã nhận cọc
		if (tk == null || tk.getNhanVien() == null) {
			resp.sendRedirect(req.getContextPath() + "/login");
			return;
		}

		String soPhieu = req.getParameter("soPhieu");
		boolean ok = phieuMuonDAO.xacNhanCoc(soPhieu);

		if (ok) {
			req.getSession().setAttribute("successMsg", "Đã xác nhận nhận tiền cọc!");
		} else {
			req.getSession().setAttribute("errorMsg", "Xác nhận tiền cọc thất bại!");
		}

		resp.sendRedirect(req.getContextPath() + "/phieumuon/detail?soPhieu=" + soPhieu);
	}

	// Trả sách - cập nhật NgayTra + TrangThai cuốn sách + tạo phiếu phạt nếu quá hạn
	private void traSach(HttpServletRequest req, HttpServletResponse resp)
	        throws ServletException, IOException {

	    String maCuonSach = req.getParameter("maCuonSach");
	    String maSach = req.getParameter("maSach");
	    String soPhieu = req.getParameter("soPhieu");

	    ChiTietPhieuMuonId ctId =
	            new ChiTietPhieuMuonId(maCuonSach, maSach, soPhieu);

	    ChiTietPhieuMuon ct = chiTietDAO.findById(ctId);

	    if (ct != null) {

	        LocalDate homNay = LocalDate.now();

	        // cập nhật ngày trả
	        ct.setNgayTra(homNay);
	        chiTietDAO.update(ct);

	        // cập nhật trạng thái cuốn sách
	        CuonSachId csId =
	                new CuonSachId(maSach, maCuonSach);

	        CuonSach cs = cuonSachDAO.findById(csId);

	        if (cs != null) {

	            cs.setTrangThai("Có sẵn");
	            cuonSachDAO.update(cs);

	        }

	        // ==========================
	        // Kiểm tra trả quá hạn
	        // ==========================

	        if (ct.getPhieuMuon().getNgayHetHan() != null
	                && homNay.isAfter(ct.getPhieuMuon().getNgayHetHan())) {

	            long soNgayTre =
	                    java.time.temporal.ChronoUnit.DAYS.between(
	                            ct.getPhieuMuon().getNgayHetHan(),
	                            homNay);

	            BigDecimal tienPhat =
	                    BigDecimal.valueOf(soNgayTre * 5000);

	            PhieuPhat pp = new PhieuPhat();

	            pp.setMaPhieuPhat(
	                    "PP" + System.currentTimeMillis());

	            pp.setChiTietPhieuMuon(ct);

	            pp.setLyDoPhat(
	                    "Trả sách quá hạn " + soNgayTre + " ngày");

	            pp.setSoTienPhat(tienPhat);

	            pp.setTrangThaiThanhToan("Chưa thanh toán");

	            phieuPhatDAO.insert(pp);

	        }

	        req.getSession().setAttribute(
	                "successMsg",
	                "Trả sách thành công!");

	    } else {

	        req.getSession().setAttribute(
	                "errorMsg",
	                "Không tìm thấy chi tiết phiếu mượn!");

	    }

	    resp.sendRedirect(
	            req.getContextPath()
	            + "/phieumuon/detail?soPhieu="
	            + soPhieu);

	}
	
	// Độc giả xem "Sách tôi đang mượn": danh sách sách chưa trả + số ngày còn lại/quá hạn
    private void dangMuonCuaToi(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        TaiKhoan tk = getLoginUser(req);
        if (tk == null || tk.getDocGia() == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String maDG = tk.getDocGia().getMaDG();
        List<ChiTietPhieuMuon> danhSach = chiTietDAO.findDangMuonByDocGia(maDG);

        // Tính sẵn số ngày còn lại (âm = số ngày đã quá hạn) cho từng dòng,
        // key = maSach + "|" + maCuonSach, để JSP không phải tự tính ngày tháng.
        java.util.Map<String, Long> soNgayConLaiMap = new java.util.HashMap<>();
        LocalDate homNay = LocalDate.now();

        for (ChiTietPhieuMuon ct : danhSach) {
            LocalDate ngayHetHan = ct.getPhieuMuon().getNgayHetHan();
            long soNgay = (ngayHetHan != null)
                    ? java.time.temporal.ChronoUnit.DAYS.between(homNay, ngayHetHan)
                    : 0;
            String key = ct.getId().getMaSach() + "|" + ct.getId().getMaCuonSach();
            soNgayConLaiMap.put(key, soNgay);
        }

        req.setAttribute("danhSachDangMuon", danhSach);
        req.setAttribute("soNgayConLaiMap", soNgayConLaiMap);
        req.getRequestDispatcher("/WEB-INF/views/phieumuon/dang-muon.jsp").forward(req, resp);
    }

    // Lấy tài khoản đang đăng nhập từ session
    private TaiKhoan getLoginUser(HttpServletRequest req) {
        jakarta.servlet.http.HttpSession session = req.getSession(false);
        if (session == null) return null;
        return (TaiKhoan) session.getAttribute("taiKhoan");
    }
}

