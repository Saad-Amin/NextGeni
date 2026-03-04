package utils;

import io.restassured.RestAssured;

public class BaseTest {

    public static final String BASE_URL =
            "https://automation-backend-ec08fe65847a.herokuapp.com";

    public static String token;
    public static int agencyId;

    static {
        RestAssured.baseURI = BASE_URL;
    }
}