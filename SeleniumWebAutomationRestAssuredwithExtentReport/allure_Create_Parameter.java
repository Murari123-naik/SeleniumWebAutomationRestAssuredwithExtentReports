package SeleniumWebAutomationRestAssuredwithExtentReport;
import static io.restassured.RestAssured.given;

import java.util.Random;

import org.testng.annotations.Test;

import io.qameta.allure.Allure;
import io.restassured.RestAssured;
import io.restassured.response.Response;
public class allure_Create_Parameter {
	

	    String baseUri = "https://qa.simplifyqa.com";

	    @Test
	    public void runFullApiFlow() {
	        RestAssured.baseURI = baseUri;
	        
	        String characters = "abcdefghijklmnopqrstuvwxyz";
	        String randomString = "";

	        Random rand = new Random();

	        for (int i = 0; i < 6; i++) { 
	            randomString += characters.charAt(rand.nextInt(characters.length()));
	        }

	        System.out.println("Random String: " + randomString);

	        String token = getEmailToken("murari.n@simplify3x.com");
	        String accessToken = getAccessToken(token, "murari.n@simplify3x.com", "MURari@@122", "UAT");
	        createParameter(accessToken, randomString, 3);
	        
	        String RandomString;
	    }

	    public String getEmailToken(String email) {
	        String requestBody = "{\"email\": \"" + email + "\", \"type\": \"Web\"}";

	        Allure.addAttachment("Request Body - Get Token", requestBody);

	        Response response = given()
	                .header("Content-Type", "application/json")
	                .body(requestBody)
	                .when()
	                .post("/pm/auth/email")
	                .then()
	                .statusCode(200)
	                .extract()
	                .response();

	        Allure.addAttachment("Response Body - Get Token", response.getBody().asPrettyString());
	        Allure.step("Status Code (Get Token): " + response.getStatusCode());

	        String token = response.jsonPath().getString("token");
	        Allure.step("Extracted Email Token: " + token);
	        return token;
	    }

	    public String getAccessToken(String token, String email, String password, String companyName) {
	        String requestBody = "{"
	                + "\"email\":\"" + email + "\","
	                + "\"password\":\"" + password + "\","
	                + "\"companyName\":\"" + companyName + "\","
	                + "\"type\":\"web\"}";

	        Allure.addAttachment("Request Body - Auth Login", requestBody);

	        Response response = given()
	                .header("Content-Type", "application/json")
	                .header("Authorization", token)
	                .body(requestBody)
	                .when()
	                .post("/pm/auth/login")
	                .then()
	                .statusCode(200)
	                .extract()
	                .response();

	        Allure.addAttachment("Response Body - Auth Login", response.getBody().asPrettyString());
	        Allure.step("Status Code (Auth Token): " + response.getStatusCode());

	        String accessToken = response.jsonPath().getString("accessToken");
	        Allure.step("Extracted Access Token: " + accessToken);
	        return accessToken;
	    }

	    public void createParameter(String accessToken, String parameterName, int projectId) {
	        String requestBody = "{"
	                + "\"name\":\"" + parameterName + "\","
	                + "\"description\":\"\","
	                + "\"type\":\"Local\","
	                + "\"parameterType\":\"Alphanumeric\","
	                + "\"moduleId\":0,"
	                + "\"defaultValue\":\"\","
	                + "\"protected\":false,"
	                + "\"unique\":false,"
	                + "\"concat\":\"\","
	                + "\"paramAttributes\":{"
	                + "\"maxLength\":0,"
	                + "\"minLength\":0,"
	                + "\"prefix\":\"\","
	                + "\"suffix\":\"\"},"
	                + "\"projectId\":" + projectId
	                + "}";

	        Allure.addAttachment("Request Body - Create Parameter", requestBody);

	        Response response = given()
	                .header("Content-Type", "application/json")
	                .header("Authorization", "Bearer " + accessToken)
	                .body(requestBody)
	                .when()
	                .post("/tm/parameter")
	                .then()
	                .statusCode(200)
	                .extract()
	                .response();

	        Allure.addAttachment("Response Body - Create Parameter", response.getBody().asPrettyString());
	        Allure.step("Status Code (Create Parameter): " + response.getStatusCode());
	    }
}