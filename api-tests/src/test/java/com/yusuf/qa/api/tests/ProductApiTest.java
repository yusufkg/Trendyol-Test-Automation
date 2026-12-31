package com.yusuf.qa.api.tests;

import com.yusuf.qa.api.fixture.LocalApiServer;
import com.yusuf.qa.api.data.InvalidProductData;
import com.yusuf.qa.api.data.UnsupportedMethodData;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.http.Method;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.notNullValue;
import static org.testng.Assert.assertEquals;

public class ProductApiTest {
    private LocalApiServer server;
    private RequestSpecification request;

    @Test(groups = "regression", description = "API-008 - Unsupported methods return 405 and Allow without changing state",
            dataProvider = "unsupportedMethods", dataProviderClass = UnsupportedMethodData.class)
    public void rejectUnsupportedMethod(Method method, String path, Set<String> allowedMethods) {
        Object productsBefore = given().spec(request)
                .when().get("/products")
                .then().statusCode(200)
                .extract().jsonPath().getMap("$");

        String validProduct = """
                {"name":"Klavye","price":899.50}
                """;
        RequestSpecification unsupportedRequest = given().spec(request);
        if (method != Method.DELETE) {
            unsupportedRequest.contentType(ContentType.JSON).body(validProduct);
        }

        String allow = unsupportedRequest
                .when().request(method, path)
                .then().log().ifValidationFails()
                .statusCode(405).contentType(ContentType.JSON)
                .header("Allow", notNullValue())
                .body("$", equalTo(Map.of("error", "METHOD_NOT_ALLOWED")))
                .extract().header("Allow");

        assertEquals(Set.of(allow.split("\\s*,\\s*")), allowedMethods,
                "Allow must advertise only supported methods for " + path);

        given().spec(request)
                .when().get("/products")
                .then().log().ifValidationFails()
                .statusCode(200).body("$", equalTo(productsBefore));

        // Rejected requests must not consume a product ID.
        given().spec(request).contentType(ContentType.JSON).body(validProduct)
                .when().post("/products")
                .then().statusCode(201)
                .body("id", equalTo(2));
    }

    @Test(groups = "regression", description = "API-009 - Location resolves to the created product and deleted IDs are not reused")
    public void verifyCreatedProductLocationAndIdentity() {
        String firstLocation = given().spec(request).contentType(ContentType.JSON)
                .body("""
                        {"name":"Klavye","price":899.50}
                        """)
                .when().post("/products")
                .then().log().ifValidationFails()
                .statusCode(201).contentType(ContentType.JSON)
                .header("Location", equalTo("/products/2"))
                .body("id", equalTo(2))
                .extract().header("Location");

        given().spec(request)
                .when().get(firstLocation)
                .then().statusCode(200).contentType(ContentType.JSON)
                .body("id", equalTo(2))
                .body("name", equalTo("Klavye"))
                .body("price", equalTo(899.50f));

        given().spec(request)
                .when().delete(firstLocation)
                .then().statusCode(200).body("id", equalTo(2));

        given().spec(request)
                .when().get(firstLocation)
                .then().statusCode(404).contentType(ContentType.JSON)
                .body("$", equalTo(Map.of("error", "NOT_FOUND")));

        String secondLocation = given().spec(request).contentType(ContentType.JSON)
                .body("""
                        {"name":"Kulaklık","price":649.90}
                        """)
                .when().post("/products")
                .then().log().ifValidationFails()
                .statusCode(201).contentType(ContentType.JSON)
                .header("Location", equalTo("/products/3"))
                .body("id", equalTo(3))
                .extract().header("Location");

        given().spec(request)
                .when().get(secondLocation)
                .then().statusCode(200).contentType(ContentType.JSON)
                .body("id", equalTo(3))
                .body("name", equalTo("Kulaklık"))
                .body("price", equalTo(649.90f));

        given().spec(request)
                .when().get(firstLocation)
                .then().statusCode(404)
                .body("$", equalTo(Map.of("error", "NOT_FOUND")));

        given().spec(request)
                .when().get("/products")
                .then().log().ifValidationFails()
                .statusCode(200).contentType(ContentType.JSON)
                .body("total", equalTo(2))
                .body("products", hasSize(2))
                .body("products.find { it.id == 1 }.name", equalTo("Kablosuz Mouse"))
                .body("products.find { it.id == 1 }.price", equalTo(499.90f))
                .body("products.find { it.id == 3 }.name", equalTo("Kulaklık"))
                .body("products.find { it.id == 3 }.price", equalTo(649.90f));
    }

    @Test(groups = "regression", description = "API-007 - Update product and preserve state after rejected updates")
    public void updateProduct() {
        String updatedProduct = """
                {"name":"Güncellenmiş Mouse","price":599.90}
                """;

        given().spec(request).contentType(ContentType.JSON).body(updatedProduct)
                .when().put("/products/1")
                .then().log().ifValidationFails()
                .statusCode(200).contentType(ContentType.JSON)
                .body("id", equalTo(1))
                .body("name", equalTo("Güncellenmiş Mouse"))
                .body("price", equalTo(599.90f));

        given().spec(request)
                .when().get("/products/1")
                .then().statusCode(200)
                .body("id", equalTo(1))
                .body("name", equalTo("Güncellenmiş Mouse"))
                .body("price", equalTo(599.90f));

        Object productsAfterUpdate = given().spec(request)
                .when().get("/products")
                .then().statusCode(200)
                .body("total", equalTo(1))
                .body("products", hasSize(1))
                .body("products[0].name", equalTo("Güncellenmiş Mouse"))
                .body("products[0].price", equalTo(599.90f))
                .extract().jsonPath().getMap("$");

        given().spec(request).contentType(ContentType.JSON)
                .body("""
                        {"name":"Geçersiz Mouse","price":-1}
                        """)
                .when().put("/products/1")
                .then().statusCode(400).contentType(ContentType.JSON)
                .body("$", equalTo(Map.of("error", "INVALID_PRODUCT")));

        given().spec(request).contentType(ContentType.JSON).body(updatedProduct)
                .when().put("/products/999")
                .then().statusCode(404).contentType(ContentType.JSON)
                .body("$", equalTo(Map.of("error", "NOT_FOUND")));

        given().spec(request)
                .when().get("/products")
                .then().log().ifValidationFails()
                .statusCode(200).body("$", equalTo(productsAfterUpdate));

        given().spec(request).contentType(ContentType.JSON).body(updatedProduct)
                .when().post("/products")
                .then().statusCode(201).body("id", equalTo(2));
    }

    @Test(groups = "regression", description = "API-006 - Delete product and preserve other records on retry")
    public void deleteProduct() {
        int survivorId = given().spec(request).contentType(ContentType.JSON)
                .body("""
                        {"name":"Klavye","price":899.50}
                        """)
                .when().post("/products")
                .then().statusCode(201).extract().path("id");

        given().spec(request).pathParam("id", 1)
                .when().delete("/products/{id}")
                .then().log().ifValidationFails()
                .statusCode(200).contentType(ContentType.JSON)
                .body("id", equalTo(1))
                .body("name", equalTo("Kablosuz Mouse"))
                .body("price", equalTo(499.90f));

        given().spec(request).pathParam("id", 1)
                .when().get("/products/{id}")
                .then().statusCode(404)
                .body("$", equalTo(Map.of("error", "NOT_FOUND")));

        Object remainingProducts = given().spec(request)
                .when().get("/products")
                .then().statusCode(200)
                .body("total", equalTo(1))
                .body("products", hasSize(1))
                .body("products[0].id", equalTo(survivorId))
                .extract().jsonPath().getMap("$");

        given().spec(request).pathParam("id", 1)
                .when().delete("/products/{id}")
                .then().statusCode(404).contentType(ContentType.JSON)
                .body("$", equalTo(Map.of("error", "NOT_FOUND")));

        given().spec(request)
                .when().get("/products")
                .then().log().ifValidationFails()
                .statusCode(200).body("$", equalTo(remainingProducts));
    }

    @BeforeMethod(alwaysRun = true)
    public void startApi() throws IOException {
        server = new LocalApiServer();
        request = new RequestSpecBuilder()
                .setBaseUri("http://127.0.0.1")
                .setPort(server.port())
                .setAccept(ContentType.JSON)
                .build();
    }

    @AfterMethod(alwaysRun = true)
    public void stopApi() {
        if (server != null) {
            server.close();
        }
    }

    @Test(groups = "regression", description = "API-005 - Unknown product returns a JSON not-found response")
    public void getUnknownProduct() {
        given().spec(request).pathParam("id", 999)
                .when().get("/products/{id}")
                .then().log().ifValidationFails()
                .statusCode(404)
                .contentType(ContentType.JSON)
                .body("$", equalTo(Map.of("error", "NOT_FOUND")));

        given().spec(request).pathParam("id", 1)
                .when().get("/products/{id}")
                .then().log().ifValidationFails()
                .statusCode(200)
                .body("id", equalTo(1));
    }

    @Test(groups = "regression", description = "API-004 - Invalid product is rejected without changing stored products",
            dataProvider = "invalidProducts", dataProviderClass = InvalidProductData.class)
    public void rejectInvalidProduct(String caseName, String body) {
        Object productsBefore = given().spec(request)
                .when().get("/products")
                .then().statusCode(200)
                .extract().jsonPath().getMap("$");

        given().spec(request)
                .contentType(ContentType.JSON)
                .body(body)
                .when().post("/products")
                .then().log().ifValidationFails()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body("error", equalTo("INVALID_PRODUCT"));

        given().spec(request)
                .when().get("/products")
                .then().log().ifValidationFails()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", equalTo(productsBefore));

        given().spec(request).pathParam("id", 2)
                .when().get("/products/{id}")
                .then().log().ifValidationFails()
                .statusCode(404)
                .body("error", equalTo("NOT_FOUND"));
    }

    @Test(groups = {"smoke", "regression"}, description = "API-003 - POST product persists it for subsequent GET requests")
    public void createProduct() {
        int id = given().spec(request)
                .contentType(ContentType.JSON)
                .body("""
                        {"name":"Türkçe Klavye","price":899.50}
                        """)
                .when().post("/products")
                .then().log().ifValidationFails()
                .statusCode(201)
                .contentType(ContentType.JSON)
                .body("id", greaterThan(1))
                .body("name", equalTo("Türkçe Klavye"))
                .body("price", equalTo(899.50f))
                .extract().path("id");

        given().spec(request).pathParam("id", id)
                .when().get("/products/{id}")
                .then().log().ifValidationFails()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", equalTo(id))
                .body("name", equalTo("Türkçe Klavye"))
                .body("price", equalTo(899.50f));

        given().spec(request)
                .when().get("/products")
                .then().log().ifValidationFails()
                .statusCode(200)
                .body("total", equalTo(2))
                .body("products", hasSize(2))
                .body("products.find { it.id == " + id + " }.name", equalTo("Türkçe Klavye"));
    }

    @Test(groups = {"smoke", "regression"}, description = "API-002 - GET product by ID returns the expected product")
    public void getProductById() {
        given().spec(request)
                .pathParam("id", 1)
                .when().get("/products/{id}")
                .then().log().ifValidationFails()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", equalTo(1))
                .body("name", equalTo("Kablosuz Mouse"))
                .body("price", equalTo(499.90f));
    }

    @Test(groups = {"smoke", "regression"}, description = "API-001 - GET products returns the expected product list")
    public void listProducts() {
        given().spec(request)
                .when().get("/products")
                .then().log().ifValidationFails()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("total", equalTo(1))
                .body("products", hasSize(1))
                .body("products[0].id", equalTo(1))
                .body("products[0].name", equalTo("Kablosuz Mouse"))
                .body("products[0].price", equalTo(499.90f));
    }
}
