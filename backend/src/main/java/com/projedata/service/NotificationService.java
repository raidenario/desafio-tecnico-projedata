package com.projedata.service;

import com.projedata.dto.NotificationDTO;
import com.projedata.entity.ProductRawMaterial;
import com.projedata.entity.RawMaterial;
import com.projedata.repository.ProductRawMaterialRepository;
import com.projedata.repository.RawMaterialRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class NotificationService {

    @Inject
    RawMaterialRepository rawMaterialRepository;

    @Inject
    ProductRawMaterialRepository productRawMaterialRepository;

    @Transactional
    public List<NotificationDTO.LowStockResponse> getLowStockNotifications() {
        BigDecimal WARNING_THRESHOLD = new BigDecimal("50.0000");
        List<NotificationDTO.LowStockResponse> notifications = new ArrayList<>();

        List<RawMaterial> lowStockMaterials = rawMaterialRepository.find("stockQuantity < ?1", WARNING_THRESHOLD).list();

        for (RawMaterial rm : lowStockMaterials) {
            List<ProductRawMaterial> usages = productRawMaterialRepository.find("rawMaterial.id", rm.getId()).list();
            
            if (!usages.isEmpty()) {
                List<String> affectedProducts = usages.stream()
                        .map(prm -> prm.getProduct().getName())
                        .distinct()
                        .collect(Collectors.toList());

                String severity = rm.getStockQuantity().compareTo(BigDecimal.ZERO) <= 0 ? "CRITICAL" : "WARNING";

                notifications.add(new NotificationDTO.LowStockResponse(
                        rm.getId(),
                        rm.getName(),
                        rm.getStockQuantity(),
                        severity,
                        affectedProducts
                ));
            }
        }

        return notifications;
    }
}
