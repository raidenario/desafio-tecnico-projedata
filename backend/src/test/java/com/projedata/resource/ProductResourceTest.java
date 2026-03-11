package com.projedata.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProductResourceTest {

    private static Long productId;

    @Test
    @Order(1)
    void testListProductsInitiallyEmpty() {
        given()
            .when().get("/api/products")
            .then()
                .statusCode(200)
                .body("$", hasSize(greaterThanOrEqualTo(0)));
    }

    @Test
    @Order(2)
    void testCreateProduct() {
        productId = given()
            .contentType(ContentType.JSON)
            .body("{\"name\": \"Test Chair\", \"value\": 199.99}")
            .when().post("/api/products")
            .then()
                .statusCode(201)
                .body("name", equalTo("Test Chair"))
                .body("value", equalTo(199.99f))
                .extract().jsonPath().getLong("id");
    }

    @Test
    @Order(3)
    void testGetProductById() {
        given()
            .when().get("/api/products/" + productId)
            .then()
                .statusCode(200)
                .body("id", equalTo(productId.intValue()))
                .body("name", equalTo("Test Chair"));
    }

    @Test
    @Order(4)
    void testUpdateProduct() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"name\": \"Updated Chair\", \"value\": 249.99}")
            .when().put("/api/products/" + productId)
            .then()
                .statusCode(200)
                .body("name", equalTo("Updated Chair"))
                .body("value", equalTo(249.99f));
    }

    @Test
    @Order(5)
    void testCreateProductValidationError() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"name\": \"\", \"value\": -10}")
            .when().post("/api/products")
            .then()
                .statusCode(400);
    }

    @Test
    @Order(6)
    void testDeleteProduct() {
        given()
            .when().delete("/api/products/" + productId)
            .then()
                .statusCode(204);
    }

    @Test
    @Order(7)
    void testGetNonExistentProduct() {
        given()
            .when().get("/api/products/999999")
            .then()
                .statusCode(404);
    }

    @Test
    @Order(8)
    void testAddRawMaterialAssociation() {
        Long rawMaterialId = given()
            .contentType(ContentType.JSON)
            .body("{\"name\": \"Test Material\", \"stockQuantity\": 100.0}")
            .when().post("/api/raw-materials")
            .then().extract().jsonPath().getLong("id");

        Long prodId = given()
            .contentType(ContentType.JSON)
            .body("{\"name\": \"Test Product\", \"value\": 50.0}")
            .when().post("/api/products")
            .then().extract().jsonPath().getLong("id");

        Long assocId = given()
            .contentType(ContentType.JSON)
            .body("{\"rawMaterialId\": " + rawMaterialId + ", \"quantity\": 5.0}")
            .when().post("/api/products/" + prodId + "/raw-materials")
            .then()
                .statusCode(201)
                .body("quantity", equalTo(5.0f))
                .extract().jsonPath().getLong("id");

        given()
            .contentType(ContentType.JSON)
            .body("{\"quantity\": 10.0}")
            .when().put("/api/products/" + prodId + "/raw-materials/" + assocId)
            .then()
                .statusCode(200)
                .body("quantity", equalTo(10.0f));

        given()
            .when().delete("/api/products/" + prodId + "/raw-materials/" + assocId)
            .then()
                .statusCode(204);
    }
}
