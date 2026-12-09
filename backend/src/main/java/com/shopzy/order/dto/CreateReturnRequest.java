package com.shopzy.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateReturnRequest(
        @NotBlank(message = "Return reason is required")
        @Size(min = 3, max = 120)
        String reason,

        @Size(max = 500)
        String comments
) {
}
