package utilities;

import org.testng.annotations.DataProvider;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;

/**
 * Data-driven layer: every DataProvider reads one sheet of testData/TestData.xlsx.
 * Row 0 is the header row and is skipped. Add rows in Excel - no code change needed.
 */
public class DataProviders
{
    @DataProvider(name = "LoginData")
    public String[][] getLoginData() throws IOException
    {
        return readSheet("LoginTestData");
    }

    @DataProvider(name = "RegistrationData")
    public String[][] getRegistrationData() throws IOException
    {
        return readSheet("RegistrationTestData");
    }

    @DataProvider(name = "SearchData")
    public String[][] getSearchData() throws IOException
    {
        return readSheet("SearchTestData");
    }

    public static String[][] readSheet(String sheetName) throws IOException
    {
        XLUtility xlUtil = new XLUtility(testDataPath());

        int totalRows = xlUtil.getRowCount(sheetName);          // last row index = number of data rows
        int totalColumns = xlUtil.getCellCount(sheetName, 0);   // header row decides the column count

        String[][] data = new String[totalRows][totalColumns];
        for (int i = 1; i <= totalRows; i++)
        {
            for (int j = 0; j < totalColumns; j++)
            {
                data[i - 1][j] = xlUtil.getCellData(sheetName, i, j);
            }
        }
        return data;
    }

    /** Path comes from config.properties (testDataFile) and works on Windows, macOS and Linux. */
    private static String testDataPath() throws IOException
    {
        Properties p = new Properties();
        try (FileReader reader = new FileReader(
                "src" + File.separator + "test" + File.separator + "resources" + File.separator + "config.properties"))
        {
            p.load(reader);
        }
        String relative = p.getProperty("testDataFile", "testData/TestData.xlsx").replace("/", File.separator);
        return System.getProperty("user.dir") + File.separator + relative;
    }
}
