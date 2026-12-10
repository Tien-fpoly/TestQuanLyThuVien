package Selenium.pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Page Object cho man hinh danh sach sach (/sach/list). */
public class SachListPage {

    private final WebDriver driver;
    private final String baseUrl;

    private final By successAlert = By.cssSelector(".alert-success");
    private final By tableBody = By.cssSelector("table tbody");

    public SachListPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
    }

    public SachListPage open() {
        driver.get(baseUrl + "/sach/list");
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(tableBody));
        return this;
    }

    /**
     * Chi CHO trang /sach/list da san sang, KHONG dieu huong lai (khong goi
     * driver.get()). Dung sau khi da redirect toi /sach/list roi (vi du sau
     * khi submit form them/sua), de khong lam mat thong bao
     * "...thanh cong!" - neu goi lai open() o day, driver.get() se tai lai
     * trang va mat flash message.
     */
    public SachListPage waitLoaded() {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(tableBody));
        return this;
    }

    public boolean hasSuccessMessage() {
        return !driver.findElements(successAlert).isEmpty();
    }

    public boolean containsMaSach(String maSach) {
        return driver.findElement(tableBody).getText().contains(maSach);
    }

    /** Bam nut xoa (icon thung rac) cua dung dong chua maSach, roi xac nhan confirm(). */
    public void xoa(String maSach) {
        driver.findElement(By.cssSelector("a[href*='/sach/delete?maSach=" + maSach + "']")).click();

        new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.alertIsPresent());
        Alert alert = driver.switchTo().alert();
        alert.accept(); // tuong duong bam "OK" tren confirm("Xoa sach nay?")

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(tableBody));
    }
}
