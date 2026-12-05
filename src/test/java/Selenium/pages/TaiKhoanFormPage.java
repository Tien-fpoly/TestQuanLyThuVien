package Selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object cho form Thêm tài khoản (/taikhoan/add).
 *
 * Trong hệ thống này KHÔNG có chức năng tự đăng ký công khai (self sign-up):
 * tài khoản DOCGIA/THUTHU được tạo ra bởi ADMIN qua màn /taikhoan/add. Đây là
 * màn hình gần nhất với khái niệm "đăng ký" theo yêu cầu Y4 của đề bài, nên
 * được chọn làm đối tượng test cho luồng "đăng ký" (xem giải thích trong báo
 * cáo Y4).
 */
public class TaiKhoanFormPage {

    private final WebDriver driver;
    private final String baseUrl;

    private final By tenDangNhapInput = By.name("tenDangNhap");
    private final By matKhauInput = By.name("matKhau");
    private final By roleSelect = By.name("role");
    private final By submitButton = By.cssSelector("button.btn-primary");
    private final By errorAlert = By.cssSelector(".alert-danger");

    public TaiKhoanFormPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
    }

    public TaiKhoanFormPage openAddForm() {
        driver.get(baseUrl + "/taikhoan/add");
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(tenDangNhapInput));
        return this;
    }

    public void dangKy(String tenDangNhap, String matKhau, String role) {
        driver.findElement(tenDangNhapInput).sendKeys(tenDangNhap);
        driver.findElement(matKhauInput).sendKeys(matKhau);
        new Select(driver.findElement(roleSelect)).selectByValue(role);
        driver.findElement(submitButton).click();
    }

    public boolean hasErrorMessage() {
        return !driver.findElements(errorAlert).isEmpty();
    }

    public String getErrorMessage() {
        return driver.findElement(errorAlert).getText();
    }
}
