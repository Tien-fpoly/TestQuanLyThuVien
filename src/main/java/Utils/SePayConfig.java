package Utils;

// ==========================================================
// Cấu hình kết nối SePay - dùng để tạo QR chuyển khoản và xác thực
// webhook khi có tiền vào tài khoản ngân hàng.
//
// QUAN TRỌNG: các giá trị bên dưới CHỈ LÀ CHỖ TRỐNG (placeholder).
// Bạn PHẢI:
//   1. Đăng ký tài khoản tại https://sepay.vn, liên kết với tài khoản
//      MB Bank thật của bạn (theo hướng dẫn của SePay - thường cần xác
//      thực qua SMS Banking hoặc kết nối Internet Banking).
//   2. Vào SePay Dashboard > Công ty > Ngân hàng để lấy đúng SỐ TÀI
//      KHOẢN đã liên kết, điền vào BANK_ACCOUNT_NUMBER.
//   3. Vào SePay Dashboard > Webhooks > Thêm mới, tạo 1 webhook trỏ về
//      SEPAY_WEBHOOK_URL bên dưới, chọn xác thực kiểu "API Key", đặt
//      1 API Key bất kỳ (ví dụ chuỗi ngẫu nhiên dài), rồi dán đúng API
//      Key đó vào WEBHOOK_API_KEY bên dưới - 2 bên PHẢI khớp nhau.
// ==========================================================
public class SePayConfig {

    // TODO: thay bằng số tài khoản MB Bank thật đã liên kết với SePay
    public static final String BANK_ACCOUNT_NUMBER = "0902670683";

    // Tên ngân hàng theo đúng danh sách SePay hỗ trợ (xem qr.sepay.vn/banks.json)
    public static final String BANK_NAME = "MBBank";

    // Tên chủ tài khoản (hiển thị trên QR cho khách yên tâm, không bắt buộc)
    public static final String BANK_ACCOUNT_HOLDER = "NGUYEN HUU QUAN";

    // TODO: đặt 1 chuỗi API Key ngẫu nhiên (tự nghĩ ra, càng dài càng khó đoán),
    // dán ĐÚNG chuỗi này khi tạo Webhook trên SePay Dashboard (mục Authorization)
    public static final String WEBHOOK_API_KEY = "sd2012_thuvien_2026_duantotnghiep";

    // URL ảnh QR động của SePay (không cần API key, public)
    public static final String QR_IMG_URL = "https://qr.sepay.vn/img";

    // Tiền tố gắn vào nội dung chuyển khoản để nhận diện đơn hàng
    // (VD nội dung sẽ là "DH20260803123456")
    public static final String MA_DON_PREFIX = "DH";
}