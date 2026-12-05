package Servlet;

import DAO.YeuCauMuonDAO;
import DAO.SachDAO;
import Model.TaiKhoan;
import Model.YeuCauMuon;

import Model.Sach;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/yeucaumuon/*")
public class YeuCauMuonServlet extends HttpServlet {

	private YeuCauMuonDAO yeuCauMuonDAO = new YeuCauMuonDAO();
	private SachDAO sachDAO = new SachDAO();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		req.setCharacterEncoding("UTF-8");
		String pathInfo = req.getPathInfo();

		if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/list")) {
			listYeuCau(req, resp);
		} else if (pathInfo.equals("/cua-toi")) {
			listCuaToi(req, resp); // độc giả xem yêu cầu của mình
		} else if (pathInfo.equals("/duyet")) {
			duyetYeuCau(req, resp); // thủ thư duyệt
		} else if (pathInfo.equals("/tuchoi")) {
			tuChoiYeuCau(req, resp); // thủ thư từ chối
		} else {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
	        throws ServletException, IOException {

	    String path = req.getPathInfo();

	    if (path == null) {
	        path = "";
	    }

	    switch (path) {

	        case "/gui":
	            guiYeuCau(req, resp);
	            break;

	        case "/huy":
	            huyYeuCau(req, resp); // độc giả hủy yêu cầu của mình, hoặc thủ thư hủy thay (kèm lý do)
	            break;

	        case "/duyet":
	            duyetYeuCau(req, resp);
	            break;

	        case "/tuchoi":
	            tuChoiYeuCau(req, resp);
	            break;

	        default:
	            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
	    }

	}

	// Thủ thư / Admin xem tất cả yêu cầu
	private void listYeuCau(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		String trangThai = req.getParameter("trangThai");
		List<YeuCauMuon> danhSach;

		if (trangThai != null && !trangThai.trim().isEmpty()) {
			danhSach = yeuCauMuonDAO.findByTrangThai(trangThai.trim());
		} else {
			danhSach = yeuCauMuonDAO.loadAll();
		}

		req.setAttribute("danhSachYeuCau", danhSach);
		req.setAttribute("trangThaiFilter", trangThai);
		req.setAttribute("choDuyetCount", yeuCauMuonDAO.countChoDuyet());
		req.getRequestDispatcher("/WEB-INF/views/yeucaumuon/list.jsp").forward(req, resp);
	}

	// Độc giả xem yêu cầu của mình
	private void listCuaToi(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		TaiKhoan tk = getLoginUser(req);
		if (tk == null || tk.getDocGia() == null) {
			resp.sendRedirect(req.getContextPath() + "/login");
			return;
		}

		String maDG = tk.getDocGia().getMaDG();
		List<YeuCauMuon> danhSach = yeuCauMuonDAO.findByDocGia(maDG);

		req.setAttribute("danhSachYeuCau", danhSach);
		req.getRequestDispatcher("/WEB-INF/views/yeucaumuon/cua-toi.jsp").forward(req, resp);
	}

	// Độc giả gửi yêu cầu mượn sách
	private void guiYeuCau(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		TaiKhoan tk = getLoginUser(req);
		if (tk == null || tk.getDocGia() == null) {
			resp.sendRedirect(req.getContextPath() + "/login");
			return;
		}

		String maSach = req.getParameter("maSach");
		Sach sach = sachDAO.findById(maSach);

		if (sach == null) {
			req.getSession().setAttribute("errorMsg", "Sách không tồn tại!");
			resp.sendRedirect(req.getContextPath() + "/sach/list");
			return;
		}

		// Số ngày muốn mượn do độc giả nhập trên form (mặc định 7 ngày nếu bỏ trống/không hợp lệ)
		Integer soNgayMuon = 7;
		String soNgayMuonStr = req.getParameter("soNgayMuon");
		if (soNgayMuonStr != null && !soNgayMuonStr.trim().isEmpty()) {
			try {
				int soNgay = Integer.parseInt(soNgayMuonStr.trim());
				if (soNgay > 0) {
					soNgayMuon = soNgay;
				}
			} catch (NumberFormatException ignored) {
			}
		}

		// Họ tên / email liên hệ độc giả nhập trên form mượn sách (giống thông tin nhận ở giỏ hàng)
		String hoTen = req.getParameter("hoTen");
		String email = req.getParameter("email");
		String ghiChuLienHe = null;
		if ((hoTen != null && !hoTen.trim().isEmpty()) || (email != null && !email.trim().isEmpty())) {
			ghiChuLienHe = "Liên hệ: " + (hoTen != null ? hoTen.trim() : "") + " - " + (email != null ? email.trim() : "");
		}

		// Tiền cọc mặc định = đơn giá sách, thanh toán tiền mặt tại quầy khi thủ thư duyệt xong
		java.math.BigDecimal tienCoc = sach.getDonGia();

		// Tạo yêu cầu mượn
		YeuCauMuon yc = new YeuCauMuon();
		yc.setMaYeuCau("YC" + System.currentTimeMillis());
		yc.setDocGia(tk.getDocGia());
		yc.setSach(sach);
		yc.setNgayGui(LocalDate.now());
		yc.setTrangThai("Chờ duyệt");
		yc.setSoNgayMuon(soNgayMuon);
		yc.setTienCoc(tienCoc);
		yc.setGhiChu(ghiChuLienHe);

		boolean ok = yeuCauMuonDAO.insert(yc);

		if (ok) {
			req.getSession().setAttribute("successMsg", "Gửi yêu cầu mượn thành công! Vui lòng chờ thủ thư duyệt.");
		} else {
			req.getSession().setAttribute("errorMsg", "Gửi yêu cầu thất bại, vui lòng thử lại!");
		}

		resp.sendRedirect(req.getContextPath() + "/yeucaumuon/cua-toi");
	}

	// Hủy yêu cầu mượn (chỉ khi thủ thư CHƯA duyệt, tức đang "Chờ duyệt"), kèm lý do hủy.
	// - Độc giả có thể tự hủy yêu cầu của chính mình.
	// - Thủ thư (tài khoản có gắn NhanVien) cũng có quyền hủy yêu cầu của người mượn.
	private void huyYeuCau(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		TaiKhoan tk = getLoginUser(req);
		if (tk == null) {
			resp.sendRedirect(req.getContextPath() + "/login");
			return;
		}

		String maYeuCau = req.getParameter("maYeuCau");
		String lyDoHuy = req.getParameter("lyDoHuy");
		YeuCauMuon yc = yeuCauMuonDAO.findById(maYeuCau);

		boolean laThuThu = tk.getNhanVien() != null;
		boolean laChuYeuCau = yc != null && tk.getDocGia() != null
				&& yc.getDocGia().getMaDG().equals(tk.getDocGia().getMaDG());

		// Đường dẫn quay lại tương ứng với vai trò đang hủy
		String trangQuayLai = laThuThu ? "/yeucaumuon/list" : "/yeucaumuon/cua-toi";

		// Kiểm tra quyền: chỉ hủy được yêu cầu đang "Chờ duyệt", và phải là chủ yêu cầu hoặc thủ thư
		if (yc == null || !"Chờ duyệt".equals(yc.getTrangThai()) || !(laChuYeuCau || laThuThu)) {
			req.getSession().setAttribute("errorMsg",
					"Không thể hủy yêu cầu này! (Chỉ có thể hủy khi thủ thư chưa duyệt)");
			resp.sendRedirect(req.getContextPath() + trangQuayLai);
			return;
		}

		String ghiChu = laThuThu ? "Thủ thư hủy - Lý do: " + lyDoHuy : "Độc giả tự hủy - Lý do: " + lyDoHuy;
		boolean ok = yeuCauMuonDAO.huyYeuCau(maYeuCau, ghiChu);

		if (ok) {
			req.getSession().setAttribute("successMsg", "Hủy yêu cầu thành công!");
		} else {
			req.getSession().setAttribute("errorMsg", "Hủy yêu cầu thất bại!");
		}

		resp.sendRedirect(req.getContextPath() + trangQuayLai);
	}

	// Thủ thư duyệt yêu cầu
	private void duyetYeuCau(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		TaiKhoan tk = getLoginUser(req);

		// Chỉ thủ thư/admin (tài khoản có gắn NhanVien) mới được duyệt
		if (tk == null || tk.getNhanVien() == null) {
			resp.sendRedirect(req.getContextPath() + "/login");
			return;
		}

		String maYeuCau = req.getParameter("maYeuCau");

		try {
			boolean ok = yeuCauMuonDAO.duyetYeuCau(maYeuCau, tk.getNhanVien().getMaNV());
			if (ok) {
				req.getSession().setAttribute("successMsg", "Duyệt yêu cầu thành công!");
			} else {
				req.getSession().setAttribute("errorMsg",
						"Duyệt yêu cầu thất bại! (Yêu cầu không hợp lệ hoặc đã hết cuốn sách \"Có sẵn\" cho đầu sách này)");
			}
		} catch (DAO.DuyetYeuCauException e) {
			req.getSession().setAttribute("errorMsg", e.getMessage());
		}

		resp.sendRedirect(req.getContextPath() + "/yeucaumuon/list");
	}

	// Thủ thư từ chối yêu cầu
	private void tuChoiYeuCau(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		String maYeuCau = req.getParameter("maYeuCau");
		String ghiChu = req.getParameter("ghiChu");

		boolean ok = yeuCauMuonDAO.tuChoiYeuCau(maYeuCau, ghiChu);

		if (ok) {
			req.getSession().setAttribute("successMsg", "Đã từ chối yêu cầu!");
		} else {
			req.getSession().setAttribute("errorMsg", "Từ chối thất bại!");
		}

		resp.sendRedirect(req.getContextPath() + "/yeucaumuon/list");
	}

	// Lấy tài khoản đang đăng nhập từ session
	private TaiKhoan getLoginUser(HttpServletRequest req) {
		HttpSession session = req.getSession(false);
		if (session == null)
			return null;
		return (TaiKhoan) session.getAttribute("taiKhoan");
	}

	private void hienThiFormMuon(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {

		TaiKhoan tk = getLoginUser(req);

		if (tk == null || tk.getDocGia() == null) {
			resp.sendRedirect(req.getContextPath() + "/login");
			return;
		}

		String maSach = req.getParameter("maSach");

		Sach sach = sachDAO.findById(maSach);

		if (sach == null) {
			resp.sendRedirect(req.getContextPath() + "/home");
			return;
		}

		req.setAttribute("sach", sach);

		req.getRequestDispatcher("/WEB-INF/views/yeucaumuon/form.jsp").forward(req, resp);
	}
}