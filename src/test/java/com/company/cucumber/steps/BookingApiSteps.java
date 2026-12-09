package com.company.cucumber.steps;

import com.company.api.ApiSpecs;
import com.company.api.models.Booking;
import com.company.cucumber.context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.testng.Assert;

import static io.restassured.RestAssured.given;

/** API steps with RestAssured inside Cucumber. */
public class BookingApiSteps {
    private final TestContext ctx;

    public BookingApiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Given("a booking is created for {string} with total price {int}")
    public void createBooking(String firstName, int price) {
        Booking body = new Booking(firstName, "Tester", price, "2026-02-01", "2026-02-05");
        int id = given().spec(ApiSpecs.request()).body(body)
                .when().post("/booking")
                .then().statusCode(200)
                .extract().path("bookingid");
        ctx.put("bookingId", id);
    }

    @When("the booking is fetched by id")
    public void fetchBooking() {
        Response r = given().spec(ApiSpecs.request()).pathParam("id", ctx.<Integer>get("bookingId"))
                .when().get("/booking/{id}");
        ctx.put("response", r);
    }

    @When("booking id {int} is fetched")
    public void fetchById(int id) {
        Response r = given().spec(ApiSpecs.request()).pathParam("id", id)
                .when().get("/booking/{id}");
        ctx.put("response", r);
    }

    @Then("the response status should be {int}")
    public void status(int code) {
        Assert.assertEquals(ctx.<Response>get("response").statusCode(), code);
    }

    @Then("the booking first name should be {string} and total price {int}")
    public void verifyBooking(String firstName, int price) {
        Response r = ctx.get("response");
        Assert.assertEquals(r.jsonPath().getString("firstname"), firstName);
        Assert.assertEquals(r.jsonPath().getInt("totalprice"), price);
    }
}
