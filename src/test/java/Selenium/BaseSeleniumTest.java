package Selenium;

import Selenium.pages.LoginPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Lớp cha cho mọi test Selenium của dự án.
 *
 * - BASE_URL mặc định trỏ vào Tomcat local (http://localhost:8080/ThuVien).
 *   Có thể đổi bằng: mvn test -Dbase.url=http://may-khac:8080/ThuVien
 * - Headless mặc định TẮT (mở Chrome thật lên khi chạy). Muốn chạy ngầm
 *   (CI/server không màn hình): mvn test -Dselenium.headless=true
 * - TỰ ĐỘNG CHỤP MÀN HÌNH: sau mỗi test (dù Pass hay Fail), một ảnh PNG
 *   được lưu lại tự động vào thư mục target/selenium-screenshots/ trước khi
 *   trình duyệt đóng lại — không cần tự bấm chụp màn hình kịp thời nữa.
 *   Tên file = <TênLớpTest>_<tênPhươngThứcTest>.png, dễ đối chiếu với
 *   Test Case ID khi dán vào file Excel Test Case.
 *
 * YÊU CẦU: ứng dụng ThuVien.war đã được deploy và Tomcat đang chạy tại
 * BASE_URL trước khi chạy các test này (khác với test ở Servlet/*Test.java,
 * vốn chỉ cần SQL Server chứ không cần Tomcat).
 */
public abstract class BaseSeleniumTest {

    protected static final String BASE_URL =
            System.getProperty("base.url", "http://localhost:8080/ThuVien");

    protected WebDriver driver;

    @BeforeAll
    static void setupDriverManager() {
        WebDriverManager.chromedriver().setup();
    }

    @BeforeEach
    void setUpDriver() {
        boolean headless = Boolean.parseBoolean(System.getProperty("selenium.headless", "false"));

        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1366,900");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        driver = new ChromeDriver(options);
    }

    @AfterEach
    void tearDownDriver(TestInfo testInfo) {
        if (driver != null) {
            try {
                capNhatAnhChupManHinh(testInfo);
            } catch (Exception e) {
                System.err.println("Không chụp được màn hình cho test "
                        + testInfo.getDisplayName() + ": " + e.getMessage());
            }
            driver.quit();
        }
    }

    /**
     * Tự động chụp lại trạng thái trình duyệt ngay TRƯỚC KHI đóng lại, lưu
     * thành file PNG trong target/selenium-screenshots/. Chạy với mọi test
     * (Pass lẫn Fail) vì ảnh được chụp ở @AfterEach, không phụ thuộc kết quả.
     */
    private void capNhatAnhChupManHinh(TestInfo testInfo) throws IOException {
        File anhTam = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

        String tenLop = testInfo.getTestClass().map(Class::getSimpleName).orElse("UnknownClass");
        String tenPhuongThuc = testInfo.getTestMethod().map(m -> m.getName()).orElse("unknownMethod");

        Path thuMuc = Paths.get("target", "selenium-screenshots");
        Files.createDirectories(thuMuc);

        Path dich = thuMuc.resolve(tenLop + "_" + tenPhuongThuc + ".png");
        Files.copy(anhTam.toPath(), dich, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Đã lưu ảnh minh chứng: " + dich.toAbsolutePath());
    }

    /** Helper dùng chung: đăng nhập bằng tài khoản admin mẫu từ script seed dữ liệu. */
    protected void loginAsAdmin() {
        new LoginPage(driver, BASE_URL).open().login("admin", "admin123");
    }
}