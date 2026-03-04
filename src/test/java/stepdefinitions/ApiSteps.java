package stepdefinitions;

import io.cucumber.java.en.*;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import utils.BaseTest;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.*;
import static org.junit.Assert.*;

public class ApiSteps extends BaseTest {

    Response response;

    String name = "Muhammad Saad";
    String address = "some value";
    String phone = "1234567890";
    String email = "saadamin1@test.com";

    // CASE 1 - Invalid Login

    @When("User sends POST request to Login with invalid credentials")
    public void user_sends_post_request_to_login_with_invalid_credentials() {

        Map<String, String> body = new HashMap<>();
        body.put("email", "admin@gmail.com");
        body.put("password", "123456");

        response = given()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post("/api/v1/auth/login");
    }

    @Then("Response message should be {string}")
    public void validate_error_message(String expectedMessage) {
        System.out.println(response.asPrettyString());
        System.out.println(response.statusCode());

        assertEquals(200, response.statusCode());
        assertEquals(expectedMessage,
                response.jsonPath().getString("message"));
    }

    // CASE 2 - Create Without Auth

    @When("User sends POST request to Create without token")
    public void create_without_auth() {

        Map<String, String> body = new HashMap<>();
        body.put("name", name);
        body.put("address", address);
        body.put("phone", phone);
        body.put("email", email);

        response = given()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post("/api/v1/agencies/add");

        System.out.println("CREATE RESPONSE:");
        System.out.println(response.asPrettyString());
    }

    // CASE 3 - Valid Flow

    @Given("User logs in with valid admin credentials")
    public void valid_login() {

        Map<String, String> body = new HashMap<>();
        body.put("email", "admin@gmail.com");
        body.put("password", "admin@123");

        response = given()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post("/api/v1/auth/login");

        assertEquals(200, response.statusCode());

        token = response.jsonPath()
                .getString("tokens.access.token");

        assertNotNull(token);
    }

    @When("User creates agency with Bearer token")
    public void create_with_token() {



        Map<String, String> body = new HashMap<>();
        body.put("name", name);
        body.put("address", address);
        body.put("phone", phone);
        body.put("email", email);

        response = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post("/api/v1/agencies/add");

        assertEquals(200, response.statusCode());

        agencyId = response.jsonPath().getInt("agency.id");

        assertTrue(agencyId > 0);
        System.out.println("CREATE WITH TOKEN RESPONSE:");
        System.out.println(response.asPrettyString());
        System.out.println("STATUS: " + response.statusCode());
    }

    @And("User fetches agency by stored id")
    public void get_by_id() {

        response = given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/v1/agencies/" + agencyId);

        System.out.println("GET RESPONSE:");
        System.out.println(response.asPrettyString());
        System.out.println("STATUS: " + response.statusCode());
    }

    @Then("Agency details should match the created values")
    public void validate_created_data() {

        assertEquals(agencyId,
                (int) response.jsonPath().getInt("agency.id"));
        Integer id = response.jsonPath().get("agency.id");
        assertNotNull("Agency ID is null in GET response!", id);

        assertEquals(name,
                response.jsonPath().getString("agency.name"));

        assertEquals(address,
                response.jsonPath().getString("agency.address"));

        assertEquals(phone,
                response.jsonPath().getString("agency.phone"));

        assertEquals(email,
                response.jsonPath().getString("agency.email"));
    }
}