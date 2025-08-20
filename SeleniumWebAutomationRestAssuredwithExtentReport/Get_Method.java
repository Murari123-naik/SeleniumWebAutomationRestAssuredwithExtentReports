package SeleniumWebAutomationRestAssuredwithExtentReport;

import static io.restassured.RestAssured.given;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class Get_Method {
	
	public static boolean getvalue()
    {
   	 boolean status =true;
   	
        RestAssured.baseURI = "https://reqres.in/api/users?page=2";

   	 Response response3 =given()
   			
				 .when()
				 .get("https://reqres.in/api/users?page=2");
				 if (response3.getStatusCode() == 200) {
					 System.out.println(response3.getBody().asString());
				 }
				 else
				 {
					 status =false;
				 }
   	 return status;
    }

	public static void main(String[] args) {
		
		getvalue();
		
		
		

	}

}
