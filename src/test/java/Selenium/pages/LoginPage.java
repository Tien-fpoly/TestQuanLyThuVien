package Selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object cho trang Đăng nhập (/login).
 * Locator dùng By.name(...) vì login.jsp không gắn id cho input, chỉ có name.
 */
public class LoginPage {

    private final WebDriver driver;
    private final String baseUrl;

    private final By usernameInput = By.name("username");
    private final By passwordInput = By.name("password");
    private final By submitButton = By.cssSelector("button.btn-login");
    private final By errorAlert = By.cssSelector(".alert-danger");

    public LoginPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
    }

    public LoginPage open() {
        driver.get(baseUrl + "/login");
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(usernameInput));
        return this;
    }

    public void login(String username, String password) {
        driver.findElement(usernameInput).clear();
        driver.findElement(usernameInput).sendKeys(username);
        driver.findElement(passwordInput).clear();
        driver.findElement(passwordInput).sendKeys(password);
        driver.findElement(submitButton).click();
    }

    public boolean hasErrorMessage() {
        return !driver.findElements(errorAlert).isEmpty();
    }

    public String getErrorMessage() {
        return driver.findElement(errorAlert).getText();
    }
}
