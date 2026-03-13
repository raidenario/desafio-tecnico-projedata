package com.projedata.service;

import com.projedata.dto.ProductionSuggestionDTO;
import com.projedata.entity.Product;
import com.projedata.entity.ProductRawMaterial;
import com.projedata.entity.RawMaterial;
import com.projedata.repository.ProductRepository;
import com.projedata.repository.RawMaterialRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
public class ProductionService {

    @Inject
    ProductRepository productRepository;

    @Inject
    RawMaterialRepository rawMaterialRepository;

    @Transactional
    public ProductionSuggestionDTO.Response calculateProductionSuggestions() {

        List<Product> products = productRepository.findAllOrderByValueDesc();


        Map<Long, BigDecimal> availableStock = new HashMap<>();
        for (RawMaterial rm : rawMaterialRepository.listAll()) {
            availableStock.put(rm.getId(), rm.getStockQuantity());
        }


        Map<Long, String> rawMaterialNames = new HashMap<>();
        for (RawMaterial rm : rawMaterialRepository.listAll()) {
            rawMaterialNames.put(rm.getId(), rm.getName());
        }

        List<ProductionSuggestionDTO.ProductionItem> suggestions = new ArrayList<>();
        BigDecimal grandTotal = BigDecimal.ZERO;

        for (Product product : products) {
            List<ProductRawMaterial> requirements = product.getRawMaterials();


            if (requirements.isEmpty()) {
                continue;
            }


            int maxQuantity = calculateMaxQuantity(requirements, availableStock);

            if (maxQuantity > 0) {

                List<ProductionSuggestionDTO.MaterialUsage> materialsUsed = new ArrayList<>();

                for (ProductRawMaterial prm : requirements) {
                    BigDecimal totalUsed = prm.getQuantity().multiply(BigDecimal.valueOf(maxQuantity));


                    BigDecimal currentStock = availableStock.get(prm.getRawMaterial().getId());
                    availableStock.put(prm.getRawMaterial().getId(), currentStock.subtract(totalUsed));

                    materialsUsed.add(new ProductionSuggestionDTO.MaterialUsage(
                            prm.getRawMaterial().getId(),
                            prm.getRawMaterial().getName(),
                            prm.getQuantity(),
                            totalUsed));
                }

                BigDecimal totalValue = product.getValue().multiply(BigDecimal.valueOf(maxQuantity));
                grandTotal = grandTotal.add(totalValue);

                suggestions.add(new ProductionSuggestionDTO.ProductionItem(
                        product.getId(),
                        product.getName(),
                        product.getValue(),
                        maxQuantity,
                        totalValue,
                        materialsUsed));
            }
        }

        return new ProductionSuggestionDTO.Response(suggestions, grandTotal);
    }


    private int calculateMaxQuantity(List<ProductRawMaterial> requirements, Map<Long, BigDecimal> availableStock) {
        int maxQuantity = Integer.MAX_VALUE;

        for (ProductRawMaterial prm : requirements) {
            BigDecimal available = availableStock.getOrDefault(prm.getRawMaterial().getId(), BigDecimal.ZERO);
            BigDecimal required = prm.getQuantity();

            if (required.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            int possibleUnits = available.divide(required, 0, RoundingMode.FLOOR).intValue();
            maxQuantity = Math.min(maxQuantity, possibleUnits);
        }

        return maxQuantity == Integer.MAX_VALUE ? 0 : maxQuantity;
    }
}
