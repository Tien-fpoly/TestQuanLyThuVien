package Selenium.pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Page Object cho màn hình danh sách độc giả (/docgia/list). */
public class DocGiaListPage {

    private final WebDriver driver;
    private final String baseUrl;

    private final By successAlert = By.cssSelector(".alert-success");
    private final By tableBody = By.cssSelector("table tbody");

    public DocGiaListPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
    }

    public DocGiaListPage open() {
        driver.get(baseUrl + "/docgia/list");
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(tableBody));
        return this;
    }

    /**
     * Chỉ CHỜ trang /docgia/list đã sẵn sàng, KHÔNG điều hướng lại
     * (không gọi driver.get()). Dùng sau khi đã redirect tới /docgia/list
     * rồi (ví dụ sau khi submit form thêm/sửa), để không làm mất flash
     * message "...thành công!" chỉ hiện đúng 1 lần ngay sau redirect -
     * nếu gọi lại open() ở đây, driver.get() sẽ tải lại trang và message
     * đó biến mất.
     */
    public DocGiaListPage waitLoaded() {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(tableBody));
        return this;
    }

    public boolean hasSuccessMessage() {
        return !driver.findElements(successAlert).isEmpty();
    }

    public boolean containsMaDG(String maDG) {
        return driver.findElement(tableBody).getText().contains(maDG);
    }

    /** Bấm nút xóa (icon thùng rác) của đúng dòng chứa maDG, rồi xác nhận confirm() của trình duyệt. */
    public void xoa(String maDG) {
        driver.findElement(By.cssSelector("a[href*='/docgia/delete?maDG=" + maDG + "']")).click();

        new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.alertIsPresent());
        Alert alert = driver.switchTo().alert();
        alert.accept(); // tương đương bấm "OK" trên confirm("Xóa độc giả này?")

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(tableBody));
    }
}