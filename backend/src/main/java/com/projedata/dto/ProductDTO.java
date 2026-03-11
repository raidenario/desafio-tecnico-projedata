package com.projedata.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public class ProductDTO {



    public static class CreateRequest {
        @NotBlank(message = "Product name is required")
        @Size(max = 255, message = "Product name must not exceed 255 characters")
        public String name;

        @NotNull(message = "Product value is required")
        @Positive(message = "Product value must be positive")
        public BigDecimal value;

        public List<RawMaterialInput> rawMaterials;
    }

    public static class RawMaterialInput {
        public Long rawMaterialId;
        public BigDecimal quantity;
    }

    public static class UpdateRequest {
        @NotBlank(message = "Product name is required")
        @Size(max = 255, message = "Product name must not exceed 255 characters")
        public String name;

        @NotNull(message = "Product value is required")
        @Positive(message = "Product value must be positive")
        public BigDecimal value;
    }



    public static class Response {
        public Long id;
        public String name;
        public BigDecimal value;
        public List<RawMaterialAssociation> rawMaterials;

        public Response() {}

        public Response(Long id, String name, BigDecimal value, List<RawMaterialAssociation> rawMaterials) {
            this.id = id;
            this.name = name;
            this.value = value;
            this.rawMaterials = rawMaterials;
        }
    }

    public static class SimpleResponse {
        public Long id;
        public String name;
        public BigDecimal value;

        public SimpleResponse() {}

        public SimpleResponse(Long id, String name, BigDecimal value) {
            this.id = id;
            this.name = name;
            this.value = value;
        }
    }

    public static class RawMaterialAssociation {
        public Long id;
        public Long rawMaterialId;
        public String rawMaterialName;
        public BigDecimal quantity;

        public RawMaterialAssociation() {}

        public RawMaterialAssociation(Long id, Long rawMaterialId, String rawMaterialName, BigDecimal quantity) {
            this.id = id;
            this.rawMaterialId = rawMaterialId;
            this.rawMaterialName = rawMaterialName;
            this.quantity = quantity;
        }
    }
}
