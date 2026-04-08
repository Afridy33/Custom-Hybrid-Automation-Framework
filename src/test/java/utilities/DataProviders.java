package utilities;

import org.testng.annotations.DataProvider;

import java.io.IOException;

public class DataProviders
{

    @DataProvider(name="LoginData")
    public String[][] getData() throws IOException
    {
        String path = System.getProperty("user.dir") + "\\testData\\LoginDDT.xlsx"; // taking excel as an input

        XLUtility xlUtil = new XLUtility(path);

        int totalRows = xlUtil.getRowCount("LoginTestData");
        int totalColumns = xlUtil.getCellCount("LoginTestData", 1);
        /*It tells the method: Which row to inspect for counting columns.
           Without it, Apache POI literally cannot determine column count.*/

        //System.out.println(totalRows + "  "+ totalColumns);
        String[][] loginData = new String[totalRows][totalColumns];

        for(int i=1; i<= totalRows; i++)
        {
            for (int j=0; j< totalColumns; j++)
            {
                loginData[i-1][j] = xlUtil.getCellData("LoginTestData", i, j);
            }
        }

        return loginData;
    }
}
