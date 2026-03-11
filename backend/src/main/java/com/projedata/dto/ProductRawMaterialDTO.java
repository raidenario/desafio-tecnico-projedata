package com.projedata.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public class ProductRawMaterialDTO {

   
    public static class AddRequest {
        @NotNull(message = "Raw material ID is required")
        public Long rawMaterialId;

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be positive")
        public BigDecimal quantity;
    }

    public static class UpdateRequest {
        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be positive")
        public BigDecimal quantity;
    }

    public static class Response {
        public Long id;
        public Long productId;
        public String productName;
        public Long rawMaterialId;
        public String rawMaterialName;
        public BigDecimal quantity;

        public Response() {}

        public Response(Long id, Long productId, String productName,
                        Long rawMaterialId, String rawMaterialName, BigDecimal quantity) {
            this.id = id;
            this.productId = productId;
            this.productName = productName;
            this.rawMaterialId = rawMaterialId;
            this.rawMaterialName = rawMaterialName;
            this.quantity = quantity;
        }
    }
}
