package Selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Page Object cho form Them/Sua sach (/sach/add, /sach/edit). */
public class SachFormPage {

    private final WebDriver driver;
    private final String baseUrl;

    private final By maSachInput = By.name("maSach");
    private final By tenSachInput = By.name("tenSach");
    private final By donGiaInput = By.name("donGia");
    private final By soLuongInput = By.name("soLuong");
    private final By tenTheLoaiInput = By.name("tenTheLoai");
    private final By tenTGInput = By.name("tenTG");
    private final By tenNgonNguInput = By.name("tenNgonNgu");
    private final By tenNXBInput = By.name("tenNXB");
    private final By submitButton = By.cssSelector("button.btn-success");
    private final By errorAlert = By.cssSelector(".alert-danger");

    public SachFormPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
    }

    public SachFormPage openAddForm() {
        driver.get(baseUrl + "/sach/add");
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(maSachInput));
        return this;
    }

    public SachFormPage openEditForm(String maSach) {
        driver.get(baseUrl + "/sach/edit?maSach=" + maSach);
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(tenSachInput));
        return this;
    }

    /**
     * Nhap thong tin vao form. Tham so null nghia la BO QUA, khong dong vao
     * truong tuong ung (giu nguyen gia tri hien co - dung cho man hinh Sua).
     */
    public void nhapThongTin(String maSach, String tenSach, String donGia, String soLuong,
            String tenTheLoai, String tenTG, String tenNgonNgu, String tenNXB) {

        if (maSach != null) {
            driver.findElement(maSachInput).clear();
            driver.findElement(maSachInput).sendKeys(maSach);
        }
        if (tenSach != null) {
            driver.findElement(tenSachInput).clear();
            driver.findElement(tenSachInput).sendKeys(tenSach);
        }
        if (donGia != null) {
            driver.findElement(donGiaInput).clear();
            driver.findElement(donGiaInput).sendKeys(donGia);
        }
        if (soLuong != null) {
            driver.findElement(soLuongInput).clear();
            driver.findElement(soLuongInput).sendKeys(soLuong);
        }
        if (tenTheLoai != null) {
            driver.findElement(tenTheLoaiInput).clear();
            driver.findElement(tenTheLoaiInput).sendKeys(tenTheLoai);
        }
        if (tenTG != null) {
            driver.findElement(tenTGInput).clear();
            driver.findElement(tenTGInput).sendKeys(tenTG);
        }
        if (tenNgonNgu != null) {
            driver.findElement(tenNgonNguInput).clear();
            driver.findElement(tenNgonNguInput).sendKeys(tenNgonNgu);
        }
        if (tenNXB != null) {
            driver.findElement(tenNXBInput).clear();
            driver.findElement(tenNXBInput).sendKeys(tenNXB);
        }
    }

    public void luu() {
        WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.presenceOfElementLocated(submitButton));
        // Dung JS click giong DocGiaFormPage: tranh truong hop co phan tu
        // fixed/sticky de len dung toa do nut Luu khien click chuot that
        // bi chan (ElementClickInterceptedException).
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", btn);
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].click();", btn);
    }

    public boolean hasErrorMessage() {
        return !driver.findElements(errorAlert).isEmpty();
    }
}
