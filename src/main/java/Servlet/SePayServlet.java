package Servlet;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;

import DAO.DonHangChoDAO;
import DAO.HoaDonDAO;
import Model.DonHangCho;
import Utils.SePayConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONObject;

// Xử lý luồng thanh toán chuyển khoản qua SePay:
// - GET  /sepay/waiting  : hiển thị trang chờ có QR, khách quét bằng app
//   ngân hàng bất kỳ (không redirect đi đâu, ở nguyên trên web)
// - GET  /sepay/status   : trang chờ gọi AJAX định kỳ để hỏi đã thanh
//   toán xong chưa
// - POST /sepay/webhook  : SePay gọi NGẦM server-to-server mỗi khi có
//   giao dịch vào tài khoản ngân hàng đã liên kết. CHỈ nơi này mới
//   được phép tạo hóa đơn thật.
@WebServlet("/sepay/*")
public class SePayServlet extends HttpServlet {

    private final DonHangChoDAO donHangChoDAO = new DonHangChoDAO();
    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String pathInfo = req.getPathInfo();

        if ("/waiting".equals(pathInfo)) {
            trangChoQR(req, resp);
        } else if ("/status".equals(pathInfo)) {
            kiemTraTrangThai(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        String pathInfo = req.getPathInfo();

        if ("/webhook".equals(pathInfo)) {
            xuLyWebhook(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // ==========================
    // GET /sepay/waiting?ma=xxx - trang hiển thị QR + chờ thanh toán
    // ==========================
    private void trangChoQR(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String maGiaoDich = req.getParameter("ma");
        DonHangCho don = maGiaoDich != null ? donHangChoDAO.findById(maGiaoDich) : null;

        if (don == null) {
            resp.sendRedirect(req.getContextPath() + "/cart/view");
            return;
        }

        // Nội dung chuyển khoản chứa mã đơn để webhook nhận diện được
        String noiDungCK = SePayConfig.MA_DON_PREFIX + maGiaoDich;

        String qrUrl = SePayConfig.QR_IMG_URL
                + "?acc=" + urlEncode(SePayConfig.BANK_ACCOUNT_NUMBER)
                + "&bank=" + urlEncode(SePayConfig.BANK_NAME)
                + "&amount=" + don.getSoTien().toBigInteger().toString()
                + "&des=" + urlEncode(noiDungCK);

        req.setAttribute("don", don);
        req.setAttribute("qrUrl", qrUrl);
        req.setAttribute("noiDungCK", noiDungCK);
        req.getRequestDispatcher("/jsp/sepay-waiting.jsp").forward(req, resp);
    }

    private String urlEncode(String s) {
        try {
            return java.net.URLEncoder.encode(s, "UTF-8");
        } catch (Exception e) {
            return s;
        }
    }

    // ==========================
    // GET /sepay/status?ma=xxx - trang chờ gọi AJAX định kỳ hỏi kết quả
    // ==========================
    private void kiemTraTrangThai(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        String maGiaoDich = req.getParameter("ma");
        DonHangCho don = maGiaoDich != null ? donHangChoDAO.findById(maGiaoDich) : null;

        JSONObject result = new JSONObject();

        if (don == null) {
            result.put("trangThai", "Khong tim thay");
        } else {
            result.put("trangThai", don.getTrangThai());
            result.put("maHoaDon", don.getMaHoaDon());
        }

        out.print(result.toString());
    }

    // ==========================
    // POST /sepay/webhook - SePay gọi ngầm khi có giao dịch vào tài
    // khoản. PHẢI trả về JSON {"success": true} khi đã xử lý (kể cả
    // khi giao dịch không khớp đơn nào - vẫn trả success để SePay biết
    // là đã nhận, tránh bị gọi lại liên tục).
    // ==========================
    private void xuLyWebhook(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        // Bước 1: xác thực API Key (SePay gửi header Authorization: Apikey xxx)
        String authHeader = req.getHeader("Authorization");
        String expected = "Apikey " + SePayConfig.WEBHOOK_API_KEY;

        System.out.println("=== [SePay Webhook] Nhận request ===");
        System.out.println("Authorization header nhận được: " + authHeader);
        System.out.println("Authorization mong đợi:         " + expected);

        if (authHeader == null || !authHeader.equals(expected)) {
            System.out.println(">>> TỪ CHỐI: sai API Key");
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"success\":false,\"message\":\"Invalid API key\"}");
            return;
        }

        // Bước 2: đọc JSON body SePay gửi lên
        StringBuilder body = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line);
            }
        }

        System.out.println("Body nhận được: " + body);

        JSONObject payload;
        try {
            payload = new JSONObject(body.toString());
        } catch (Exception e) {
            System.out.println(">>> TỪ CHỐI: JSON không hợp lệ - " + e.getMessage());
            out.print("{\"success\":false,\"message\":\"Invalid JSON\"}");
            return;
        }

        String transferType = payload.optString("transferType", "");
        String content = payload.optString("content", "");
        String noiDungGoc = payload.optString("description", "");
        double transferAmount = payload.optDouble("transferAmount", -1);

        System.out.println("transferType: " + transferType);
        System.out.println("content: " + content);
        System.out.println("description: " + noiDungGoc);
        System.out.println("transferAmount: " + transferAmount);

        // Chỉ xử lý giao dịch tiền VÀO (không xử lý tiền ra)
        if (!"in".equals(transferType)) {
            System.out.println(">>> BỎ QUA: không phải giao dịch tiền vào (transferType=" + transferType + ")");
            out.print("{\"success\":true}");
            return;
        }

        // Bước 3: tìm mã đơn hàng (DHxxxxxxxxxx) trong nội dung chuyển khoản.
        // Ngân hàng có thể viết hoa/thường khác nhau hoặc bỏ dấu cách, nên
        // chuẩn hóa về chữ hoa, bỏ khoảng trắng trước khi so khớp.
        String noiDungGop = (content + " " + noiDungGoc).toUpperCase().replaceAll("\\s+", "");
        String maGiaoDich = trichMaGiaoDich(noiDungGop);

        System.out.println("Nội dung sau khi chuẩn hóa: " + noiDungGop);
        System.out.println("Mã giao dịch trích được: " + maGiaoDich);

        if (maGiaoDich == null) {
            // Không tìm thấy mã đơn nào khớp trong nội dung - có thể là
            // giao dịch khác không liên quan đến web (vẫn trả success)
            System.out.println(">>> BỎ QUA: không tìm thấy mã đơn (dạng DH...) trong nội dung chuyển khoản");
            out.print("{\"success\":true,\"message\":\"No matching order code\"}");
            return;
        }

        DonHangCho don = donHangChoDAO.findById(maGiaoDich);

        if (don == null) {
            System.out.println(">>> TỪ CHỐI: không tìm thấy DonHangCho với mã " + maGiaoDich);
            out.print("{\"success\":true,\"message\":\"Order not found\"}");
            return;
        }

        System.out.println("Tìm thấy đơn hàng chờ: trangThai=" + don.getTrangThai() + ", soTien=" + don.getSoTien());

        // Tránh xử lý trùng nếu SePay gọi webhook nhiều lần cho cùng 1 giao dịch
        if (!"Cho thanh toan".equals(don.getTrangThai())) {
            System.out.println(">>> BỎ QUA: đơn đã được xử lý trước đó (trangThai=" + don.getTrangThai() + ")");
            out.print("{\"success\":true,\"message\":\"Already processed\"}");
            return;
        }

        // Bước 4: kiểm tra số tiền chuyển đúng bằng số tiền đơn hàng
        BigDecimal soTienNhanDuoc = BigDecimal.valueOf(transferAmount);

        System.out.println("So sánh số tiền: nhận được=" + soTienNhanDuoc + ", đơn hàng cần=" + don.getSoTien());

        if (soTienNhanDuoc.compareTo(don.getSoTien()) != 0) {
            // Số tiền không khớp - không tự động xác nhận, cần đối soát
            // thủ công (khách chuyển thiếu/thừa)
            System.out.println(">>> BỎ QUA: số tiền không khớp");
            out.print("{\"success\":true,\"message\":\"Amount mismatch, needs manual review\"}");
            return;
        }

        // Bước 5: khớp đúng mã đơn + đúng số tiền -> tạo hóa đơn thật
        try {
            String maHoaDon = hoaDonDAO.taoHoaDonTuDonHangCho(don);
            donHangChoDAO.capNhatTrangThai(maGiaoDich, "Thanh cong", maHoaDon);
            System.out.println(">>> THÀNH CÔNG: đã tạo hóa đơn " + maHoaDon);
            out.print("{\"success\":true}");

        } catch (Exception e) {
            e.printStackTrace();
            donHangChoDAO.capNhatTrangThai(maGiaoDich, "That bai", null);
            System.out.println(">>> LỖI khi tạo hóa đơn: " + e.getMessage());
            // Tiền đã vào tài khoản nhưng không tạo được hóa đơn (vd hết
            // hàng ngay lúc đó) - cần đối soát/hoàn tiền thủ công
            out.print("{\"success\":true,\"message\":\"Order creation failed, needs manual refund\"}");
        }
    }

    // Tìm chuỗi dạng "DH" + số trong nội dung đã chuẩn hóa (chữ hoa, không dấu cách).
    // Trả về CHỈ PHẦN SỐ (không kèm "DH") vì đó chính là định dạng MaGiaoDich
    // được lưu trong DonHangCho (xem CartServlet.taoMaGiaoDich() - chỉ toàn số).
    private String trichMaGiaoDich(String noiDungChuanHoa) {

        String prefix = SePayConfig.MA_DON_PREFIX.toUpperCase();
        int idx = noiDungChuanHoa.indexOf(prefix);

        if (idx == -1) {
            return null;
        }

        StringBuilder sb = new StringBuilder();
        int i = idx + prefix.length();

        while (i < noiDungChuanHoa.length() && Character.isDigit(noiDungChuanHoa.charAt(i))) {
            sb.append(noiDungChuanHoa.charAt(i));
            i++;
        }

        return sb.length() > 0 ? sb.toString() : null;
    }

}