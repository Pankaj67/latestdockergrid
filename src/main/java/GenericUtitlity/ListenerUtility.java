package GenericUtitlity;

import java.io.IOException;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

public class ListenerUtility extends BaseClass implements ITestListener {

    @Override
    public void onStart(ITestContext context) {
        Reporter.log("===== Test Suite Started: " + context.getName() + " =====", true);
    }

    @Override
    public void onFinish(ITestContext context) {
        Reporter.log("===== Test Suite Finished: " + context.getName() + " =====", true);
        extReport.flush();
    }

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTest testThread = extReport.createTest(result.getName());
        test.set(testThread);
        Reporter.log("Test Started: " + result.getName(), true);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        test.get().log(Status.PASS, "✅ Test Passed: " + result.getName());
        Reporter.log("Test PASSED: " + result.getName(), true);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        test.get().log(Status.FAIL, "❌ Test Failed: " + result.getName());
        test.get().log(Status.FAIL, result.getThrowable());

        try {
            TakesScreenshot ts = (TakesScreenshot) getDriver();
            String base64Screenshot = ts.getScreenshotAs(OutputType.BASE64);
            test.get().addScreenCaptureFromBase64String(base64Screenshot, "Failure Screenshot");
            wutil.getScreenShot(getDriver()); // optional file screenshot
        } catch (IOException e) {
            e.printStackTrace();
        }

        Reporter.log("Test FAILED: " + result.getName(), true);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        test.get().log(Status.SKIP, "⚠ Test Skipped: " + result.getName());
        if (result.getThrowable() != null) {
            test.get().log(Status.SKIP, result.getThrowable());
        }
        Reporter.log("Test SKIPPED: " + result.getName(), true);
    }
}
