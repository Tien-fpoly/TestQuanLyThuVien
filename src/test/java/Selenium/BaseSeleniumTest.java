package Selenium;

import Selenium.pages.LoginPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * Lớp cha cho mọi test Selenium của dự án.
 *
 * - BASE_URL mặc định trỏ vào Tomcat local (http://localhost:8080/ThuVien).
 *   Có thể đổi bằng: mvn test -Dbase.url=http://may-khac:8080/ThuVien
 * - Headless mặc định BẬT (phù hợp chạy trên máy không có màn hình / CI).
 *   Muốn xem trình duyệt chạy trực tiếp: mvn test -Dselenium.headless=false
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
    void tearDownDriver() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** Helper dùng chung: đăng nhập bằng tài khoản admin mẫu từ script seed dữ liệu. */
    protected void loginAsAdmin() {
        new LoginPage(driver, BASE_URL).open().login("admin", "admin123");
    }
}
