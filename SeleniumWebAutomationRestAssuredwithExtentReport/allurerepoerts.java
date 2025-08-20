package SeleniumWebAutomationRestAssuredwithExtentReport;
import static io.restassured.RestAssured.given;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import io.qameta.allure.Allure;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;


public class allurerepoerts {

	    String token;
	    String accessToken;

	    @Test(priority = 1)
	    public void getTokenTest() {
	        RestAssured.baseURI = "https://qa.simplifyqa.com";

	        String requestBody = "{\"email\": \"murari.n@simplify3x.com\", \"type\": \"Web\"}";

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
	        Allure.step("Response Code (Get Token): " + response.getStatusCode());

	        token = response.jsonPath().getString("token");
	        Allure.step("Extracted Email Token: " + token);
	    }

	   // @Test(priority = 2, description = "getTokenTest")
	    public void authTokenTest() {
	        String requestBody = "{\"email\":\"murari.n@simplify3x.com\",\"password\":\"MURari@@122\",\"companyName\":\"UAT\",\"type\":\"web\"}";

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
	        Allure.step("Response Code (Auth Token): " + response.getStatusCode());

	        accessToken = response.jsonPath().getString("accessToken");
	        Allure.step("Extracted Access Token: " + accessToken);
	    }

	  //  @Test(priority = 3, description = "authTokenTest")
	    public void createParameterTest() {
	        String requestBody = "{"
	                + "\"name\":\"pargamgetername\","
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
	                + "\"projectId\":3"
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
	        Allure.step("Response Code (Create Parameter): " + response.getStatusCode());
	    }

}
