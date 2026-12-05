package Servlet;

import DAO.NgonNguDAO;
import DAO.NhaXuatBanDAO;
import DAO.SachDAO;
import DAO.TacGiaDAO;
import DAO.TheLoaiDAO;
import Model.NgonNgu;
import Model.NhaXuatBan;
import Model.Sach;
import Model.TacGia;
import Model.TheLoai;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@WebServlet("/sach/*")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 5 * 1024 * 1024, maxRequestSize = 20 * 1024 * 1024)
public class SachServlet extends HttpServlet {

	private SachDAO sachDAO = new SachDAO();
	private TheLoaiDAO theLoaiDAO = new TheLoaiDAO();
	private TacGiaDAO tacGiaDAO = new TacGiaDAO();
	private NgonNguDAO ngonNguDAO = new NgonNguDAO();
	private NhaXuatBanDAO nhaXuatBanDAO = new NhaXuatBanDAO();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		req.setCharacterEncoding("UTF-8");

		String pathInfo = req.getPathInfo();

		if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/list")) {

			listSach(req, resp);

		} else if (pathInfo.equals("/add")) {

			showFormAdd(req, resp);

		} else if (pathInfo.equals("/edit")) {

			showFormEdit(req, resp);

		} else if (pathInfo.equals("/delete")) {

			deleteSach(req, resp);

		} else if (pathInfo.equals("/detail")) {

			detailSach(req, resp);

		} else {

			resp.sendError(HttpServletResponse.SC_NOT_FOUND);

		}
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		req.setCharacterEncoding("UTF-8");

		String pathInfo = req.getPathInfo();

		if ("/add".equals(pathInfo)) {

			insertSach(req, resp);

		} else if ("/edit".equals(pathInfo)) {

			updateSach(req, resp);

		}
	}

	private void listSach(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		String keyword = req.getParameter("keyword");
		String maTheLoai = req.getParameter("maTheLoai");

		List<Sach> danhSach;

		if (keyword != null && !keyword.trim().isEmpty()) {

			danhSach = sachDAO.findByName(keyword.trim());

		} else if (maTheLoai != null && !maTheLoai.trim().isEmpty()) {

			danhSach = sachDAO.findByTheLoai(maTheLoai.trim());

		} else {

			danhSach = sachDAO.loadAll();

		}

		req.setAttribute("danhSachSach", danhSach);
		req.setAttribute("danhSachTheLoai", theLoaiDAO.loadAll());
		req.setAttribute("keyword", keyword);
		req.setAttribute("maTheLoaiFilter", maTheLoai);

		req.getRequestDispatcher("/jsp/list.jsp").forward(req, resp);
	}

	private void showFormAdd(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		loadDropdowns(req);

		req.getRequestDispatcher("/jsp/form.jsp").forward(req, resp);
	}

	private void showFormEdit(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		String maSach = req.getParameter("maSach");

		// Dùng findDetailById (có LEFT JOIN FETCH) thay vì findById,
		// vì form.jsp giờ cần đọc tên (tenTheLoai, tenTG...) của các quan hệ
		// lazy — nếu chỉ findById() thì EntityManager đã đóng, JSP đọc tên
		// sẽ bị LazyInitializationException.
		Sach sach = sachDAO.findDetailById(maSach);

		if (sach == null) {

			resp.sendRedirect(req.getContextPath() + "/sach/list");
			return;

		}

		req.setAttribute("sach", sach);

		loadDropdowns(req);

		req.getRequestDispatcher("/jsp/form.jsp").forward(req, resp);
	}

	private void detailSach(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		String maSach = req.getParameter("maSach");

		Sach sach = sachDAO.findDetailById(maSach);

		if (sach == null) {

			resp.sendRedirect(req.getContextPath() + "/sach/list");
			return;

		}

		List<Sach> danhSachLienQuan;

		if (sach.getTheLoai() != null) {

			danhSachLienQuan = sachDAO.findByTheLoai(sach.getTheLoai().getMaTheLoai());
			danhSachLienQuan.removeIf(s -> s.getMaSach().equals(sach.getMaSach()));

		} else {

			danhSachLienQuan = new java.util.ArrayList<>();

		}

		req.setAttribute("sach", sach);
		req.setAttribute("danhSachLienQuan", danhSachLienQuan);

		req.getRequestDispatcher("/jsp/detail.jsp").forward(req, resp);
	}

	// =======================
	// Thêm sách mới
	// =======================
	private void insertSach(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		try {

			Sach sach = buildSachFromRequest(req, null);

			// Upload ảnh
			Part imagePart = req.getPart("imageFile");

			if (imagePart != null && imagePart.getSize() > 0) {

				String fileName = saveImage(imagePart, req);

				sach.setTenHinhAnh(fileName);

			}

			boolean ok = sachDAO.insert(sach);

			if (ok) {

				req.getSession().setAttribute("successMsg", "Thêm sách thành công!");

				resp.sendRedirect(req.getContextPath() + "/sach/list");

			} else {

				req.setAttribute("error", "Thêm sách thất bại!");

				loadDropdowns(req);

				req.getRequestDispatcher("/jsp/form.jsp").forward(req, resp);

			}

		} catch (Exception e) {

			e.printStackTrace();

			req.setAttribute("error", e.getMessage());

			loadDropdowns(req);

			req.getRequestDispatcher("/jsp/form.jsp").forward(req, resp);

		}

	}

	// =======================
	// Cập nhật sách
	// =======================
	private void updateSach(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		String maSach = req.getParameter("maSach");

		try {

			Sach sachCu = sachDAO.findById(maSach);

			if (sachCu == null) {

				resp.sendRedirect(req.getContextPath() + "/sach/list");

				return;

			}

			Sach sach = buildSachFromRequest(req, maSach);

			Part imagePart = req.getPart("imageFile");

			if (imagePart != null && imagePart.getSize() > 0) {

				String fileName = saveImage(imagePart, req);

				sach.setTenHinhAnh(fileName);

			} else {

				sach.setTenHinhAnh(sachCu.getTenHinhAnh());

			}

			boolean ok = sachDAO.update(sach);

			if (ok) {

				req.getSession().setAttribute("successMsg", "Cập nhật thành công!");

				resp.sendRedirect(req.getContextPath() + "/sach/list");

			} else {

				req.setAttribute("error", "Cập nhật thất bại!");

				req.setAttribute("sach", sach);

				loadDropdowns(req);

				req.getRequestDispatcher("/jsp/form.jsp").forward(req, resp);

			}

		} catch (Exception e) {

			e.printStackTrace();

			req.setAttribute("error", e.getMessage());

			loadDropdowns(req);

			req.getRequestDispatcher("/jsp/form.jsp").forward(req, resp);

		}

	}

	// =======================
	// Xóa sách
	// =======================
	private void deleteSach(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		String maSach = req.getParameter("maSach");

		if (maSach == null || maSach.isBlank()) {
			resp.sendRedirect(req.getContextPath() + "/sach/list");
			return;
		}

		boolean ok = sachDAO.delete(maSach);

		if (ok) {
			req.getSession().setAttribute("successMsg", "Xóa sách thành công!");
		} else {
			req.getSession().setAttribute("errorMsg", "Xóa sách thất bại!");
		}

		resp.sendRedirect(req.getContextPath() + "/sach/list");
	}

//=======================
//Build đối tượng Sach từ Request
//=======================
	private Sach buildSachFromRequest(HttpServletRequest req, String maSach) {

		String id = (maSach != null) ? maSach : req.getParameter("maSach");

		Sach sach = new Sach();

		sach.setMaSach(id);
		sach.setTenSach(req.getParameter("tenSach"));

		String donGia = req.getParameter("donGia");
		if (donGia != null && !donGia.isBlank()) {
			sach.setDonGia(new BigDecimal(donGia));
		} else {
			sach.setDonGia(BigDecimal.ZERO);
		}

		String soLuong = req.getParameter("soLuong");
		if (soLuong != null && !soLuong.isBlank()) {
			sach.setSoLuong(Integer.parseInt(soLuong));
		} else {
			sach.setSoLuong(0);
		}

		// Tác giả, ngôn ngữ, NXB, thể loại giờ nhập tự do bằng tên (không chọn theo mã)
		// -> tìm theo tên, nếu chưa có thì tự tạo mới với mã tự sinh
		sach.setTheLoai(findOrCreateTheLoai(req.getParameter("tenTheLoai")));
		sach.setNgonNgu(findOrCreateNgonNgu(req.getParameter("tenNgonNgu")));
		sach.setNhaXuatBan(findOrCreateNhaXuatBan(req.getParameter("tenNXB")));
		sach.setTacGia(findOrCreateTacGia(req.getParameter("tenTG")));

		return sach;
	}

//=======================
//Tìm theo tên, chưa có thì tạo mới (Thể loại / Ngôn ngữ / NXB / Tác giả)
//=======================
	private TheLoai findOrCreateTheLoai(String ten) {

		String tenTrim = chuanHoaTen(ten);

		if (tenTrim == null) {
			return null;
		}

		for (TheLoai tl : theLoaiDAO.findByName(tenTrim)) {
			if (tl.getTenTheLoai().equalsIgnoreCase(tenTrim)) {
				return tl;
			}
		}

		TheLoai tl = new TheLoai();
		tl.setMaTheLoai(generateId("TL"));
		tl.setTenTheLoai(tenTrim);
		theLoaiDAO.insert(tl);

		return tl;
	}

	private TacGia findOrCreateTacGia(String ten) {

		String tenTrim = chuanHoaTen(ten);

		if (tenTrim == null) {
			return null;
		}

		for (TacGia tg : tacGiaDAO.findByName(tenTrim)) {
			if (tg.getTenTG().equalsIgnoreCase(tenTrim)) {
				return tg;
			}
		}

		TacGia tg = new TacGia();
		tg.setMaTG(generateId("TG"));
		tg.setTenTG(tenTrim);
		tacGiaDAO.insert(tg);

		return tg;
	}

	private NgonNgu findOrCreateNgonNgu(String ten) {

		if (ten == null || ten.isBlank()) {
			return null;
		}

		String tenTrim = ten.trim();

		for (NgonNgu nn : ngonNguDAO.findByName(tenTrim)) {
			if (nn.getTenNgonNgu().equalsIgnoreCase(tenTrim)) {
				return nn;
			}
		}

		NgonNgu nn = new NgonNgu();
		nn.setMaNgonNgu(generateId("NN"));
		nn.setTenNgonNgu(tenTrim);
		ngonNguDAO.insert(nn);

		return nn;
	}

	private NhaXuatBan findOrCreateNhaXuatBan(String ten) {

		if (ten == null || ten.isBlank()) {
			return null;
		}

		String tenTrim = ten.trim();

		for (NhaXuatBan nxb : nhaXuatBanDAO.findByName(tenTrim)) {
			if (nxb.getTenNXB().equalsIgnoreCase(tenTrim)) {
				return nxb;
			}
		}

		NhaXuatBan nxb = new NhaXuatBan();
		nxb.setMaNXB(generateId("NXB"));
		nxb.setTenNXB(tenTrim);
		nhaXuatBanDAO.insert(nxb);

		return nxb;
	}

	/**
	 * Sinh mã ngắn, duy nhất, không vượt quá 20 ký tự (giới hạn cột DB)
	 */
	private String generateId(String prefix) {
		return prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
	}

	/**
	 * Chuẩn hoá tên: bỏ khoảng trắng thừa đầu/cuối và gộp nhiều khoảng trắng liên
	 * tiếp thành 1, để "Tiểu thuyết" và "Tiểu thuyết " được coi là cùng 1 giá trị,
	 * tránh tạo bản ghi trùng lặp.
	 */
	private String normalize(String s) {
		return s.trim().replaceAll("\\s+", " ");
	}

	/**
	 * Chuẩn hoá tên trước khi so sánh/lưu: trim 2 đầu + gộp nhiều khoảng trắng liên
	 * tiếp ở giữa thành 1 khoảng trắng. VD: " Tiểu thuyết " -> "Tiểu thuyết" Giúp
	 * tránh tạo bản ghi trùng chỉ vì gõ dư dấu cách.
	 */
	private String chuanHoaTen(String ten) {
		if (ten == null) {
			return null;
		}
		String result = ten.trim().replaceAll("\\s+", " ");
		return result.isEmpty() ? null : result;
	}

//=======================
//Upload ảnh
//=======================
	private String saveImage(Part part, HttpServletRequest req) throws IOException {

		String originalName = Paths.get(part.getSubmittedFileName()).getFileName().toString();

		String extension = "";

		int index = originalName.lastIndexOf(".");

		if (index >= 0) {
			extension = originalName.substring(index);
		}

		String fileName = UUID.randomUUID().toString() + extension;

		// Lưu vào thư mục CỐ ĐỊNH ngoài project (xem Servlet.ImageServlet.UPLOAD_DIR),
		// không dùng getRealPath() nữa vì thư mục deploy của Eclipse có thể build/publish
		// lại và không phải lúc nào cũng là nơi Tomcat thực sự phục vụ file tĩnh.
		File folder = new File(Servlet.ImageServlet.UPLOAD_DIR);

		if (!folder.exists()) {
			folder.mkdirs();
		}

		part.write(Servlet.ImageServlet.UPLOAD_DIR + fileName);

		return fileName;
	}

//=======================
//Load Dropdown
//=======================
	private void loadDropdowns(HttpServletRequest req) {

		req.setAttribute("danhSachTheLoai", theLoaiDAO.loadAll());
		req.setAttribute("danhSachTacGia", tacGiaDAO.loadAll());
		req.setAttribute("danhSachNgonNgu", ngonNguDAO.loadAll());
		req.setAttribute("danhSachNXB", nhaXuatBanDAO.loadAll());

	}

}