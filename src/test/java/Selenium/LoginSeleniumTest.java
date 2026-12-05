package Selenium;

import Selenium.pages.LoginPage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Y4 - Kiểm thử tự động ĐĂNG NHẬP trên giao diện thật (trình duyệt thật),
 * tương ứng với TC_LOGIN_01, 03, 05, 07 đã thiết kế ở Y2 và đã kiểm chứng ở
 * tầng controller (Mockito) tại Y3. Ở đây kiểm chứng lại đúng những hành vi
 * đó nhưng qua UI thật, end-to-end (form HTML thật, trình duyệt thật).
 *
 * Nhóm @Tag("ui"): KHÔNG chạy trong CI (xem giải thích ở Y5 - workflow chỉ
 * chạy group "smoke"), vì cần Tomcat đang deploy ứng dụng thật + Chrome.
 */
@Tag("ui")
public class LoginSeleniumTest extends BaseSeleniumTest {

    // TC_LOGIN_01 (UI): đăng nhập đúng -> chuyển sang trang /home
    @Test
    void dangNhapDung_ChuyenDenTrangHome() {
        LoginPage loginPage = new LoginPage(driver, BASE_URL).open();
        loginPage.login("admin", "admin123");

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/home"));

        assertTrue(driver.getCurrentUrl().contains("/home"),
                "Sau khi đăng nhập đúng, URL phải chuyển sang /home");
    }

    // TC_LOGIN_03 (UI): sai mật khẩu -> hiển thị alert lỗi, vẫn ở trang /login
    @Test
    void dangNhapSaiMatKhau_HienThiLoi() {
        LoginPage loginPage = new LoginPage(driver, BASE_URL).open();
        loginPage.login("admin", "sai_mat_khau_123");

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(d -> loginPage.hasErrorMessage());

        assertTrue(loginPage.hasErrorMessage(), "Phải hiển thị thông báo lỗi khi sai mật khẩu");
        assertTrue(driver.getCurrentUrl().contains("/login"),
                "Đăng nhập thất bại thì không được rời khỏi trang /login");
    }

    // TC_LOGIN_05 (UI): username rỗng -> trình duyệt chặn submit nhờ thuộc
    // tính HTML5 "required" trên input (validate phía client), không gửi
    // request lên server
    @Test
    void dangNhapUsernameRong_BiChanBoiHtml5Required() {
        LoginPage loginPage = new LoginPage(driver, BASE_URL).open();
        loginPage.login("", "secret_sauce");

        // Form không submit được do thuộc tính "required" của input username
        // => vẫn ở nguyên trang /login, không có lỗi "error" từ server
        assertTrue(driver.getCurrentUrl().contains("/login"));
    }

    // TC_LOGIN_07 (UI): username/password có khoảng trắng thừa -> vẫn đăng
    // nhập thành công (LoginServlet có .trim())
    @Test
    void dangNhapCoKhoangTrangThua_VanThanhCong() {
        LoginPage loginPage = new LoginPage(driver, BASE_URL).open();
        loginPage.login("  admin  ", "  admin123  ");

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/home"));

        assertTrue(driver.getCurrentUrl().contains("/home"));
    }
}
