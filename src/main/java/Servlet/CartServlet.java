package Servlet;

import DAO.DonHangChoDAO;
import DAO.HoaDonDAO;
import DAO.SachDAO;
import Model.Cart;
import Model.CartItem;
import Model.DonHangCho;
import Model.Sach;
import Model.TaiKhoan;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;

import org.json.JSONArray;
import org.json.JSONObject;

@WebServlet("/cart/*")
public class CartServlet extends HttpServlet {

    private final SachDAO sachDAO = new SachDAO();
    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final DonHangChoDAO donHangChoDAO = new DonHangChoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String pathInfo = req.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/view")) {
            viewCart(req, resp);
        } else if (pathInfo.equals("/remove")) {
            removeItem(req, resp);
        } else if (pathInfo.equals("/clear")) {
            clearCart(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }

    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();

        if (pathInfo == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        switch (pathInfo) {
            case "/add":
                addToCart(req, resp);
                break;
            case "/update":
                updateCart(req, resp);
                break;
            case "/checkout":
                checkout(req, resp);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }

    }

    // ==========================
    // Lấy giỏ hàng từ session (tạo mới nếu chưa có)
    // ==========================
    private Cart getCart(HttpServletRequest req) {

        HttpSession session = req.getSession();
        Cart cart = (Cart) session.getAttribute("cart");

        if (cart == null) {
            cart = new Cart();
            session.setAttribute("cart", cart);
        }

        return cart;

    }

    // ==========================
    // POST /cart/add - thêm sách vào giỏ (từ trang chi tiết sách)
    // ==========================
    private void addToCart(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        HttpSession session = req.getSession();
        String maSach = req.getParameter("maSach");

        int soLuong;
        try {
            soLuong = Integer.parseInt(req.getParameter("soLuong"));
        } catch (Exception e) {
            soLuong = 1;
        }
        if (soLuong < 1) soLuong = 1;

        Sach sach = sachDAO.findById(maSach);

        if (sach == null) {
            session.setAttribute("errorMsg", "Sách không tồn tại!");
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }

        Cart cart = getCart(req);

        int daCoTrongGio = cart.getSoLuongTrongGio(maSach);

        if (daCoTrongGio + soLuong > sach.getSoLuong()) {
            session.setAttribute("errorMsg",
                    "Số lượng vượt quá tồn kho! Sách \"" + sach.getTenSach()
                            + "\" chỉ còn " + sach.getSoLuong() + " quyển (giỏ hàng đang có "
                            + daCoTrongGio + ").");
            resp.sendRedirect(req.getContextPath() + "/sach/detail?maSach=" + maSach);
            return;
        }

        cart.add(sach, soLuong);

        session.setAttribute("successMsg", "Đã thêm \"" + sach.getTenSach() + "\" vào giỏ hàng!");
        resp.sendRedirect(req.getContextPath() + "/cart/view");

    }

    // ==========================
    // POST /cart/update - cập nhật số lượng 1 dòng trong giỏ
    // ==========================
    private void updateCart(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        HttpSession session = req.getSession();
        String maSach = req.getParameter("maSach");

        int soLuong;
        try {
            soLuong = Integer.parseInt(req.getParameter("soLuong"));
        } catch (Exception e) {
            soLuong = 1;
        }

        Cart cart = getCart(req);

        if (soLuong <= 0) {
            cart.remove(maSach);
        } else {

            Sach sach = sachDAO.findById(maSach);

            if (sach != null && soLuong > sach.getSoLuong()) {
                soLuong = sach.getSoLuong();
                session.setAttribute("errorMsg",
                        "Đã giới hạn số lượng \"" + sach.getTenSach() + "\" theo tồn kho (" + soLuong + ").");
            }

            cart.update(maSach, soLuong);

        }

        resp.sendRedirect(req.getContextPath() + "/cart/view");

    }

    // ==========================
    // GET /cart/remove - xóa 1 dòng khỏi giỏ
    // ==========================
    private void removeItem(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        String maSach = req.getParameter("maSach");
        getCart(req).remove(maSach);

        resp.sendRedirect(req.getContextPath() + "/cart/view");

    }

    // ==========================
    // GET /cart/clear - xóa toàn bộ giỏ
    // ==========================
    private void clearCart(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        getCart(req).clear();
        resp.sendRedirect(req.getContextPath() + "/cart/view");

    }

    // ==========================
    // GET /cart/view - hiển thị trang giỏ hàng
    // ==========================
    private void viewCart(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Cart cart = getCart(req);
        req.setAttribute("cart", cart);

        HttpSession session = req.getSession();
        TaiKhoan taiKhoan = (TaiKhoan) session.getAttribute("taiKhoan");

        if (taiKhoan != null && taiKhoan.getDocGia() != null) {
            req.setAttribute("soDuVi", taiKhoan.getDocGia().getSoDuVi());
        }

        req.getRequestDispatcher("/jsp/cart.jsp").forward(req, resp);

    }

    // ==========================
    // POST /cart/checkout - thanh toán giỏ hàng -> tạo hóa đơn
    // ==========================
    private void checkout(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        HttpSession session = req.getSession();
        TaiKhoan taiKhoan = (TaiKhoan) session.getAttribute("taiKhoan");

        if (taiKhoan == null || taiKhoan.getDocGia() == null) {
            session.setAttribute("errorMsg", "Vui lòng đăng nhập bằng tài khoản độc giả để thanh toán!");
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        Cart cart = getCart(req);

        if (cart.isEmpty()) {
            session.setAttribute("errorMsg", "Giỏ hàng đang trống!");
            resp.sendRedirect(req.getContextPath() + "/cart/view");
            return;
        }

        String hoTenNguoiNhan = req.getParameter("hoTenNguoiNhan");
        String soDienThoai = req.getParameter("soDienThoai");
        String diaChiNhan = req.getParameter("diaChiNhan");
        String phuongThucThanhToan = req.getParameter("phuongThucThanhToan");

        if (hoTenNguoiNhan == null || hoTenNguoiNhan.trim().isEmpty()
                || soDienThoai == null || soDienThoai.trim().isEmpty()
                || diaChiNhan == null || diaChiNhan.trim().isEmpty()
                || phuongThucThanhToan == null || phuongThucThanhToan.trim().isEmpty()) {
            session.setAttribute("errorMsg", "Vui lòng nhập đầy đủ thông tin nhận hàng và phương thức thanh toán!");
            resp.sendRedirect(req.getContextPath() + "/cart/view");
            return;
        }

        try {

            // Chuyển khoản ngân hàng qua SePay: KHÔNG tạo hóa đơn ngay.
            // Lưu tạm đơn hàng, đưa khách sang trang chờ có QR (ở lại
            // web, không redirect đi đâu). Hóa đơn thật chỉ được tạo khi
            // SePay gọi webhook xác nhận đã nhận được tiền (SePayServlet).
            if ("Chuyển khoản (SePay)".equals(phuongThucThanhToan)) {

                String maGiaoDich = chuyenSangSePay(taiKhoan, cart, hoTenNguoiNhan, soDienThoai, diaChiNhan);
                resp.sendRedirect(req.getContextPath() + "/sepay/waiting?ma=" + maGiaoDich);
                return;
            }

            String maHoaDon = hoaDonDAO.checkout(taiKhoan.getDocGia().getMaDG(), cart.getItems(),
                    hoTenNguoiNhan, soDienThoai, diaChiNhan, phuongThucThanhToan);

            cart.clear();

            session.setAttribute("successMsg", "Đặt sách thành công! Mã hóa đơn: " + maHoaDon);
            resp.sendRedirect(req.getContextPath() + "/cart/view");

        } catch (Exception e) {

            session.setAttribute("errorMsg", "Thanh toán thất bại: " + e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/cart/view");

        }

    }

    // ==========================
    // Lưu tạm đơn hàng (DonHangCho). KHÔNG trừ tồn kho ở bước này (chỉ
    // trừ khi webhook SePay xác nhận đã nhận tiền), nên có thể xảy ra
    // hết hàng giữa lúc khách đang chuyển khoản - trường hợp đó webhook
    // sẽ đánh dấu "That bai" và không tạo hóa đơn (tiền đã vào tài
    // khoản cần đối soát/hoàn thủ công).
    // ==========================
    private String chuyenSangSePay(TaiKhoan taiKhoan, Cart cart,
            String hoTenNguoiNhan, String soDienThoai, String diaChiNhan) {

        JSONArray gioHangJson = new JSONArray();

        for (CartItem item : cart.getItems()) {
            JSONObject obj = new JSONObject();
            obj.put("maSach", item.getSach().getMaSach());
            obj.put("soLuong", item.getSoLuong());
            gioHangJson.put(obj);
        }

        String maGiaoDich = taoMaGiaoDich();

        DonHangCho don = new DonHangCho();
        don.setMaGiaoDich(maGiaoDich);
        don.setMaDG(taiKhoan.getDocGia().getMaDG());
        don.setTenNguoiNhan(hoTenNguoiNhan);
        don.setSoDienThoai(soDienThoai);
        don.setDiaChi(diaChiNhan);
        don.setNoiDungGioHang(gioHangJson.toString());
        don.setSoTien(cart.getTongTien());
        don.setTrangThai("Cho thanh toan");
        don.setThoiGianTao(LocalDateTime.now());

        donHangChoDAO.insert(don);

        // Giỏ hàng coi như đã "gửi đi thanh toán" - xóa khỏi session để
        // tránh khách bấm thanh toán nhiều lần tạo nhiều đơn chờ
        cart.clear();

        return maGiaoDich;
    }

    // Sinh mã giao dịch duy nhất (chỉ gồm chữ số, để khớp với cách
    // SePayServlet trích mã đơn ra từ nội dung chuyển khoản)
    private String taoMaGiaoDich() {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMddHHmmss");
        String time = fmt.format(new Date());
        int random = new SecureRandom().nextInt(9000) + 1000;
        return time + random;
    }

}