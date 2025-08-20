package SeleniumWebAutomationRestAssuredwithExtentReport;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import org.testng.annotations.Test;

import io.qameta.allure.Allure;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class post_method {
	

	public static String getToken() {
	
        RestAssured.baseURI = "https://qa.simplifyqa.com";

        String requestBody = "{\"email\": \"murari.n@simplify3x.com\", \"type\": \"Web\"}";

        Response response = given()
        		
            .header("Content-Type", "application/json")
            .body(requestBody)
       .when().post("/pm/auth/email")

       .then()
            .statusCode(200)
          
            .extract().response();

        System.out.println("Response Body:\n" + response.asPrettyString());
        String token = response.jsonPath().getString("token"); 
        System.out.println("Email Token: " + token);
        Allure.addAttachment("get email", response.getBody().asPrettyString());
        Allure.step("email token"+token);
        return token;
        
        
       
    }
	
	
	public static String AuthToken() {
		
		
		
     String requestBody = "{\"email\":\"murari.n@simplify3x.com\",\"password\":\"MURari@@122\",\"companyName\":\"UAT\",\"type\":\"web\"}";

     Response response = given()
     		
         .header("Content-Type", "application/json")
         
         .header("Authorization", getToken())

         .body(requestBody)
         .when().post("/pm/auth/login")
        

         .then()
         .statusCode(200)
       
         .extract().response();

     System.out.println("Login Response:\n" + response.asPrettyString());
     
     String accessToken = response.jsonPath().getString("accessToken"); 
     System.out.println("accessToken: " + accessToken);
     return accessToken;
 }
	public static String createparameter() {
		
		    String accessToken = AuthToken();

		    String requestBody = "{\"name\":\"sdffgfhjkl\",\"description\":\"\",\"type\":\"Local\",\"parameterType\":\"Alphanumeric\",\"moduleId\":0,\"defaultValue\":\"\",\"protected\":false,\"unique\":false,\"concat\":\"\",\"paramAttributes\":{\"maxLength\":0,\"minLength\":0,\"prefix\":\"\",\"suffix\":\"\"},\"projectId\":3}\r\n"
		    		+ "";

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

		    System.out.println("Create Parameter Response:\n" + response.asPrettyString());
		    return response.asString();
		}
	
	 public static void main(String[] args) {
		 getToken();
		 AuthToken();
		 createparameter();
	    }
	
	

}
