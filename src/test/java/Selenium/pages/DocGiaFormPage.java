package Selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Page Object cho form Thêm/Sửa độc giả (/docgia/add, /docgia/edit). */
public class DocGiaFormPage {

    private final WebDriver driver;
    private final String baseUrl;

    private final By maDGInput = By.name("maDG");
    private final By tenDGInput = By.name("tenDG");
    private final By diaChiInput = By.name("diaChi");
    private final By emailInput = By.name("email");
    private final By maLoaiDGSelect = By.name("maLoaiDG");
    private final By submitButton = By.cssSelector("button.btn-primary");
    private final By errorAlert = By.cssSelector(".alert-danger");

    public DocGiaFormPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
    }

    public DocGiaFormPage openAddForm() {
        driver.get(baseUrl + "/docgia/add");
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(maDGInput));
        return this;
    }

    public DocGiaFormPage openEditForm(String maDG) {
        driver.get(baseUrl + "/docgia/edit?maDG=" + maDG);
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(tenDGInput));
        return this;
    }

    public void nhapThongTin(String maDG, String tenDG, String diaChi, String email, String maLoaiDG) {
        if (maDG != null) {
            driver.findElement(maDGInput).clear();
            driver.findElement(maDGInput).sendKeys(maDG);
        }
        driver.findElement(tenDGInput).clear();
        driver.findElement(tenDGInput).sendKeys(tenDG);

        if (diaChi != null) {
            driver.findElement(diaChiInput).clear();
            driver.findElement(diaChiInput).sendKeys(diaChi);
        }
        if (email != null) {
            driver.findElement(emailInput).clear();
            driver.findElement(emailInput).sendKeys(email);
        }
        if (maLoaiDG != null) {
            new Select(driver.findElement(maLoaiDGSelect)).selectByValue(maLoaiDG);
        }
    }

    public void luu() {
        WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.presenceOfElementLocated(submitButton));
        // Dùng JS click thay vì click chuột thật của Selenium: có 1 phần tử
        // fixed/sticky (toast, banner...) đang đè đúng tọa độ nút Lưu khiến
        // click chuột thật bị chặn (ElementClickInterceptedException), dù
        // nút vẫn visible/enabled bình thường. JS click bỏ qua việc kiểm
        // tra tọa độ che khuất, gọi thẳng sự kiện click trên DOM.
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", btn);
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].click();", btn);
    }

    public boolean hasErrorMessage() {
        return !driver.findElements(errorAlert).isEmpty();
    }
}