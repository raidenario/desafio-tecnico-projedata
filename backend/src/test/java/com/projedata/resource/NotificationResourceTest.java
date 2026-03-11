package com.projedata.resource;

import com.projedata.entity.Product;
import com.projedata.entity.ProductRawMaterial;
import com.projedata.entity.RawMaterial;
import com.projedata.repository.ProductRawMaterialRepository;
import com.projedata.repository.ProductRepository;
import com.projedata.repository.RawMaterialRepository;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class NotificationResourceTest {

    @Inject
    RawMaterialRepository rawMaterialRepository;

    @Inject
    ProductRepository productRepository;

    @Inject
    ProductRawMaterialRepository productRawMaterialRepository;

    @BeforeEach
    @Transactional
    void setup() {
        productRawMaterialRepository.deleteAll();
        productRepository.deleteAll();
        rawMaterialRepository.deleteAll();

        RawMaterial rm1 = new RawMaterial("Wood", new BigDecimal("10.0")); // Warning
        RawMaterial rm2 = new RawMaterial("Iron", new BigDecimal("0.0"));  // Critical
        RawMaterial rm3 = new RawMaterial("Steel", new BigDecimal("100.0")); // Safe
        RawMaterial rm4 = new RawMaterial("Plastic", new BigDecimal("5.0")); // Unused Warning

        rawMaterialRepository.persist(rm1, rm2, rm3, rm4);

        Product p1 = new Product("Table", new BigDecimal("100.0"));
        productRepository.persist(p1);

        productRawMaterialRepository.persist(new ProductRawMaterial(p1, rm1, new BigDecimal("2.0")));
        productRawMaterialRepository.persist(new ProductRawMaterial(p1, rm2, new BigDecimal("1.0")));
        productRawMaterialRepository.persist(new ProductRawMaterial(p1, rm3, new BigDecimal("5.0")));
    }

    @Test
    @Order(1)
    void testGetLowStockNotifications() {
        given()
            .when().get("/api/notifications/low-stock")
            .then()
                .statusCode(200)
                .body("size()", equalTo(2))
                .body("rawMaterialName", hasItems("Wood", "Iron"))
                .body("severity", hasItems("WARNING", "CRITICAL"))
                .body("affectedProducts[0]", hasItem("Table"));
    }
}
