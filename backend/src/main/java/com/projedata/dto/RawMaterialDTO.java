package com.projedata.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class RawMaterialDTO {

    public static class CreateRequest {
        @NotBlank(message = "Raw material name is required")
        @Size(max = 255, message = "Raw material name must not exceed 255 characters")
        public String name;

        @NotNull(message = "Stock quantity is required")
        @PositiveOrZero(message = "Stock quantity cannot be negative")
        public BigDecimal stockQuantity;
    }

    public static class UpdateRequest {
        @NotBlank(message = "Raw material name is required")
        @Size(max = 255, message = "Raw material name must not exceed 255 characters")
        public String name;

        @NotNull(message = "Stock quantity is required")
        @PositiveOrZero(message = "Stock quantity cannot be negative    ")
        public BigDecimal stockQuantity;
    }

    public static class Response {
        public Long id;
        public String name;
        public BigDecimal stockQuantity;

        public Response() {}

        public Response(Long id, String name, BigDecimal stockQuantity) {
            this.id = id;
            this.name = name;
            this.stockQuantity = stockQuantity;
        }
    }
}
