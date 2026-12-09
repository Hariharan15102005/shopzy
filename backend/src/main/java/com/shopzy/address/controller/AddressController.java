package com.shopzy.address.controller;

import com.shopzy.address.dto.AddressDto;
import com.shopzy.address.dto.AddressRequest;
import com.shopzy.address.service.AddressService;
import com.shopzy.common.dto.ApiResponse;
import com.shopzy.security.ShopzyUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/addresses")
@Tag(name = "Customer Addresses", description = "Customer-owned delivery address book management")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PROFILE_READ')")
    @Operation(summary = "List authenticated customer delivery addresses")
    public ApiResponse<List<AddressDto>> listAddresses(@AuthenticationPrincipal ShopzyUserDetails principal) {
        return ApiResponse.ok("Addresses retrieved", addressService.listAddresses(principal.getUserId()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PROFILE_WRITE')")
    @Operation(summary = "Create a new delivery address")
    public ResponseEntity<ApiResponse<AddressDto>> createAddress(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @Valid @RequestBody AddressRequest request
    ) {
        AddressDto created = addressService.createAddress(principal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Address saved successfully", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PROFILE_WRITE')")
    @Operation(summary = "Update an existing customer-owned delivery address")
    public ApiResponse<AddressDto> updateAddress(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @PathVariable Long id,
            @Valid @RequestBody AddressRequest request
    ) {
        return ApiResponse.ok("Address updated successfully", addressService.updateAddress(principal.getUserId(), id, request));
    }

    @PatchMapping("/{id}/default")
    @PreAuthorize("hasAuthority('PROFILE_WRITE')")
    @Operation(summary = "Set a customer-owned address as the default delivery address")
    public ApiResponse<AddressDto> setDefaultAddress(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @PathVariable Long id
    ) {
        return ApiResponse.ok("Default address updated", addressService.setDefaultAddress(principal.getUserId(), id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PROFILE_WRITE')")
    @Operation(summary = "Delete a customer-owned delivery address")
    public ApiResponse<Void> deleteAddress(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @PathVariable Long id
    ) {
        addressService.deleteAddress(principal.getUserId(), id);
        return ApiResponse.ok("Address deleted successfully", null);
    }
}
