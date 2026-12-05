package Selenium;

import DAO.TaiKhoanDAO;
import Model.TaiKhoan;
import Selenium.pages.TaiKhoanFormPage;
import Selenium.pages.TaiKhoanListPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Y4 - Kiểm thử tự động "ĐĂNG KÝ" trên giao diện thật.
 *
 * Giải thích lựa chọn: hệ thống QuanLyThuVien không có trang đăng ký công
 * khai cho người dùng mới (self sign-up) — tất cả tài khoản (DOCGIA, THUTHU,
 * ADMIN) đều do ADMIN tạo thủ công qua màn "Thêm tài khoản" (/taikhoan/add,
 * xem Filter/AuthFilter.java: route này chỉ ADMIN truy cập được). Vì đề bài
 * yêu cầu kiểm thử "đăng ký", test này coi luồng ADMIN tạo tài khoản DOCGIA
 * mới là luồng tương đương gần nhất, và đăng nhập bằng admin trước khi vào
 * form, đúng với kiến trúc thật của ứng dụng (không "chế" ra 1 trang đăng ký
 * không tồn tại trong code).
 */
@Tag("ui")
public class TaiKhoanRegisterSeleniumTest extends BaseSeleniumTest {

    private String tenDangNhapVuaTao;

    @AfterEach
    void cleanUp() {
        if (tenDangNhapVuaTao != null) {
            TaiKhoan tk = new TaiKhoanDAO().findByUsername(tenDangNhapVuaTao);
            if (tk != null) {
                new TaiKhoanDAO().delete(tk.getMaTK());
            }
        }
    }

    // TC_REGISTER_01: Admin đăng nhập, vào form "Thêm tài khoản", tạo tài
    // khoản DOCGIA mới hợp lệ -> thành công, xuất hiện trong danh sách
    @Test
    void admin_TaoTaiKhoanDocGiaMoi_ThanhCong() {
        loginAsAdmin();

        tenDangNhapVuaTao = "uitest_" + System.currentTimeMillis();

        new TaiKhoanFormPage(driver, BASE_URL)
                .openAddForm()
                .dangKy(tenDangNhapVuaTao, "Mk123456", "DOCGIA");

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/taikhoan/list"));

        TaiKhoanListPage listPage = new TaiKhoanListPage(driver, BASE_URL).open();
        assertTrue(listPage.containsUsername(tenDangNhapVuaTao),
                "Tài khoản vừa tạo phải xuất hiện trong danh sách tài khoản");

        TaiKhoan trongDB = new TaiKhoanDAO().findByUsername(tenDangNhapVuaTao);
        assertNotNull(trongDB, "Tài khoản phải thật sự được lưu vào DB");
        assertEquals("DOCGIA", trongDB.getRole());
    }

    // TC_REGISTER_02: tạo tài khoản với tên đăng nhập BỊ TRÙNG (đã tồn tại
    // sẵn "admin" từ script seed) -> vi phạm UNIQUE constraint TenDangNhap,
    // mong đợi hệ thống từ chối / báo lỗi, KHÔNG được tạo thêm 1 "admin" thứ 2
    @Test
    void admin_TaoTaiKhoanTrungTenDangNhap_KhongDuocTaoTrung() {
        loginAsAdmin();

        new TaiKhoanFormPage(driver, BASE_URL)
                .openAddForm()
                .dangKy("admin", "mat_khau_khac", "ADMIN"); // "admin" đã tồn tại sẵn

        // Dù servlet có show lỗi rõ ràng hay không, điều KIỆN BẤT BIẾN quan
        // trọng nhất là: DB không được có 2 bản ghi TenDangNhap="admin".
        // findByName() so khớp LIKE %keyword%; vì TaiKhoan.TenDangNhap là UNIQUE
        // trong schema SQL, chỉ đúng 1 bản ghi khớp chính xác "admin" là hợp lệ.
        long soLuongTrungTen = new TaiKhoanDAO().findByName("admin").stream()
                .filter(tk -> "admin".equals(tk.getTenDangNhap()))
                .count();
        assertEquals(1, soLuongTrungTen,
                "Không được phép tồn tại 2 tài khoản cùng tên đăng nhập 'admin'");
    }
}
