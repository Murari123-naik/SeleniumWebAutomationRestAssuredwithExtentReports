package SeleniumWebAutomationRestAssuredwithExtentReport;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import javax.imageio.ImageIO;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.io.FileHandler;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import io.qameta.allure.Step;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

public class Create_Feature_ {
	
		static WebDriver driver;
	    public String FeatureName;
	    public String genMD;
	    public String EpicName;
	    static ExtentReports extent;
		static  ExtentTest test;
		static String repName;
		static String stepName;
		static String executionStartTime;
		static ExtentReports extent1;
	    static ExtentTest testPNG;
	    static ExtentTest testBase64; 
	    static  ExtentTest test1;
	    
	    
	    @BeforeSuite
	    public static void startReport() throws IOException {
	    	
	    	File reportDir = new File(System.getProperty("user.dir") + "/ExtentReports/");
		    if (reportDir.exists()) {
		        FileUtils.cleanDirectory(reportDir);  // deletes old reports
		    }
		    
	        String reportsDir = System.getProperty("user.dir") + "/reports";
	        new File(reportsDir + "/png").mkdirs();
	        new File(reportsDir + "/base64").mkdirs();

	        ExtentSparkReporter sparkPNG = new ExtentSparkReporter(reportsDir + "/png/index.html");
	        sparkPNG.config().setDocumentTitle("Automation Report - PNG Screenshots");
	        sparkPNG.config().setReportName("Test Execution - PNG");

	        ExtentSparkReporter sparkBase64 = new ExtentSparkReporter(reportsDir + "/base64/index.html");
	        sparkBase64.config().setDocumentTitle("Automation Report - Base64 Screenshots");
	        sparkBase64.config().setReportName("Test Execution - Base64");

	        extent = new ExtentReports();
	        extent1 = new ExtentReports();
	        extent.attachReporter(sparkPNG);
	        extent1.attachReporter(sparkBase64);
	        extent.setSystemInfo("Tester", "Murari Naik");
	        extent1.setSystemInfo("Tester", "Murari Naik");
	        

	        Create_Feature_.setExecutionStartTime();
	    }
	    @BeforeMethod
		public void setup() {
			 driver = new ChromeDriver();
			 driver.get(ConfigReader.get("url"));
			 driver.manage().window().maximize();
			 
			 
	    }
	    public static String extentReportName() {
			String reportName = ConfigReader.get("reportname");
			String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
			repName = System.getProperty("user.dir") + "/reports/index.html";
			return repName;
		}
	    public static void setExecutionStartTime() {
	        executionStartTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
	        System.out.println(executionStartTime);
	    }
	    public static String captureScreenshotPNG(String screenshotName) {
	        try {
	            String screenshotsDir = System.getProperty("user.dir") + "/reports/png/screenshots";
	            File dir = new File(screenshotsDir);
	            if (!dir.exists()) dir.mkdirs();

	            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
	            String fileName = screenshotName + "_" + timestamp + ".png";
	            String filePath = screenshotsDir + "/" + fileName;

	            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
	            FileHandler.copy(srcFile, new File(filePath));

	            return "./screenshots/" + fileName; // relative path for report
	        } catch (Exception e) {
	            e.printStackTrace();
	            return null;
	        }
	    }


	    public static String captureScreenshotBase64() {
	        try {
	            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
	        } catch (Exception e) {
	            e.printStackTrace();
	            return null;
	        }
	    }

	    public static void logScreenshotPNG(String message) {
	        String relativePath = captureScreenshotPNG(message.replaceAll(" ", "_"));
	        if (relativePath != null) {
	            testPNG.pass(message, MediaEntityBuilder.createScreenCaptureFromPath(relativePath).build());
	        }
	    }

	    public static void logStepPNG(String stepName, String expected, String actual) {
	        String message = "<b>Step:</b> " + stepName +
	                "<br><b>Expected:</b> " + expected +
	                "<br><b>Actual:</b> " + actual;

	        if (!actual.toLowerCase().contains("error") || !actual.isEmpty()) {
	            testPNG.pass(message);
	        } else {
	            testPNG.fail(message);
	            throw new AssertionError("Step failed: " + stepName + " - Actual: " + actual);
	        }
	    }

	    // Base64-only
	    public static void logScreenshotBase64(String message) {
	        String base64 = captureScreenshotBase64();
	        if (base64 != null) {
	            testBase64.pass(message, MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
	        }
	    }

	    public static void logStepBase64(String stepName, String expected, String actual) {
	        String message = "<b>Step:</b> " + stepName +
	                "<br><b>Expected:</b> " + expected +
	                "<br><b>Actual:</b> " + actual;

	        if (!actual.toLowerCase().contains("error") || !actual.isEmpty()) {
	            testBase64.pass(message);
	        } else {
	            testBase64.fail(message);
	            throw new AssertionError("Step failed: " + stepName + " - Actual: " + actual);
	        }
	    }

	    // Both (if you want both reports together)
	    public static void logScreenshotBoth(String message) {
	        logScreenshotPNG(message);
	        logScreenshotBase64(message);
	    }

	    public static void logStepBoth(String stepName, String expected, String actual) {
	        logStepPNG(stepName, expected, actual);
	        logStepBase64(stepName, expected, actual);
	    }
	    @Step("Logging in with email: {0}, company: {1}, passwod:{2}")
		public  void Login(String url,String username, String company,String password) throws InterruptedException {
			
			
			Thread.sleep(5000);
			logStepBoth("Open URL", "Login page should load", "Login page opened successfully.");
			
			driver.findElement(By.xpath(ExcelReader.getXPath("Email"))).sendKeys(ConfigReader.get("username"));
			logStepBoth("Entered email", "Email field should accept input", "Email entered: " + ConfigReader.get("username"));
			
			logScreenshotBoth("Entered email");
			
			Thread.sleep(3000);
			driver.findElement(By.xpath(ExcelReader.getXPath("Sign_in"))).click();
			Thread.sleep(3000);
			logStepBoth("Click Sign In", "Company field should appear", "Sign in clicked successfully.");

			driver.findElement(By.xpath(ExcelReader.getXPath("CompanyName"))).sendKeys(ConfigReader.get("company"));
			logStepBoth("Enter Company Name", "Company field should be filled", "Company entered: " + company);
	       
			logScreenshotBoth("Enter Company Name");

	        
			Thread.sleep(2000);
			driver.findElement(By.xpath(ExcelReader.getXPath("Password"))).sendKeys(ConfigReader.get("password"));
			logStepBoth("Enter Password", "Password field should be filled", "Password entered.");

			driver.findElement(By.xpath(ExcelReader.getXPath("Sign_in"))).click();
			logStepBoth("Click Final Sign In", "Dashboard should be visible", "User landed on dashboard.");
	        
			logScreenshotBoth("Click Final Sign In");

			
			
		}
		@Step("Details:{0},FeatureName:{1},MD:{2},Projectname:{3};assignee:{4}")
		public void create_Feature(String FeatureName,String MD,String Projectname,String assignee) throws InterruptedException {
			Thread.sleep(5000);
			Actions act=new Actions(driver);
			WebElement RequirementManagement=driver.findElement(By.xpath(ExcelReader.getXPath("Requirement_Management")));
			act.moveToElement(RequirementManagement).build().perform();
			Thread.sleep(3000);
			logStepBoth("Hover on Requirement Management", "Menu should expand", "Hovered successfully.");

			driver.findElement(By.xpath(ExcelReader.getXPath("Requirement_Management"))).click();
			logStepBoth("Click Requirement Management", "Page should load", "Navigated to Requirement Management.");
	        
			logScreenshotBoth("Click Requirement Management");

		
			Thread.sleep(10000);
			driver.findElement(By.xpath(ExcelReader.getXPath("searchby"))).click();
			logStepBoth("Click Search Filter", "Filter dropdown should appear", "Search filter clicked.");

			Thread.sleep(5000);
			
			if(ExcelReader.getXPath("MD_module").equalsIgnoreCase(ConfigReader.get(MD))) {
				Thread.sleep(5000);
				driver.findElement(By.xpath(ExcelReader.getXPath("switchtouserstory_view"))).click();
				logStepBoth("Switch to User Story View", "User story view should load", "Switched successfully.");

			}
			else {
				Thread.sleep(3000);
				
			}
			 
			Thread.sleep(3000);
			driver.findElement(By.xpath(ExcelReader.getXPath("create"))).click();
			Thread.sleep(3000);
			logStepBoth("Click Create Button", "Creation options should appear", "Create menu opened.");

			driver.findElement(By.xpath(ExcelReader.getXPath("create_feature"))).click();
			logStepBoth("Clicked 'Create Feature'", "Feature form should open", "Feature form opened successfully");

			Thread.sleep(3000);
			driver.findElement(By.xpath(ExcelReader.getXPath("feature_name"))).sendKeys(FeatureName);
			logStepBoth("Entered Feature Name", "Feature name should be accepted", "Entered: " + FeatureName);
			logScreenshotBoth("Entered Feature Name");

			Thread.sleep(5000);
			driver.findElement(By.xpath(ExcelReader.getXPath("unassinged"))).click();
			logStepBoth("Click Assignee Dropdown", "Assignee list should be visible", "Dropdown clicked.");

			
			driver.findElement(By.xpath(ExcelReader.getXPath("assignee"))).sendKeys(assignee);
			Thread.sleep(5000);
			logStepBoth("Enter Assignee", "Assignee should be entered", "Assignee entered: " + assignee);

			driver.findElement(By.xpath(ExcelReader.getXPath("selectassignee"))).click();
			Thread.sleep(2000);
			logStepBoth("Select Assignee", "Assignee should be selected", "Assignee selected.");

			driver.findElement(By.xpath(ExcelReader.getXPath("projctname"))).sendKeys(Projectname);
			Thread.sleep(2000);
			logStepBoth("Enter Project Name", "Project name should be entered", "Project: " + Projectname);

			driver.findElement(By.xpath(ExcelReader.getXPath("selectproject"))).click();
			Thread.sleep(2000);
			logStepBoth("Select Project", "Project should be selected", "Project selected.");

			driver.findElement(By.xpath(ExcelReader.getXPath("projectlabel"))).click();
			Thread.sleep(2000);
			logStepBoth("Click Project Label", "Label should be selected", "Label selected.");

			driver.findElement(By.xpath(ExcelReader.getXPath("planedstartdate"))).click();
			Thread.sleep(2000);
			driver.findElement(By.xpath(ExcelReader.getXPath("selectstartdate"))).click();
			Thread.sleep(2000);
			logStepBoth("Select Start Date", "Start date should be set", "Start date selected.");
	        
			logScreenshotBoth("Select Start Date");

			driver.findElement(By.xpath(ExcelReader.getXPath("planedenddate"))).click();
			Thread.sleep(2000);
			driver.findElement(By.xpath(ExcelReader.getXPath("selectenddate"))).click();
			Thread.sleep(3000);
			logStepBoth("Select End Date", "End date should be set", "End date selected.");

			driver.findElement(By.xpath(ExcelReader.getXPath("save"))).click();
			Thread.sleep(3000);	
			logStepBoth("Click Save", "Feature should be created", "Feature saved successfully.");
	        
	      String successmessage=  driver.findElement(By.xpath(ExcelReader.getXPath("Success_message"))).getText();
	        
	      logStepBoth("Get Success Message", "Success message should be read", "Success message is: " + successmessage);
	      
	      logScreenshotBoth("Get Success Message");
	     
	     
		}
		
		@Test
		public  void TC_001_CreateFeature() throws InterruptedException {
			testPNG = extent.createTest("TC_001-Verify when user wants to add a new Feature by clicking on + create  in Requirement Management page(all the mandatory fields and unassigned)");
	        testBase64 = extent1.createTest("TC_001-Verify when user wants to add a new Feature by clicking on + create in Requirement Management page(all the mandatory fields and unassigned)");
			
			

			Login(ConfigReader.get("url"), ConfigReader.get("username"), ConfigReader.get("company"), ConfigReader.get("password"));

			
			String characters = "abcdefghijklmnopqrstuvwxyz";
	      FeatureName = "";
			Random rand = new Random();
			for(int i=0;i<8;i++) {
				FeatureName += characters.charAt(rand.nextInt(characters.length()));
			}
			
			
		    genMD=ConfigReader.get("MD");
			
			create_Feature(FeatureName,genMD,ConfigReader.get("Projectname"),ConfigReader.get("assignee"));
			
			
	        String name = "";
			for(int i=0;i<8;i++) {
				name += characters.charAt(rand.nextInt(characters.length()));
			}
			
			
			
		}
		@Test
		 public void TC_002_FeatureNameAlreadyExit() throws InterruptedException {


			
			testPNG = extent.createTest("TC_002-Verify when user wants to add a new Feature by clicking on + create  in Requirement Management page(existing FT_NAME )");
	        testBase64 = extent1.createTest("TC_002-Verify when user wants to add a new Feature by clicking on + create  in Requirement Management page(existing FT_NAME )");
			
			 String MD=genMD;
			 Login(ConfigReader.get("url"), ConfigReader.get("username"), ConfigReader.get("company"), ConfigReader.get("password"));
			
			 Thread.sleep(5000);
				Actions act=new Actions(driver);
				WebElement RequirementManagement=driver.findElement(By.xpath(ExcelReader.getXPath("Requirement_Management")));
				act.moveToElement(RequirementManagement).build().perform();
				Thread.sleep(3000);
				logStepBoth("Hover on Requirement Management", "Menu should expand", "Hovered successfully.");

				driver.findElement(By.xpath(ExcelReader.getXPath("Requirement_Management"))).click();
				logStepBoth("Click Requirement Management", "Page should load", "Navigated to Requirement Management.");
		        
				logScreenshotBoth("Click Requirement Management");

			
				Thread.sleep(10000);
				driver.findElement(By.xpath(ExcelReader.getXPath("searchby"))).click();
				logStepBoth("Click Search Filter", "Filter dropdown should appear", "Search filter clicked.");

				Thread.sleep(5000);
				
				if(ExcelReader.getXPath("MD_module").equalsIgnoreCase(ConfigReader.get(MD))) {

					Thread.sleep(5000);
					driver.findElement(By.xpath(ExcelReader.getXPath("switchtouserstory_view"))).click();
					logStepBoth("Switch to User Story View", "User story view should load", "Switched successfully.");

				}
				else {
					Thread.sleep(3000);
					
				}
				 
				Thread.sleep(3000);
				driver.findElement(By.xpath(ExcelReader.getXPath("create"))).click();
				Thread.sleep(3000);
				logStepBoth("Click Create Button", "Creation options should appear", "Create menu opened.");

				driver.findElement(By.xpath(ExcelReader.getXPath("create_feature"))).click();
				logStepBoth("Clicked 'Create Feature'", "Feature form should open", "Feature form opened successfully");

				Thread.sleep(3000);
				driver.findElement(By.xpath(ExcelReader.getXPath("feature_name"))).sendKeys(FeatureName);
				logStepBoth("Entered Feature Name", "Feature name should be accepted", "Entered: " + FeatureName);
				
				logScreenshotBoth("Entered Feature Name");
				
				driver.findElement(By.xpath(ExcelReader.getXPath("Description"))).click();
				logStepBoth("Clicked Description field", "Should trigger duplicate name validation", "Clicked Description field");
				Thread.sleep(3000);
				String actualErrorMsg = driver.findElement(By.xpath(ExcelReader.getXPath("Namealreadyexists"))).getText();
				logStepBoth("Captured duplicate name error", "Error message should be displayed", "Actual: " + actualErrorMsg);

				
				String expectedErrorMsg = ConfigReader.get("NameAlreayExists");

				if (actualErrorMsg.equalsIgnoreCase(expectedErrorMsg)) {
					logStepBoth("Validated duplicate feature name error","Should display 'Name already exists'","Displayed: " + actualErrorMsg);
				   
					logScreenshotBoth("Validated duplicate feature name error");
				             	            
				} else {

					logStepBoth("Validation failed for duplicate feature name", "Should display: " + expectedErrorMsg,"Displayed: " + actualErrorMsg);            
				   
				}
	   	  
	     }
		@Test
		public void TC_003_Assigne_Feature() throws InterruptedException {


			
			testPNG = extent.createTest("TC_003-Verify when user wants to add a new Feature by clicking on + create  in Requirement Management page(all the mandatory fields and assigned to others)");
	        testBase64 = extent1.createTest("TC_003-Verify when user wants to add a new Feature by clicking on + create  in Requirement Management page(all the mandatory fields and assigned to others)");

			Login(ConfigReader.get("url"), ConfigReader.get("username"), ConfigReader.get("company"), ConfigReader.get("password"));

			
			 String characters = "abcdefghijklmnopqrstuvwxyz";
			    String newFeatureName = "";
			    Random rand = new Random();
			    for (int i = 0; i < 8; i++) {
			        newFeatureName += characters.charAt(rand.nextInt(characters.length()));
			    }
			    
			    String owner=ConfigReader.get("assignee");
			    create_Feature(newFeatureName, genMD, ConfigReader.get("Projectname"),owner);
			    logStepBoth("Feature Name Used", "Feature name should be unique", "Generated Feature: " + newFeatureName);
			    
			    
			    driver.findElement(By.xpath(ExcelReader.getXPath("FeatureSearch"))).sendKeys(newFeatureName);
			    logStepBoth("Search Feature", "Feature name should be entered in search field", "Entered: " + newFeatureName);
			    logScreenshotBoth("Search Feature");
			    
			   

			   
			  Thread.sleep(5000);

			
			String finalOwnerXpath = ExcelReader.getXPath("GetOwner").replace("#replace", owner);

			
			WebElement ownerElement = driver.findElement(By.xpath(finalOwnerXpath));

			
			String actualOwner = ownerElement.getText();
			logStepBoth("Fetched Owner from UI", "Should match assigned owner", "Actual owner from UI: " + actualOwner);

			
			if (actualOwner.equalsIgnoreCase(owner)) {
				logStepBoth("Validate Owner", "Owner name should be correctly assigned", "Validated owner: " + actualOwner);
				logScreenshotBoth("Validate Owner");
			} else {
				logStepBoth("Validate Owner", "Owner name should be correctly assigned",
			            "Owner name mismatch. Expected: " + owner + ", but got: " + actualOwner);
			    
				logScreenshotBoth("logStepWithScreenshot");
			}
		}
		
		@Step()
		public void AllTheMandatory(String FeatureName,String MD,String Projectname,String assignee,String Status,String Priority,String Description,String FeatureAssignee ) throws InterruptedException {
			
			
			Thread.sleep(5000);
			Actions act=new Actions(driver);
			WebElement RequirementManagement=driver.findElement(By.xpath(ExcelReader.getXPath("Requirement_Management")));
			act.moveToElement(RequirementManagement).build().perform();
			Thread.sleep(3000);
			logStepBoth("Hover on Requirement Management", "Menu should expand", "Hovered successfully.");

			driver.findElement(By.xpath(ExcelReader.getXPath("Requirement_Management"))).click();
			logStepBoth("Click Requirement Management", "Page should load", "Navigated to Requirement Management.");
			logScreenshotBoth("Click Requirement Management");

		
			Thread.sleep(10000);
			driver.findElement(By.xpath(ExcelReader.getXPath("searchby"))).click();
			logStepBoth("Click Search Filter", "Filter dropdown should appear", "Search filter clicked.");

			Thread.sleep(5000);
			
			if(ExcelReader.getXPath("MD_module").equalsIgnoreCase(ConfigReader.get(MD))) {
				Thread.sleep(5000);
				driver.findElement(By.xpath(ExcelReader.getXPath("switchtouserstory_view"))).click();
				logStepBoth("Switch to User Story View", "User story view should load", "Switched successfully.");

			}
			else {
				Thread.sleep(3000);
				
			}
			 
			Thread.sleep(3000);
			driver.findElement(By.xpath(ExcelReader.getXPath("create"))).click();
			Thread.sleep(3000);
			logStepBoth("Click Create Button", "Creation options should appear", "Create menu opened.");

			driver.findElement(By.xpath(ExcelReader.getXPath("create_feature"))).click();
			logStepBoth("Clicked 'Create Feature'", "Feature form should open", "Feature form opened successfully");

			Thread.sleep(3000);
			driver.findElement(By.xpath(ExcelReader.getXPath("feature_name"))).sendKeys(FeatureName);
			logStepBoth("Entered Feature Name", "Feature name should be accepted", "Entered: " + FeatureName);
			logScreenshotBoth("Entered Feature Name");

			Thread.sleep(5000);
			driver.findElement(By.xpath(ExcelReader.getXPath("unassinged"))).click();
			logStepBoth("Click Assignee Dropdown", "Assignee list should be visible", "Dropdown clicked.");

			
			driver.findElement(By.xpath(ExcelReader.getXPath("assignee"))).sendKeys(assignee);
			Thread.sleep(5000);
			logStepBoth("Enter Assignee", "Assignee should be entered", "Assignee entered: " + assignee);

			driver.findElement(By.xpath(ExcelReader.getXPath("selectassignee"))).click();
			Thread.sleep(2000);
			logStepBoth("Select Assignee", "Assignee should be selected", "Assignee selected.");
	       
	       driver.findElement(By.xpath(ExcelReader.getXPath("Status"))).click();
	       Thread.sleep(2000);
	       logStepBoth("Click on Status", "Status dropdown should open", "Status dropdown clicked");

	       WebElement MovetoStatusElement = driver.findElement(By.xpath(ExcelReader.getXPath("StstusMouseover")));
	       act.moveToElement(MovetoStatusElement).build().perform();
	       Thread.sleep(2000);
	       logStepBoth("Mouse hover on Status", "Should focus on status entry field", "Hovered on status field");

	       driver.findElement(By.xpath(ExcelReader.getXPath("StatusCrossIcon"))).click();
	       Thread.sleep(2000);
	       logStepBoth("Clear existing Status", "Old status should be removed", "Existing status cleared");

	       driver.findElement(By.xpath(ExcelReader.getXPath("EnterStatus"))).sendKeys(ConfigReader.get("Status"));
	       Thread.sleep(2000);
	       logStepBoth("Enter new Status", "New status should be typed in field", "New status entered");
	       logScreenshotBoth("Enter new Status");


	       driver.findElement(By.xpath(ExcelReader.getXPath("SelectStatus"))).click();
	       logStepBoth("Select Status from list", "Entered status should be selected", "Status selected"+"  "+Status);

	      
	       driver.findElement(By.xpath(ExcelReader.getXPath("Priority"))).click();
	       Thread.sleep(2000);
	       logStepBoth("Click on Priority", "Priority dropdown should open", "Priority dropdown clicked");

	       WebElement MovetoPriority = driver.findElement(By.xpath(ExcelReader.getXPath("MouseoverPriority")));
	       act.moveToElement(MovetoPriority).build().perform();
	       Thread.sleep(2000);
	       logStepBoth("Mouse hover on Priority", "Should focus on priority field", "Hovered on priority field");

	       driver.findElement(By.xpath(ExcelReader.getXPath("PriorityCrossIcon"))).click();
	       Thread.sleep(2000);
	       logStepBoth("Clear existing Priority", "Old priority should be removed", "Existing priority cleared");

	       driver.findElement(By.xpath(ExcelReader.getXPath("EnterPriority"))).sendKeys(ConfigReader.get("Priority"));
	       Thread.sleep(2000);
	       logStepBoth("Enter new Priority", "New priority should be typed in field", "New priority entered");

	       driver.findElement(By.xpath(ExcelReader.getXPath("SelectPriority"))).click();
	       logStepBoth("Select Priority from list", "Entered priority should be selected", "Priority selected"+"   "+Priority);
	       logScreenshotBoth("Select Priority from list");
	      
	       driver.findElement(By.xpath(ExcelReader.getXPath("FeatureDescription"))).sendKeys("Description");
	       logStepBoth("Enter Feature Description", "Description should be entered", "Feature description entered successfully");
	       logScreenshotBoth("Enter Feature Description");

	       
	       driver.findElement(By.xpath(ExcelReader.getXPath("projctname"))).sendKeys(Projectname);
			Thread.sleep(2000);
			logStepBoth("Enter Project Name", "Project name should be entered", "Project: " + Projectname);

			driver.findElement(By.xpath(ExcelReader.getXPath("selectproject"))).click();
			Thread.sleep(2000);
			logStepBoth("Select Project", "Project should be selected", "Project selected.");

			driver.findElement(By.xpath(ExcelReader.getXPath("projectlabel"))).click();
			Thread.sleep(2000);
			logStepBoth("Click Project Label", "Label should be selected", "Label selected.");

			driver.findElement(By.xpath(ExcelReader.getXPath("planedstartdate"))).click();
			Thread.sleep(2000);
			driver.findElement(By.xpath(ExcelReader.getXPath("selectstartdate"))).click();
			Thread.sleep(2000);
			logStepBoth("Select Start Date", "Start date should be set", "Start date selected.");
			logScreenshotBoth("Select Start Date");

			driver.findElement(By.xpath(ExcelReader.getXPath("planedenddate"))).click();
			Thread.sleep(2000);
			driver.findElement(By.xpath(ExcelReader.getXPath("selectenddate"))).click();
			Thread.sleep(3000);
			logStepBoth("Select End Date", "End date should be set", "End date selected.");

			driver.findElement(By.xpath(ExcelReader.getXPath("save"))).click();
			Thread.sleep(3000);	
			logStepBoth("Click Save", "Feature should be created", "Feature saved successfully.");
	       
	     String successmessage=  driver.findElement(By.xpath(ExcelReader.getXPath("Success_message"))).getText();
	       
	     logStepBoth("Get Success Message", "Success message should be read", "Success message is: " + successmessage);
	     logScreenshotBoth("Get Success Message");
	     
	     
	     Thread.sleep(5000);	
	     driver.findElement(By.xpath(ExcelReader.getXPath("FeatureSearch"))).sendKeys(FeatureName);
	     logStepBoth("Search Feature", "Feature name should be entered in search field", "Entered: " + FeatureName);
	     logScreenshotBoth("Search Feature");
	     
	     
	     String finalAssigne = ExcelReader.getXPath("GetOwner").replace("#replace", FeatureAssignee);

			
			WebElement ownerElement = driver.findElement(By.xpath(finalAssigne));

			
			String ActualAssignee = ownerElement.getText();
			logStepBoth("Fetched Owner from UI", "Should match assigned owner", "Actual owner from UI: " + ActualAssignee);

			
			if (ActualAssignee.equalsIgnoreCase(FeatureAssignee)) {
				logStepBoth("Validate Owner", "Owner name should be correctly assigned", "Validated owner: " + ActualAssignee);
				logScreenshotBoth("Validate Owner");
			} else {
				logStepBoth("Validate Owner", "Owner name should be correctly assigned",
			            "Owner name mismatch. Expected: " + FeatureAssignee + ", but got: " + ActualAssignee);
			    
				logScreenshotBoth("Validate Owner");
			}
	    
	       
	       
	       
	       
		}
		@Step
		public void createEpic(String EpicName,String MD,String Projectname,String assignee,String Status) throws InterruptedException {
			Thread.sleep(5000);
			Actions act = new Actions(driver);
			WebElement RequirementManagement = driver.findElement(By.xpath(ExcelReader.getXPath("Requirement_Management")));
			act.moveToElement(RequirementManagement).build().perform();
			Thread.sleep(3000);
			logStepBoth("Hover on Requirement Management", "Menu should expand", "Hovered successfully.");

			driver.findElement(By.xpath(ExcelReader.getXPath("Requirement_Management"))).click();
			logStepBoth("Click Requirement Management", "Page should load", "Navigated to Requirement Management.");
			logScreenshotBoth("Click Requirement Management");

			Thread.sleep(10000);
			driver.findElement(By.xpath(ExcelReader.getXPath("searchby"))).click();
			logStepBoth("Click Search Filter", "Filter dropdown should appear", "Search filter clicked.");

			Thread.sleep(5000);
			if (ExcelReader.getXPath("MD_module").equalsIgnoreCase(ConfigReader.get(MD))) {
			    Thread.sleep(5000);
			    driver.findElement(By.xpath(ExcelReader.getXPath("switchtouserstory_view"))).click();
			    logStepBoth("Switch to User Story View", "User story view should load", "Switched successfully.");
			} else {
			    Thread.sleep(3000);
			}

			Thread.sleep(3000);
			driver.findElement(By.xpath(ExcelReader.getXPath("create"))).click();
			Thread.sleep(3000);
			logStepBoth("Click Create Button", "Creation options should appear", "Create menu opened.");

			driver.findElement(By.xpath(ExcelReader.getXPath("CreateEpic"))).click();
			Thread.sleep(3000);
			driver.findElement(By.xpath(ExcelReader.getXPath("EpicName"))).sendKeys(EpicName);
			logStepBoth("Enter Epic Name", "Epic name should be entered", "Epic name entered: " + EpicName);

			Thread.sleep(5000);
			driver.findElement(By.xpath(ExcelReader.getXPath("unassinged"))).click();
			logStepBoth("Click Assignee Dropdown", "Assignee list should be visible", "Dropdown clicked.");

			driver.findElement(By.xpath(ExcelReader.getXPath("assignee"))).sendKeys(assignee);
			Thread.sleep(5000);
			logStepBoth("Enter Assignee", "Assignee should be entered", "Assignee entered: " + assignee);

			driver.findElement(By.xpath(ExcelReader.getXPath("selectassignee"))).click();
			Thread.sleep(2000);
			logStepBoth("Select Assignee", "Assignee should be selected", "Assignee selected.");

			driver.findElement(By.xpath(ExcelReader.getXPath("EpicStatus"))).click();
			Thread.sleep(2000);
			logStepBoth("Click on Status", "Status dropdown should open", "Status dropdown clicked");

			WebElement MovetoStatusElement = driver.findElement(By.xpath(ExcelReader.getXPath("EpicStatusMouseover")));
			act.moveToElement(MovetoStatusElement).build().perform();
			Thread.sleep(2000);
			logStepBoth("Mouse hover on Status", "Should focus on status entry field", "Hovered on status field");

			driver.findElement(By.xpath(ExcelReader.getXPath("EpicStatusCrossIcon"))).click();
			Thread.sleep(2000);
			logStepBoth("Clear existing Status", "Old status should be removed", "Existing status cleared");

			driver.findElement(By.xpath(ExcelReader.getXPath("EnterEpicStatus"))).sendKeys(ConfigReader.get("Status"));
			Thread.sleep(2000);
			logStepBoth("Enter new Status", "New status should be typed in field", "New status entered");
			logScreenshotBoth("Enter new Status");

			driver.findElement(By.xpath(ExcelReader.getXPath("SelectStatus"))).click();
			logStepBoth("Select Status from list", "Entered status should be selected", "Status selected: " + Status);

			driver.findElement(By.xpath(ExcelReader.getXPath("EpicProjectdetails"))).sendKeys(Projectname);
			Thread.sleep(2000);
			logStepBoth("Enter Project Name", "Project name should be entered", "Project: " + Projectname);

			driver.findElement(By.xpath(ExcelReader.getXPath("SelectEpicProject"))).click();
			Thread.sleep(2000);
			logStepBoth("Select Project", "Project should be selected", "Project selected.");

			driver.findElement(By.xpath(ExcelReader.getXPath("EpicProjectLabel"))).click();
			Thread.sleep(2000);
			logStepBoth("Click Project Label", "Label should be selected", "Label selected.");

			Thread.sleep(2000);
			driver.findElement(By.xpath(ExcelReader.getXPath("EpicPlannedStartdate"))).click();
			Thread.sleep(2000);
			driver.findElement(By.xpath(ExcelReader.getXPath("SelectEpicPlannedStartdate"))).click();
			Thread.sleep(2000);
			driver.findElement(By.xpath(ExcelReader.getXPath("EpicPlannedEndDate"))).click();
			Thread.sleep(2000);
			driver.findElement(By.xpath(ExcelReader.getXPath("SelectEpicPlannedEndDate"))).click();
			Thread.sleep(2000);
			driver.findElement(By.xpath(ExcelReader.getXPath("EpicSave"))).click();

			String successmessage = driver.findElement(By.xpath(ExcelReader.getXPath("Success_message"))).getText();
			logStepBoth("Get Success Message", "Success message should be read", "Success message is: " + successmessage);
			logScreenshotBoth("Get Success Message");
		     		
		}
		@Step
		public void createFeatureSelectEpic(String FeatureName,String MD,String Projectname,String assignee,String Status,String Priority,String Description) throws InterruptedException {

			Actions act=new Actions(driver);
			Thread.sleep(3000);
			driver.findElement(By.xpath(ExcelReader.getXPath("create"))).click();
			Thread.sleep(3000);
			logStepBoth("Click Create Button", "Creation options should appear", "Create menu opened.");

			driver.findElement(By.xpath(ExcelReader.getXPath("create_feature"))).click();
			logStepBoth("Clicked 'Create Feature'", "Feature form should open", "Feature form opened successfully");

			Thread.sleep(3000);
			driver.findElement(By.xpath(ExcelReader.getXPath("feature_name"))).sendKeys(FeatureName);
			logStepBoth("Entered Feature Name", "Feature name should be accepted", "Entered: " + FeatureName);
			logScreenshotBoth("Entered Feature Name");

			Thread.sleep(5000);
			driver.findElement(By.xpath(ExcelReader.getXPath("unassinged"))).click();
			logStepBoth("Click Assignee Dropdown", "Assignee list should be visible", "Dropdown clicked.");

			
			driver.findElement(By.xpath(ExcelReader.getXPath("assignee"))).sendKeys(assignee);
			Thread.sleep(5000);
			logStepBoth("Enter Assignee", "Assignee should be entered", "Assignee entered: " + assignee);

			driver.findElement(By.xpath(ExcelReader.getXPath("selectassignee"))).click();
			Thread.sleep(2000);
			logStepBoth("Select Assignee", "Assignee should be selected", "Assignee selected.");
	       
	       driver.findElement(By.xpath(ExcelReader.getXPath("Status"))).click();
	       Thread.sleep(2000);
	       logStepBoth("Click on Status", "Status dropdown should open", "Status dropdown clicked");

	       WebElement MovetoStatusElement = driver.findElement(By.xpath(ExcelReader.getXPath("StstusMouseover")));
	       act.moveToElement(MovetoStatusElement).build().perform();
	       Thread.sleep(2000);
	       logStepBoth("Mouse hover on Status", "Should focus on status entry field", "Hovered on status field");

	       driver.findElement(By.xpath(ExcelReader.getXPath("StatusCrossIcon"))).click();
	       Thread.sleep(2000);
	       logStepBoth("Clear existing Status", "Old status should be removed", "Existing status cleared");

	       driver.findElement(By.xpath(ExcelReader.getXPath("EnterStatus"))).sendKeys(ConfigReader.get("Status"));
	       Thread.sleep(2000);
	       logStepBoth("Enter new Status", "New status should be typed in field", "New status entered");
	       logScreenshotBoth("Enter new Status");


	       driver.findElement(By.xpath(ExcelReader.getXPath("SelectStatus"))).click();
	       logStepBoth("Select Status from list", "Entered status should be selected", "Status selected"+"  "+Status);

	      
	       driver.findElement(By.xpath(ExcelReader.getXPath("Priority"))).click();
	       Thread.sleep(2000);
	       logStepBoth("Click on Priority", "Priority dropdown should open", "Priority dropdown clicked");

	       WebElement MovetoPriority = driver.findElement(By.xpath(ExcelReader.getXPath("MouseoverPriority")));
	       act.moveToElement(MovetoPriority).build().perform();
	       Thread.sleep(2000);
	       logStepBoth("Mouse hover on Priority", "Should focus on priority field", "Hovered on priority field");

	       driver.findElement(By.xpath(ExcelReader.getXPath("PriorityCrossIcon"))).click();
	       Thread.sleep(2000);
	       logStepBoth("Clear existing Priority", "Old priority should be removed", "Existing priority cleared");

	       driver.findElement(By.xpath(ExcelReader.getXPath("EnterPriority"))).sendKeys(ConfigReader.get("Priority"));
	       Thread.sleep(2000);
	       logStepBoth("Enter new Priority", "New priority should be typed in field", "New priority entered");

	       driver.findElement(By.xpath(ExcelReader.getXPath("SelectPriority"))).click();
	       logStepBoth("Select Priority from list", "Entered priority should be selected", "Priority selected"+"   "+Priority);
	       logScreenshotBoth("Select Priority from list");
	      
	       driver.findElement(By.xpath(ExcelReader.getXPath("FeatureDescription"))).sendKeys("Description");
	       logStepBoth("Enter Feature Description", "Description should be entered", "Feature description entered successfully");
	       logScreenshotBoth("Enter Feature Description");

	       
	       driver.findElement(By.xpath(ExcelReader.getXPath("projctname"))).sendKeys(Projectname);
			Thread.sleep(2000);
			logStepBoth("Enter Project Name", "Project name should be entered", "Project: " + Projectname);

			driver.findElement(By.xpath(ExcelReader.getXPath("selectproject"))).click();
			Thread.sleep(2000);
			logStepBoth("Select Project", "Project should be selected", "Project selected.");

			driver.findElement(By.xpath(ExcelReader.getXPath("projectlabel"))).click();
			Thread.sleep(2000);
			logStepBoth("Click Project Label", "Label should be selected", "Label selected.");
	       
	       driver.findElement(By.xpath(ExcelReader.getXPath("SelectEpicPlaceholder"))).sendKeys(EpicName);
	       logStepBoth("Enter Epic Name in placeholder", "Epic name should be typed", "Entered Epic name: " + EpicName);
	       logScreenshotBoth("Enter Epic Name in placeholder");


	       Thread.sleep(2000);
	       
	       String basexpath=ExcelReader.getXPath("SelectEpic");
	       String selectEpic=basexpath.replace("#replace", EpicName);
	    
	       driver.findElement(By.xpath(selectEpic)).click();
	       logStepBoth("Select Epic from list", "Epic should be selected from suggestions", "Selected Epic: " + EpicName);


			driver.findElement(By.xpath(ExcelReader.getXPath("planedstartdate"))).click();
			Thread.sleep(2000);
			driver.findElement(By.xpath(ExcelReader.getXPath("selectstartdate"))).click();
			Thread.sleep(2000);
			logStepBoth("Select Start Date", "Start date should be set", "Start date selected.");
			logScreenshotBoth("Select Start Date");

			driver.findElement(By.xpath(ExcelReader.getXPath("planedenddate"))).click();
			Thread.sleep(2000);
			driver.findElement(By.xpath(ExcelReader.getXPath("selectenddate"))).click();
			Thread.sleep(3000);
			logStepBoth("Select End Date", "End date should be set", "End date selected.");

			driver.findElement(By.xpath(ExcelReader.getXPath("save"))).click();
			Thread.sleep(3000);	
			logStepBoth("Click Save", "Feature should be created", "Feature saved successfully.");
	       
	     String successmessage=  driver.findElement(By.xpath(ExcelReader.getXPath("Success_message"))).getText();
	       
	     logStepBoth("Get Success Message", "Success message should be read", "Success message is: " + successmessage);
	     logScreenshotBoth("Get Success Message");
	     
	     
	     Thread.sleep(6000);	
	     driver.findElement(By.xpath(ExcelReader.getXPath("Searchby"))).sendKeys(FeatureName);
	     logStepBoth("Search by Feature Name", "Feature name should be entered in search field", "Entered feature name: " + FeatureName);
	     Thread.sleep(6000);
	     String EpicSearchResults=driver.findElement(By.xpath(ExcelReader.getXPath("Epicsearchresults"))).getText();
	     Thread.sleep(3000);
	     String FeatureSearchresults = driver.findElement(By.xpath(ExcelReader.getXPath("Featuressearchresults"))).getText();
	     
	     if(EpicSearchResults.equalsIgnoreCase(EpicName)) {
	   	  logStepBoth("Validate Epic Name", "Epic name should match search result", "Epic name matched correctly: " + EpicSearchResults);
	   	  logScreenshotBoth("Validate Epic Name");

	   	    LocalDateTime.now(); 
	     }
	     else {
	   	  logStepBoth("❌ Validate Epic Name", "Epic name should match search result", 
	   		        "Mismatch. Expected: " + EpicName + ", but got: " + EpicSearchResults);
	   	  logScreenshotBoth("❌ Validate Epic Name");
	   	  
	     }
	     if(FeatureSearchresults.equalsIgnoreCase(FeatureName)) {
	   	  logStepBoth("Validate Feature Name", "Feature name should match search result", "Feature name matched correctly: " + FeatureSearchresults);
	   	  logScreenshotBoth("Validate Feature Name");


	     }else {
	   	  logStepBoth("❌ Validate Feature Name", "Feature name should match search result", 
	   	            "Mismatch. Expected: " + FeatureName + ", but got: " + FeatureSearchresults);
	   	  logScreenshotBoth("❌ Validate Feature Name");

	     }
	     
	     
		}
		
		
		@Test
	  public void TC_004_AllTheMandatoryDescription() throws InterruptedException {


			
			testPNG = extent.createTest("TC_004-Verify when user wants to add a new Feature by clicking on + create  in Requirement Management page(all the mandatory fields ,status ,property ,description and assigned)");
	        testBase64 = extent1.createTest("TC_004-Verify when user wants to add a new Feature by clicking on + create  in Requirement Management page(all the mandatory fields ,status ,property ,description and assigned)");

		   Login(ConfigReader.get("url"), ConfigReader.get("username"), ConfigReader.get("company"), ConfigReader.get("password"));
		   
			String characters = "abcdefghijklmnopqrstuvwxyz";
		      FeatureName = "";
				Random rand = new Random();
				for(int i=0;i<8;i++) {
					FeatureName += characters.charAt(rand.nextInt(characters.length()));
				} 
				
				
			     String Description = "";
					
					for(int i=0;i<8;i++) {
						Description += characters.charAt(rand.nextInt(characters.length()));
					} 
					
					 String FeatureAssignee=ConfigReader.get("assignee");
				AllTheMandatory(FeatureName,ConfigReader.get("MD"),ConfigReader.get("Projectname"),ConfigReader.get("assignee"),ConfigReader.get("Status"),ConfigReader.get("Priority"),Description,FeatureAssignee);
		   
		   
	  }
	  @Test
	  public void TC_005_CreateFeatureSelectEpic() throws InterruptedException {


		   
			testPNG = extent.createTest("TC_005-Verify when user wants to add a new Feature by clicking on + create  in Requirement Management page(all the mandatory fields and select epic)");
	        testBase64 = extent1.createTest("TC_005-Verify when user wants to add a new Feature by clicking on + create  in Requirement Management page(all the mandatory fields and select epic)");

		   Login(ConfigReader.get("url"), ConfigReader.get("username"), ConfigReader.get("company"), ConfigReader.get("password"));
		   String characters = "abcdefghijklmnopqrstuvwxyz";
		       EpicName = "";
				Random rand = new Random();
				for(int i=0;i<8;i++) {
					EpicName += characters.charAt(rand.nextInt(characters.length()));
				} 
												
					 String FeatureAssignee=ConfigReader.get("assignee");
					 createEpic(EpicName,ConfigReader.get("MD"),ConfigReader.get("Projectname"),ConfigReader.get("assignee"),ConfigReader.get("Status"));

					
				      FeatureName = "";
						
						for(int i=0;i<8;i++) {
							FeatureName += characters.charAt(rand.nextInt(characters.length()));
						} 
						
						
					     String Description = "";
							
							for(int i=0;i<8;i++) {
								Description += characters.charAt(rand.nextInt(characters.length()));
							} 
							
							 
							 
							 createFeatureSelectEpic(FeatureName,ConfigReader.get("MD"),ConfigReader.get("Projectname"),ConfigReader.get("assignee"),ConfigReader.get("Status"),ConfigReader.get("Priority"),Description);				 
		   
		   
	  }
		
		
		public class ReportHelper {
		    public static List<String> testMessages = new ArrayList<>();
		    public static int passedCount = 0;
		    public static int failedCount = 0;
		    public static int skippedCount = 0;
		}
		@AfterMethod
		public void captureResult(ITestResult result) {
		    String message;
		    switch (result.getStatus()) {
		        case ITestResult.FAILURE:
		            message = "❌ Test Failed: " + 
		                      (result.getThrowable() != null ? result.getThrowable().getMessage() : "Unknown error");
		            if (test != null) test.fail(message);
		            if (testPNG != null) testPNG.fail(message);
		            if (testBase64 != null) testBase64.fail(message);

		            ReportHelper.testMessages.add("<span style='color:red;'>" + message + "</span>");
		            ReportHelper.failedCount++;
		            break;

		        case ITestResult.SUCCESS:
		            message = "✅ Test Passed";
		            if (test != null) test.pass(message);
		            if (testPNG != null) testPNG.pass(message);
		            if (testBase64 != null) testBase64.pass(message);

		            ReportHelper.testMessages.add("<span style='color:green;'>" + message + "</span>");
		            ReportHelper.passedCount++;
		            break;

		        case ITestResult.SKIP:
		            message = "⚠️ Test Skipped: " + 
		                      (result.getThrowable() != null ? result.getThrowable().getMessage() : "No reason provided");
		            if (test != null) test.skip(message);
		            if (testPNG != null) testPNG.skip(message);
		            if (testBase64 != null) testBase64.skip(message);

		            ReportHelper.testMessages.add("<span style='color:orange;'>" + message + "</span>");
		            ReportHelper.skippedCount++;
		            break;
		    }
		}

		
		
		@AfterMethod
	    public void Logout(ITestResult result) throws InterruptedException {
		 
		 if (result.getStatus() == ITestResult.FAILURE) {
		        
		        System.out.println("Skipping logout due to test failure.");
		        driver.quit();
		        return;
		    }
		 
		 Thread.sleep(10000);	
	      driver.findElement(By.xpath(ExcelReader.getXPath("ProfleIcon"))).click();
	      Thread.sleep(3000);	
	      logStepBoth("Click Profile Icon", "Profile icon should be clickable", "Clicked successfully");
	      logScreenshotBoth("Click Profile Icon");
	      
	     String logout= driver.findElement(By.xpath(ExcelReader.getXPath("Logout"))).getText();
	     
	     logStepBoth("Click Logout", "Logout button should be visible and clickable", "Clicked logout with label: " + logout);
	     driver.findElement(By.xpath(ExcelReader.getXPath("Logout"))).click();
	     

	     Thread.sleep(3000);	
	    String SiimplfyLogo= driver.findElement(By.xpath(ExcelReader.getXPath("Simplify_logo"))).getText();
	    logStepBoth("Validate Logo", "SimplifyQA logo should be visible", "Logo text found: " + SiimplfyLogo);
	    logScreenshotBoth("Validate Logo");
	     driver.quit();
	     logStepBoth("Close Browser", "Browser should close", "Browser closed successfully");
	     
	     

	    }
		public static void sendReportByEmail() throws InterruptedException {
			 
			 if (extent != null) extent.flush();
			    if (extent1 != null) extent1.flush();
			    Thread.sleep(3000);

	       String executionEndTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

	       DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
       
	       LocalDateTime start = LocalDateTime.parse(executionStartTime, formatter);
	       LocalDateTime end   = LocalDateTime.parse(executionEndTime, formatter);

	      
	       Duration duration = Duration.between(start, end);

	       long hours   = duration.toHours();
	       long minutes = duration.toMinutesPart();  
	       long seconds = duration.toSecondsPart();  

	       String overallExecutionTime = String.format("%02dh %02dm %02ds", hours, minutes, seconds);

	       System.out.println("Overall Execution Time: " + overallExecutionTime);
	       
	       StringBuilder messageBuilder = new StringBuilder();
	       for (String msg : ReportHelper.testMessages) {
	           messageBuilder.append(msg).append("<br>");
	       }

	       

	       try {
	           
	           String reportsDir = System.getProperty("user.dir") + File.separator + "reports";
	           String zipFilePath = System.getProperty("user.dir") + File.separator + "CreateFeature.zip";

	           
	           compressScreenshots(new File(reportsDir));

	           
	           zipFolder(new File(reportsDir), new File(zipFilePath));

	           
	           File zipFile = new File(zipFilePath);
	           long fileSizeInMB = zipFile.length() / (1024 * 1024);
	           if (fileSizeInMB > 20) {
	               System.err.println("❌ Attachment too large (" + fileSizeInMB +
	                                  " MB). Office 365 limit ~20MB. Email not sent.");
	               return;
	           }

	           
	           final String fromEmail = ConfigReader.get("email.username");
	           final String password = ConfigReader.get("email.password");

	           Properties props = new Properties();
	           props.put("mail.smtp.host", "smtp.office365.com");
	           props.put("mail.smtp.port", "587");
	           props.put("mail.smtp.auth", "true");
	           props.put("mail.smtp.starttls.enable", "true");

	           Session session = Session.getInstance(props, new Authenticator() {
	               protected PasswordAuthentication getPasswordAuthentication() {
	                   return new PasswordAuthentication(fromEmail, password);
	               }
	           });

	           MimeMessage message = new MimeMessage(session);
	           message.setFrom(new InternetAddress(fromEmail));

	           
	           String[] toList = ConfigReader.get("email.to").split(",");
	           for (String to : toList) {
	               if (!to.trim().isEmpty()) {
	                   message.addRecipient(Message.RecipientType.TO, new InternetAddress(to.trim()));
	               }
	           }

	           
	           String ccListStr = ConfigReader.get("email.cc");
	           if (ccListStr != null && !ccListStr.trim().isEmpty()) {
	               for (String cc : ccListStr.split(",")) {
	                   if (!cc.trim().isEmpty()) {
	                       message.addRecipient(Message.RecipientType.CC, new InternetAddress(cc.trim()));
	                   }
	               }
	           }

	           
	           String subject = ConfigReader.get("email.subject") + " - " + executionEndTime;
	           message.setSubject(subject);

	           int totalTests = ReportHelper.passedCount + ReportHelper.failedCount + ReportHelper.skippedCount;
	           double passPercentage = totalTests > 0 
	                   ? ((double) ReportHelper.passedCount / totalTests) * 100 
	                   : 0.0;

	           


	          
	           String summaryTable =
		               "<h3>📊 Test Summary</h3>" +
		               "<table border='1' cellspacing='0' cellpadding='8' style='border-collapse:collapse; font-family:Arial, sans-serif; font-size:14px;'>" +
		               "<tr><td><b><span style='color:green;'>✅ Passed</span></b></td><td>" + ReportHelper.passedCount + "</td></tr>" +
		               "<tr><td><b><span style='color:red;'>❌ Failed</span></b></td><td>" + ReportHelper.failedCount + "</td></tr>" +
		               "<tr><td><b><span style='color:orange;'>⚠️ Skipped</span></b></td><td>" + ReportHelper.skippedCount + "</td></tr>" +
		               "<tr><td><b><span style='color:black;'>📌 Total</span></b></td><td><b>" + totalTests + "</b></td></tr>" +
		               "<tr><td><b><span style='color:blue;'>🎯 Pass %</span></b></td><td><b>" + String.format("%.2f", passPercentage) + "%</b></td></tr>" +
		               "</table><br>";
	           MimeBodyPart messageBodyPart = new MimeBodyPart();
	           String body =
	        		    "<html>" +
	        		    "<body>" +
	        		        ConfigReader.get("email.body") + "<br><br>" +

	        		        "<h3>📊 Execution Summary</h3>" +
	        		        "<table border='1' cellspacing='0' cellpadding='8' style='border-collapse:collapse; font-family:Arial, sans-serif; font-size:14px;'>" +
	        		            "<tr><td><b><span style='color:blue;'>Execution Start Time</span></b></td><td>" + executionStartTime + "</td></tr>" +
	        		            "<tr><td><b><span style='color:pink;'>Execution End Time</span></b></td><td>" + executionEndTime + "</td></tr>" +
	        		            "<tr><td><b><span style='color:purple;'>Overall Execution Time</span></b></td><td>" + overallExecutionTime + "</td></tr>" +
	        		        "</table><br>" +

	        		        summaryTable +  

	        		        "<h3>📝 Test Results</h3>" +
	        		        messageBuilder.toString() +   
	        		        "<br>" +

	        		        "Best Regards,<br>" +
	        		        "Automation Team<br><br>" +
	        		    "</body>" +
	        		    "</html>";
	           
	           
	           messageBodyPart.setContent(body, "text/html; charset=utf-8");
	          
	          
	        	       

	           
	           MimeBodyPart attachmentPart = new MimeBodyPart();
	           attachmentPart.attachFile(zipFile);

	           Multipart multipart = new MimeMultipart();
	           multipart.addBodyPart(messageBodyPart);
	           multipart.addBodyPart(attachmentPart);

	           message.setContent(multipart);

	           Transport.send(message);

	           System.out.println("✅ Email sent successfully with compressed zipped report!");
	       } catch (Exception e) {
	           e.printStackTrace();
	           System.err.println("❌ Failed to send email: " + e.getMessage());
	       }
	   }

	   private static void compressScreenshots(File dir) {
	       if (!dir.exists()) return;
	       File[] files = dir.listFiles();
	       if (files == null) return;

	       for (File file : files) {
	           if (file.isDirectory()) {
	               compressScreenshots(file);
	           } else {
	               String name = file.getName().toLowerCase();
	               if (name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".jpeg")) {
	                   try {
	                       BufferedImage original = ImageIO.read(file);
	                       if (original == null) continue;

	                       int targetWidth = 1000;
	                       int targetHeight = (original.getHeight() * targetWidth) / original.getWidth();

	                       Image scaled = original.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);
	                       BufferedImage outputImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
	                       Graphics2D g2d = outputImage.createGraphics();
	                       g2d.drawImage(scaled, 0, 0, null);
	                       g2d.dispose();

	                       // Overwrite with compressed JPG
	                       ImageIO.write(outputImage, "jpg", file);

	                     //  System.out.println("🖼 Compressed screenshot: " + file.getAbsolutePath());
	                   } catch (IOException e) {
	                       e.printStackTrace();
	                   }
	               }
	           }
	       }
	   }

	   
	   private static void zipFolder(File sourceFolder, File zipFile) throws IOException {
	       try (FileOutputStream fos = new FileOutputStream(zipFile);
	            ZipOutputStream zos = new ZipOutputStream(fos)) {
	           zos.setLevel(9); // Max compression
	           zipFileHelper(sourceFolder, sourceFolder.getName(), zos);
	       }
	   }

	   private static void zipFileHelper(File fileToZip, String fileName, ZipOutputStream zos) throws IOException {
	       if (fileToZip.isHidden()) return;
	       if (fileToZip.isDirectory()) {
	           if (!fileName.endsWith("/")) {
	               fileName += "/";
	           }
	           zos.putNextEntry(new ZipEntry(fileName));
	           zos.closeEntry();
	           File[] children = fileToZip.listFiles();
	           for (File childFile : children) {
	               zipFileHelper(childFile, fileName + childFile.getName(), zos);
	           }
	           return;
	       }
	       try (FileInputStream fis = new FileInputStream(fileToZip)) {
	           ZipEntry zipEntry = new ZipEntry(fileName);
	           zos.putNextEntry(zipEntry);
	           byte[] bytes = new byte[1024];
	           int length;
	           while ((length = fis.read(bytes)) >= 0) {
	               zos.write(bytes, 0, length);
	           }
	       }
	   }

		    @AfterSuite
		    public void afterSuite() throws InterruptedException {
		    	 if (extent != null) {
		    	        extent.flush();
		    	    }
		    	    if (extent1 != null) {
		    	        extent1.flush();
		    	    }
		    	    Create_Feature_.sendReportByEmail();
		    } 				

	}
		

	
	
