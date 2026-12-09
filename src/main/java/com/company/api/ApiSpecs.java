package com.company.api;

import com.company.config.ConfigReader;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

/** reusable RestAssured request / response specifications. */
public final class ApiSpecs {
    private ApiSpecs() {}

    public static RequestSpecification request() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("api.base.uri"))
                .setContentType(ContentType.JSON)
                .setAccept("application/json")
                // Trust any HTTPS certificate - needed behind company proxies (fixes "PKIX path building failed")
                .setRelaxedHTTPSValidation()
                .log(LogDetail.URI)
                .build();
    }

    public static ResponseSpecification ok() {
        return new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectContentType(ContentType.JSON)
                .build();
    }
}
