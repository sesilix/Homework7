package Bookstore;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class BookStoreTest {

    @BeforeClass
    public void setup() {
        RestAssured.useRelaxedHTTPSValidation();
        RestAssured.baseURI = "https://bookstore.toolsqa.com";
    }

    @DataProvider(name = "bookData")
    public Object[][] createBookData() {
        return new Object[][]{
                {"9781449331818"},
                {"9781449337711"},
                {"9781449365035"},
                {"9781491904244"}
        };
    }

    @Test(dataProvider = "bookData")
    public void getBookByIsbn(String bookIsbn) {
        Response apiResponse = RestAssured
                .given()
                .queryParam("ISBN", bookIsbn)
                .when()
                .get("/BookStore/v1/Book")
                .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(apiResponse.getStatusCode(), 200);
        Assert.assertEquals(apiResponse.jsonPath().getString("isbn"), bookIsbn);
    }

    @Test
    public void testCreateUser() {
        CreateUserRequest userRequest = CreateUserRequest.builder()
                .userName("TestUser_" + System.currentTimeMillis())
                .password("Tototest1!")
                .build();

        Response apiResponse = RestAssured
                .given()
                .contentType("application/json")
                .body(userRequest)
                .when()
                .post("/Account/v1/User")
                .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(apiResponse.getStatusCode(), 201, "Status code is not 201");
        Assert.assertTrue(apiResponse.getBody().asString().contains("userID"), "ResponseBody does not contain userID");
    }

    @Test
    public void testCreateUserWithInvalidPassword() {
        CreateUserRequest userRequest = CreateUserRequest.builder()
                .userName("test123")
                .password("moli")
                .build();

        Response apiResponse = RestAssured
                .given()
                .contentType("application/json")
                .body(userRequest)
                .when()
                .post("/Account/v1/User")
                .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(apiResponse.getStatusCode(), 400, "Status must be 400");

        String actualMessage = apiResponse.jsonPath().getString("message");
        String expectedMessage = "Passwords must have at least one non alphanumeric character, one digit ('0'-'9'), one uppercase ('A'-'Z'), one lowercase ('a'-'z'), one special character and Password must be eight characters or longer.";

        Assert.assertEquals(actualMessage, expectedMessage, "Error message is incorrect");
    }
}
