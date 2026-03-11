package com.projedata.dto;

import java.math.BigDecimal;
import java.util.List;

public class ProductionSuggestionDTO {

    public static class Response {
        public List<ProductionItem> items;
        public BigDecimal totalValue;

        public Response() {}

        public Response(List<ProductionItem> items, BigDecimal totalValue) {
            this.items = items;
            this.totalValue = totalValue;
        }
    }

    public static class ProductionItem {
        public Long productId;
        public String productName;
        public BigDecimal productValue;
        public int quantity;
        public BigDecimal totalValue;
        public List<MaterialUsage> materialsUsed;

        public ProductionItem() {}

        public ProductionItem(Long productId, String productName, BigDecimal productValue,
                              int quantity, BigDecimal totalValue, List<MaterialUsage> materialsUsed) {
            this.productId = productId;
            this.productName = productName;
            this.productValue = productValue;
            this.quantity = quantity;
            this.totalValue = totalValue;
            this.materialsUsed = materialsUsed;
        }
    }

    public static class MaterialUsage {
        public Long rawMaterialId;
        public String rawMaterialName;
        public BigDecimal quantityPerUnit;
        public BigDecimal totalUsed;

        public MaterialUsage() {}

        public MaterialUsage(Long rawMaterialId, String rawMaterialName,
                             BigDecimal quantityPerUnit, BigDecimal totalUsed) {
            this.rawMaterialId = rawMaterialId;
            this.rawMaterialName = rawMaterialName;
            this.quantityPerUnit = quantityPerUnit;
            this.totalUsed = totalUsed;
        }
    }
}
