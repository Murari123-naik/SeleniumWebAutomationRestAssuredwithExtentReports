package SeleniumWebAutomationRestAssuredwithExtentReport;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelReader {


	    private static Map<String, String> xpathMap = new HashMap<>();

	    static {
	        try {
	            FileInputStream file = new FileInputStream("C:\\Users\\murari.n\\Documents\\ExcelReader.xlsx");
	            Workbook workbook = new XSSFWorkbook(file);
	            Sheet sheet = workbook.getSheetAt(0);
	            
	            for (Row row : sheet) {
	                if (row.getRowNum() == 0)
	                	continue; 
	                Cell keyCell = row.getCell(0);
	                Cell valueCell = row.getCell(1);
	                
	                
	                if (keyCell != null && valueCell != null) {
	                    xpathMap.put(keyCell.getStringCellValue(), valueCell.getStringCellValue());
	                }
	            }
	            workbook.close();
	            file.close();
	        } catch (IOException e) {
	            System.out.println("Error reading Excel file: " + e.getMessage());
	        }
	    }

	    public static String getXPath(String elementName) {
	        return xpathMap.get(elementName);
	    }

}
