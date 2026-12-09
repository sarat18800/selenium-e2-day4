package com.company.tests.api;

import com.company.api.ApiSpecs;
import com.company.api.models.Booking;
import com.company.config.ConfigReader;
import com.company.listeners.TestListener;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.notNullValue;

/**
 * RestAssured: given (request) / when (method + endpoint) / then (validate).
 * API under test: https://restful-booker.herokuapp.com
 * Tests run in order using priority; bookingId and token are shared between them.
 */
@Listeners(TestListener.class)
public class BookingApiTest {
    private static int bookingId;
    private static String token;

    @Test(priority = 1, groups = {"api", "smoke"})
    public void healthCheck() {
        given().spec(ApiSpecs.request())
        .when().get("/ping")
        .then().statusCode(201);
    }

    // POST - create. Body is a Java object (POJO) -> Jackson converts it to JSON
    @Test(priority = 2, groups = "api")
    public void createBooking() {
        Booking body = new Booking("Sarat", "QA", 150, "2026-01-10", "2026-01-12");
        bookingId = given().spec(ApiSpecs.request()).body(body)
                .when().post("/booking")
                .then().spec(ApiSpecs.ok())
                    .time(lessThan(10000L))
                    .body("bookingid", greaterThan(0))
                    .body("booking.firstname", equalTo("Sarat"))
                    .body(matchesJsonSchemaInClasspath("schemas/booking-response.json"))
                .extract().path("bookingid");
        System.out.println("Created booking id = " + bookingId);
    }

    // GET - read with a path parameter
    @Test(priority = 3, groups = "api", dependsOnMethods = "createBooking")
    public void getBooking() {
        given().spec(ApiSpecs.request()).pathParam("id", bookingId)
        .when().get("/booking/{id}")
        .then().spec(ApiSpecs.ok())
            .body("firstname", equalTo("Sarat"))
            .body("totalprice", equalTo(150))
            .body("bookingdates.checkin", notNullValue());
    }

    // GET - query parameters
    @Test(priority = 4, groups = "api", dependsOnMethods = "createBooking")
    public void searchByName() {
        Response r = given().spec(ApiSpecs.request())
                .queryParam("firstname", "Sarat")
                .queryParam("lastname", "QA")
                .when().get("/booking");
        Assert.assertEquals(r.statusCode(), 200);
        Assert.assertTrue(r.jsonPath().getList("bookingid").contains(bookingId));
    }

    // POST /auth - get a token (Map body -> JSON)
    @Test(priority = 5, groups = "api")
    public void createToken() {
        token = given().spec(ApiSpecs.request())
                .body(Map.of("username", ConfigReader.get("api.user"),
                             "password", ConfigReader.get("api.password")))
                .when().post("/auth")
                .then().statusCode(200).body("token", notNullValue())
                .extract().path("token");
    }

    // PUT - full update, needs the token as a cookie
    @Test(priority = 6, groups = "api", dependsOnMethods = {"createBooking", "createToken"})
    public void updateBooking() {
        Booking updated = new Booking("Sarat", "Gogada", 300, "2026-01-10", "2026-01-15");
        given().spec(ApiSpecs.request()).cookie("token", token).pathParam("id", bookingId).body(updated)
        .when().put("/booking/{id}")
        .then().spec(ApiSpecs.ok())
            .body("lastname", equalTo("Gogada"))
            .body("totalprice", equalTo(300));
    }

    // DELETE - then verify it is gone (404)
    @Test(priority = 7, groups = "api", dependsOnMethods = "updateBooking")
    public void deleteBooking() {
        given().spec(ApiSpecs.request()).cookie("token", token).pathParam("id", bookingId)
        .when().delete("/booking/{id}")
        .then().statusCode(201);

        given().spec(ApiSpecs.request()).pathParam("id", bookingId)
        .when().get("/booking/{id}")
        .then().statusCode(404);
    }
}
