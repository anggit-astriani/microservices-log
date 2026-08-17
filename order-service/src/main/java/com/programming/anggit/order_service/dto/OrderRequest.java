package com.programming.anggit.order_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderRequest {

    @NotNull(message = "productId wajib diisi")
    private Long productId;

    @NotNull(message = "quantity wajib diisi")
    @Min(value = 1, message = "quantity minimal 1")
    private Integer quantity;
}
