package com.projedata.service;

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

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class RawMaterialServiceTest {

    @Inject
    RawMaterialService rawMaterialService;

    @Inject
    RawMaterialRepository rawMaterialRepository;

    @Inject
    ProductRepository productRepository;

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
    void testCascadeDeletion() {
        RawMaterial rm = new RawMaterial("Wood", new BigDecimal("100.0"));
        rawMaterialRepository.persist(rm);

        Product p = new Product("Desk", new BigDecimal("200.0"));
        productRepository.persist(p);

        ProductRawMaterial prm = new ProductRawMaterial(p, rm, new BigDecimal("5.0"));
        productRawMaterialRepository.persist(prm);

        productRepository.flush();
        productRepository.getEntityManager().clear();

        assertEquals(1, rawMaterialRepository.count());
        assertEquals(1, productRawMaterialRepository.count());

        rawMaterialService.delete(rm.getId());

        productRepository.flush();
        productRepository.getEntityManager().clear();

        assertEquals(0, rawMaterialRepository.count());
        assertEquals(0, productRawMaterialRepository.count());
        assertEquals(1, productRepository.count()); // Product should survive
    }
}
