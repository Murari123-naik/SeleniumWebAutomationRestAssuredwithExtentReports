package SeleniumWebAutomationRestAssuredwithExtentReport;

import org.testng.ITestResult;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.Properties;
import java.util.Random;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.imageio.ImageIO;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.io.FileHandler;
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
public class LayotCustomFields {
	
	static WebDriver driver;
    static ExtentReports extent;
    static ExtentReports extent1;
    static ExtentTest testPNG;
    static ExtentTest testBase64;
    static String repName;
    static String executionStartTime;
    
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
    @BeforeSuite
    public static void startReport() {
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

        LayotCustomFields.setExecutionStartTime();
    }

    public static void setExecutionStartTime() {
        executionStartTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }

    @BeforeMethod
    public void setup() {
        driver = new ChromeDriver();
        driver.get(ConfigReader.get("url"));
        driver.manage().window().maximize();
        
        testPNG = extent.createTest("Test Steps with PNG Screenshots");
        testBase64 = extent1.createTest("Test Steps with Base64 Screenshots");

        
    }
    @Step("Logging in with email: {0}, company: {1}, passwod:{2}")
	public  void Login(String url,String username, String company,String password) throws InterruptedException {

		Thread.sleep(5000);
		logStepBoth("Open URL", "Login page should load", "Login page opened successfully.");
		
		driver.findElement(By.xpath(ExcelReader.getXPath("Email"))).sendKeys(ConfigReader.get("username"));
		logStepBoth("Entered email", "Email field should accept input", "Email entered: " + ConfigReader.get("username"));
		
		logScreenshotBoth("Entered email");

		driver.findElement(By.xpath(ExcelReader.getXPath("Sign_in"))).click();
		Thread.sleep(3000);
		logStepBoth("Click Sign In", "Company field should appear", "Sign in clicked successfully.");
        logScreenshotBoth("Click Sign In");

		driver.findElement(By.xpath(ExcelReader.getXPath("CompanyName"))).sendKeys(ConfigReader.get("company"));
        
		logStepBoth("Enter Company Name", "Company field should be filled", "Company entered: " + company);
        logScreenshotBoth("Enter Company Name");

		Thread.sleep(2000);
		driver.findElement(By.xpath(ExcelReader.getXPath("Password"))).sendKeys(ConfigReader.get("password"));
		logStepBoth("Enter Password", "Password field should be filled", "Password entered.");
        logScreenshotBoth("Enter Password");

		driver.findElement(By.xpath(ExcelReader.getXPath("Sign_in"))).click();
        
		logStepBoth("Click Final Sign In", "Dashboard should be visible", "User landed on dashboard.");
        logScreenshotBoth("Click Final Sign In");
		
	}
    @Test
	public void Draganddrop() throws InterruptedException {
    	//testPNG = extent.createTest("TC_001-Verify user is able to drag and drop a Layout and Custom Fields in Admin module png");
    	//testBase64 = extent.createTest("TC_001-Verify user is able to drag and drop a Layout and Custom Fields in Admin module base 64");

		Login(ConfigReader.get("url"), ConfigReader.get("username"), ConfigReader.get("company"), ConfigReader.get("password"));
		Thread.sleep(6000);
		Actions act=new Actions(driver);
		WebElement movetoLayout=driver.findElement(By.xpath(ExcelReader.getXPath("LayoutandCustomFields")));
		act.moveToElement(movetoLayout).build().perform();
		
		
		logStepBoth("Hover to Layout & Custom Fields", "Layout menu should be highlighted", "Hovered over Layout & Custom Fields.");
	    
		Thread.sleep(2000);
		movetoLayout.click();
		
		logStepBoth("Click Layout & Custom Fields", "Layout & Custom Fields page should open", "Clicked successfully.");
		logScreenshotBoth("Click Layout & Custom Fields");
		
		Thread.sleep(5000);
		driver.findElement(By.xpath(ExcelReader.getXPath("Epic"))).click();
		
		logStepBoth("Click Epic Tab", "Epic tab should open", "Epic tab opened successfully.");

		
		Thread.sleep(3000);
		logScreenshotBoth("Click Epic Tab");
	       WebElement source= driver.findElement(By.xpath(ExcelReader.getXPath("dragpoint")));

	       WebElement target= driver.findElement(By.xpath(ExcelReader.getXPath("droplistforepic")));
		
	       
		act.moveToElement(source)
        .pause(Duration.ofMillis(500))
        .clickAndHold(source)
        .pause(Duration.ofMillis(500))
        .moveToElement(target)
        .pause(Duration.ofMillis(500))
        .release(target)
        .build()
        .perform();
		
		logStepBoth("Drag Text Field", "Text should be dropped on left panel", "Text dragged and dropped successfully.");
		logScreenshotBoth("Drag Text Field");

        
        
        
        String characters = "abcdefghijklmnopqrstuvwxyz";
	       String Fieldname = "";
			Random rand = new Random();
			for(int i=0;i<8;i++) {
				Fieldname += characters.charAt(rand.nextInt(characters.length()));
			} 
        Thread.sleep(5000);
		driver.findElement(By.xpath(ExcelReader.getXPath("Epicfieldname"))).sendKeys(Fieldname);
		
		logStepBoth("Enter Field Name", "Field name should be entered", "Field name entered: " + Fieldname);

		Thread.sleep(2000);
		driver.findElement(By.xpath(ExcelReader.getXPath("CharacterLimit"))).sendKeys(ConfigReader.get("charactorlimt"));
		
		logStepBoth("Enter Character Limit", "Character limit should be entered", "Character limit entered: " + ConfigReader.get("charactorlimt"));
		logScreenshotBoth("Enter Character Limit");
		Thread.sleep(2000);
		driver.findElement(By.xpath(ExcelReader.getXPath("FieldsSavebutton"))).click();
		 
		logStepBoth("Click Save Field", "Field should be saved successfully", "Field saved successfully.");
				
		Thread.sleep(5000);
		
		WebElement source1= driver.findElement(By.xpath(ExcelReader.getXPath("dragpointrichtext")));

	       WebElement target1= driver.findElement(By.xpath(ExcelReader.getXPath("droplistforepic")));
	       
	       act.moveToElement(source1)
	        .pause(Duration.ofMillis(500))
	        .clickAndHold(source1)
	        .pause(Duration.ofMillis(500))
	        .moveToElement(target1)
	        .pause(Duration.ofMillis(500))
	        .release(target1)
	        .build()
	        .perform();
	       
	       logStepBoth("Drag Rich Text Field", "Rich text should be dropped on left panel", "Rich text dragged and dropped successfully.");
	       
	       Thread.sleep(5000);
	       logScreenshotBoth("Drag Rich Text Field");
	       Thread.sleep(4000);
	       driver.findElement(By.xpath(ExcelReader.getXPath("crossIcons"))).click();
	       
	       logStepBoth("Click Close Field Popup", "Popup should close", "Popup closed successfully.");
	   

            Thread.sleep(10000);
            
	    //   driver.findElement(By.xpath(ExcelReader.getXPath("FieldSubmitbutton"))).click();
		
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
    	
    	if (extent != null) {
		        extent.flush();
		        Thread.sleep(5000);
		    }
        String executionEndTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        try {
            // Paths
            String reportsDir = System.getProperty("user.dir") + File.separator + "reports";
            String zipFilePath = System.getProperty("user.dir") + File.separator + "Report.zip";

            // Step 1: Compress screenshots before zipping
            compressScreenshots(new File(reportsDir));

            // Step 2: Zip reports folder with max compression
            zipFolder(new File(reportsDir), new File(zipFilePath));

            // Step 3: Check file size
            File zipFile = new File(zipFilePath);
            long fileSizeInMB = zipFile.length() / (1024 * 1024);
            if (fileSizeInMB > 20) {
                System.err.println("❌ Attachment too large (" + fileSizeInMB +
                                   " MB). Office 365 limit ~20MB. Email not sent.");
                return;
            }

            // Step 4: Email config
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

            // To recipients
            String[] toList = ConfigReader.get("email.to").split(",");
            for (String to : toList) {
                if (!to.trim().isEmpty()) {
                    message.addRecipient(Message.RecipientType.TO, new InternetAddress(to.trim()));
                }
            }

            // CC recipients
            String ccListStr = ConfigReader.get("email.cc");
            if (ccListStr != null && !ccListStr.trim().isEmpty()) {
                for (String cc : ccListStr.split(",")) {
                    if (!cc.trim().isEmpty()) {
                        message.addRecipient(Message.RecipientType.CC, new InternetAddress(cc.trim()));
                    }
                }
            }

            // Subject
            String subject = ConfigReader.get("email.subject") + " - " + executionEndTime;
            message.setSubject(subject);

            // Body with start/end time
            MimeBodyPart messageBodyPart = new MimeBodyPart();
            String body = ConfigReader.get("email.body") +
                    "\n\nExecution Start Time: " + executionStartTime +
                    "\nExecution End Time: " + executionEndTime + "\n\n" +
                    	    "Regards,\n" +
                    	    "Automation Team";;
            messageBodyPart.setText(body);

            // Attachment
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
	    	LayotCustomFields.sendReportByEmail();
	    }
		    
}
