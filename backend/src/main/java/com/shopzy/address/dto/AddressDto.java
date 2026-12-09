package com.shopzy.address.dto;

import java.time.Instant;

public record AddressDto(
        Long id,
        String fullName,
        String phone,
        String addressLine1,
        String addressLine2,
        String landmark,
        String city,
        String state,
        String postalCode,
        String country,
        String addressType,
        boolean isDefault,
        Instant updatedAt
) {
}
