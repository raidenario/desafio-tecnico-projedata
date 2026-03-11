package com.projedata.service;

import com.projedata.dto.ProductionSuggestionDTO;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProductionServiceTest {

    @Inject
    ProductionService productionService;

    @Inject
    ProductRepository productRepository;

    @Inject
    RawMaterialRepository rawMaterialRepository;

    @Inject
    ProductRawMaterialRepository productRawMaterialRepository;

    @BeforeEach
    @Transactional
    void cleanUp() {
        productRawMaterialRepository.deleteAll();
        productRepository.deleteAll();
        rawMaterialRepository.deleteAll();
    }

    @Test
    @Order(1)
    @Transactional
    void testNoProductsShouldReturnEmptySuggestion() {
        ProductionSuggestionDTO.Response response = productionService.calculateProductionSuggestions();

        assertNotNull(response);
        assertTrue(response.items.isEmpty());
        assertEquals(BigDecimal.ZERO, response.totalValue);
    }

    @Test
    @Order(2)
    @Transactional
    void testProductWithNoRawMaterialsShouldBeSkipped() {
        Product product = new Product("Chair", new BigDecimal("100.00"));
        productRepository.persist(product);

        ProductionSuggestionDTO.Response response = productionService.calculateProductionSuggestions();

        assertTrue(response.items.isEmpty());
    }

    @Test
    @Order(3)
    @Transactional
    void testSingleProductWithSufficientStock() {
        // Raw materials
        RawMaterial wood = new RawMaterial("Wood", new BigDecimal("50.0000"));
        RawMaterial nails = new RawMaterial("Nails", new BigDecimal("200.0000"));
        rawMaterialRepository.persist(wood);
        rawMaterialRepository.persist(nails);

        // Product: Chair requires 5 wood + 20 nails
        Product chair = new Product("Chair", new BigDecimal("150.00"));
        productRepository.persist(chair);
        chair.addRawMaterial(new ProductRawMaterial(chair, wood, new BigDecimal("5.0000")));
        chair.addRawMaterial(new ProductRawMaterial(chair, nails, new BigDecimal("20.0000")));

        ProductionSuggestionDTO.Response response = productionService.calculateProductionSuggestions();

        assertEquals(1, response.items.size());
        // max = min(50/5, 200/20) = min(10, 10) = 10
        assertEquals(10, response.items.get(0).quantity);
        assertEquals(0, new BigDecimal("1500.00").compareTo(response.totalValue));
    }

    @Test
    @Order(4)
    @Transactional
    void testHigherValueProductIsPrioritized() {
        // Shared raw material
        RawMaterial steel = new RawMaterial("Steel", new BigDecimal("100.0000"));
        rawMaterialRepository.persist(steel);

        // Low-value product: Widget ($10, needs 10 steel)
        Product widget = new Product("Widget", new BigDecimal("10.00"));
        productRepository.persist(widget);
        widget.addRawMaterial(new ProductRawMaterial(widget, steel, new BigDecimal("10.0000")));

        // High-value product: Gadget ($50, needs 20 steel)
        Product gadget = new Product("Gadget", new BigDecimal("50.00"));
        productRepository.persist(gadget);
        gadget.addRawMaterial(new ProductRawMaterial(gadget, steel, new BigDecimal("20.0000")));

        ProductionSuggestionDTO.Response response = productionService.calculateProductionSuggestions();

        // Gadget should come first (higher value) and use all 100 steel
        // Gadgets: floor(100/20) = 5 → uses all 100 steel
        // Widget: floor(0/10) = 0 → not added (quantity > 0 required)
        assertEquals(1, response.items.size());
        assertEquals("Gadget", response.items.get(0).productName);
        assertEquals(5, response.items.get(0).quantity);
        assertEquals(0, new BigDecimal("250.00").compareTo(response.totalValue));
    }

    @Test
    @Order(5)
    @Transactional
    void testMultipleProductsWithSharedRawMaterials() {
        // Raw materials
        RawMaterial steel = new RawMaterial("Steel", new BigDecimal("100.0000"));
        RawMaterial plastic = new RawMaterial("Plastic", new BigDecimal("200.0000"));
        rawMaterialRepository.persist(steel);
        rawMaterialRepository.persist(plastic);

        // Premium Product ($200, needs 30 steel + 10 plastic)
        Product premium = new Product("Premium Tool", new BigDecimal("200.00"));
        productRepository.persist(premium);
        premium.addRawMaterial(new ProductRawMaterial(premium, steel, new BigDecimal("30.0000")));
        premium.addRawMaterial(new ProductRawMaterial(premium, plastic, new BigDecimal("10.0000")));

        // Basic Product ($50, needs 10 steel + 20 plastic)
        Product basic = new Product("Basic Tool", new BigDecimal("50.00"));
        productRepository.persist(basic);
        basic.addRawMaterial(new ProductRawMaterial(basic, steel, new BigDecimal("10.0000")));
        basic.addRawMaterial(new ProductRawMaterial(basic, plastic, new BigDecimal("20.0000")));

        ProductionSuggestionDTO.Response response = productionService.calculateProductionSuggestions();

        // Premium first: min(100/30, 200/10) = min(3, 20) = 3
        // After: steel=10, plastic=170
        // Basic: min(10/10, 170/20) = min(1, 8) = 1
        // After: steel=0, plastic=150

        assertFalse(response.items.isEmpty());
        assertEquals("Premium Tool", response.items.get(0).productName);
        assertEquals(3, response.items.get(0).quantity);

        if (response.items.size() > 1) {
            assertEquals("Basic Tool", response.items.get(1).productName);
            assertEquals(1, response.items.get(1).quantity);
        }
    }

    @Test
    @Order(6)
    @Transactional
    void testZeroStockShouldProduceNothing() {
        RawMaterial empty = new RawMaterial("Empty Material", BigDecimal.ZERO);
        rawMaterialRepository.persist(empty);

        Product product = new Product("Can't Make This", new BigDecimal("500.00"));
        productRepository.persist(product);
        product.addRawMaterial(new ProductRawMaterial(product, empty, new BigDecimal("1.0000")));

        ProductionSuggestionDTO.Response response = productionService.calculateProductionSuggestions();

        assertTrue(response.items.isEmpty());
        assertEquals(BigDecimal.ZERO, response.totalValue);
    }
}
