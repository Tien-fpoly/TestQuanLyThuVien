package Extension;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.util.Optional;

/**
 * JUnit 5 Extension xuất báo cáo HTML bằng ExtentReports, tương đương
 * ExtentReportListener kiểu TestNG ở Lab 6, nhưng viết cho JUnit 5
 * (dùng interface TestWatcher thay vì ITestListener).
 *
 * Được auto-đăng ký cho TOÀN BỘ test (không cần @ExtendWith ở từng class)
 * thông qua cơ chế "Automatic Extension Registration" của JUnit 5:
 * xem file src/test/resources/junit-platform.properties và
 * src/test/resources/META-INF/services/org.junit.jupiter.api.extension.Extension
 *
 * Kết quả xuất ra: target/ExtentReport.html — được upload lên GitHub Actions
 * Artifacts ở bước cuối của workflow (xem Y5).
 */
public class ExtentReportExtension implements TestWatcher {

    private static final ExtentReports extent = buildExtentReports();

    private static ExtentReports buildExtentReports() {
        ExtentSparkReporter spark = new ExtentSparkReporter("target/ExtentReport.html");
        ExtentReports reports = new ExtentReports();
        reports.attachReporter(spark);
        Runtime.getRuntime().addShutdownHook(new Thread(reports::flush));
        return reports;
    }

    private ExtentTest testFor(ExtensionContext context) {
        String tenDayDu = context.getTestClass().map(Class::getSimpleName).orElse("UnknownClass")
                + " - " + context.getDisplayName();
        return extent.createTest(tenDayDu);
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        testFor(context).log(Status.PASS, "PASS");
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        ExtentTest t = testFor(context);
        t.log(Status.FAIL, "FAIL: " + (cause != null ? cause.getMessage() : "unknown error"));
        if (cause != null) {
            t.log(Status.FAIL, cause);
        }
    }

    @Override
    public void testDisabled(ExtensionContext context, Optional<String> reason) {
        testFor(context).log(Status.SKIP, "DISABLED: " + reason.orElse("(no reason given)"));
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        testFor(context).log(Status.SKIP, "ABORTED");
    }
}
