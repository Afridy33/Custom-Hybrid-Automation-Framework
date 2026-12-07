package utilities;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import testBase.BaseClass;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;

/**
 * TestNG listener -> HTML report in ./reports with browser, module groups,
 * data-provider parameters and a screenshot for every failed test.
 * Thread-safe so it works with CrossBrowser.xml (parallel="tests").
 */
public class ExtentReportManager implements ITestListener
{
    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> currentTest = new ThreadLocal<>();

    @Override
    public synchronized void onStart(ITestContext context)
    {
        if (extent != null) return;

        String timeStamp = new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss").format(new Date());
        String reportPath = System.getProperty("user.dir") + File.separator + "reports" + File.separator + "Test-Report-" + timeStamp + ".html";

        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setDocumentTitle("Hybrid Framework - Automation Report");
        spark.config().setReportName("OpenCart (TutorialsNinja) End-to-End Tests");

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Application", "TutorialsNinja OpenCart demo");
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Tester", System.getProperty("user.name"));
    }

    @Override
    public void onTestStart(ITestResult result)
    {
        String browser = browserOf(result);
        String name = result.getMethod().getMethodName();
        if (result.getParameters().length > 0)
        {
            name += " " + Arrays.toString(result.getParameters());
        }
        ExtentTest test = createTest(name + " [" + browser + "]");
        test.assignCategory(result.getMethod().getGroups());
        test.assignDevice(browser);
        currentTest.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result)
    {
        currentTest.get().log(Status.PASS, "Passed");
    }

    @Override
    public void onTestFailure(ITestResult result)
    {
        ExtentTest test = currentTest.get();
        test.log(Status.FAIL, "Failed: " + result.getThrowable());
        try
        {
            Object instance = result.getInstance();
            if (instance instanceof BaseClass base && base.driver != null)
            {
                String path = base.captureScreen(result.getMethod().getMethodName());
                test.addScreenCaptureFromPath(path);
            }
        }
        catch (Exception e)
        {
            test.log(Status.WARNING, "Could not capture screenshot: " + e.getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result)
    {
        ExtentTest test = currentTest.get();
        if (test == null)
        {
            test = createTest(result.getMethod().getMethodName() + " [" + browserOf(result) + "]");
            currentTest.set(test);
        }
        test.log(Status.SKIP, "Skipped: " + (result.getThrowable() == null ? "" : result.getThrowable().getMessage()));
    }

    @Override
    public synchronized void onFinish(ITestContext context)
    {
        if (extent != null) extent.flush();
    }

    private static synchronized ExtentTest createTest(String name)
    {
        return extent.createTest(name);
    }

    private static String browserOf(ITestResult result)
    {
        Object instance = result.getInstance();
        if (instance instanceof BaseClass base && base.browserName != null) return base.browserName;
        return "unknown";
    }
}
