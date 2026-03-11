package com.projedata.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class RawMaterialResourceTest {

    private static Long rawMaterialId;

    @Test
    @Order(1)
    void testCreateRawMaterial() {
        rawMaterialId = given()
            .contentType(ContentType.JSON)
            .body("{\"name\": \"Steel\", \"stockQuantity\": 1000.50}")
            .when().post("/api/raw-materials")
            .then()
                .statusCode(201)
                .body("name", equalTo("Steel"))
                .body("stockQuantity", equalTo(1000.50f))
                .extract().jsonPath().getLong("id");
    }

    @Test
    @Order(2)
    void testListRawMaterials() {
        given()
            .when().get("/api/raw-materials")
            .then()
                .statusCode(200)
                .body("$", hasSize(greaterThanOrEqualTo(1)));
    }

    @Test
    @Order(3)
    void testGetRawMaterialById() {
        given()
            .when().get("/api/raw-materials/" + rawMaterialId)
            .then()
                .statusCode(200)
                .body("name", equalTo("Steel"));
    }

    @Test
    @Order(4)
    void testUpdateRawMaterial() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"name\": \"Premium Steel\", \"stockQuantity\": 2000.00}")
            .when().put("/api/raw-materials/" + rawMaterialId)
            .then()
                .statusCode(200)
                .body("name", equalTo("Premium Steel"))
                .body("stockQuantity", equalTo(2000.00f));
    }

    @Test
    @Order(5)
    void testDeleteRawMaterial() {
        given()
            .when().delete("/api/raw-materials/" + rawMaterialId)
            .then()
                .statusCode(204);
    }

    @Test
    @Order(6)
    void testGetNonExistentRawMaterial() {
        given()
            .when().get("/api/raw-materials/999999")
            .then()
                .statusCode(404);
    }
}
