package com.shopzy.address.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressRequest(
        @NotBlank(message = "Recipient full name is required")
        @Size(min = 2, max = 120)
        String fullName,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[6-9][0-9]{9}$", message = "Enter a valid 10-digit Indian mobile number")
        String phone,

        @NotBlank(message = "Address line 1 is required")
        @Size(min = 5, max = 255)
        String addressLine1,

        @Size(max = 255)
        String addressLine2,

        @Size(max = 150)
        String landmark,

        @NotBlank(message = "City is required")
        @Size(min = 2, max = 100)
        String city,

        @NotBlank(message = "State is required")
        @Size(min = 2, max = 100)
        String state,

        @NotBlank(message = "PIN code is required")
        @Pattern(regexp = "^[1-9][0-9]{5}$", message = "Enter a valid 6-digit Indian PIN code")
        String postalCode,

        @Pattern(regexp = "^(HOME|WORK|OTHER)$", message = "Address type must be HOME, WORK, or OTHER")
        String addressType,

        Boolean isDefault
) {
}
