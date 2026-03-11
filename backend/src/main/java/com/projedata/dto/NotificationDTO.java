package com.projedata.dto;

import java.math.BigDecimal;
import java.util.List;

public class NotificationDTO {
    public static class LowStockResponse {
        public Long rawMaterialId;
        public String rawMaterialName;
        public BigDecimal currentStock;
        public String severity; // CRITICAL, WARNING
        public List<String> affectedProducts;

        public LowStockResponse() {}

        public LowStockResponse(Long rawMaterialId, String rawMaterialName, BigDecimal currentStock, String severity, List<String> affectedProducts) {
            this.rawMaterialId = rawMaterialId;
            this.rawMaterialName = rawMaterialName;
            this.currentStock = currentStock;
            this.severity = severity;
            this.affectedProducts = affectedProducts;
        }
    }
}
