package Selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class TaiKhoanListPage {

    private final WebDriver driver;
    private final String baseUrl;

    private final By successAlert = By.cssSelector(".alert-success");
    private final By tableBody = By.cssSelector("table tbody");

    public TaiKhoanListPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
    }

    public TaiKhoanListPage open() {
        driver.get(baseUrl + "/taikhoan/list");
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(tableBody));
        return this;
    }

    public boolean hasSuccessMessage() {
        return !driver.findElements(successAlert).isEmpty();
    }

    public boolean containsUsername(String tenDangNhap) {
        return driver.findElement(tableBody).getText().contains(tenDangNhap);
    }
}
