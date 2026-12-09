package com.shopzy.admin.controller;

import com.shopzy.admin.dto.AdminDtos.AdminCustomerDto;
import com.shopzy.admin.dto.AdminDtos.AdminReviewDto;
import com.shopzy.admin.dto.AdminRequests.CustomerRolesRequest;
import com.shopzy.admin.dto.AdminRequests.CustomerStatusRequest;
import com.shopzy.admin.dto.AdminRequests.ModerateReviewRequest;
import com.shopzy.admin.service.AdminManagementService;
import com.shopzy.common.dto.ApiResponse;
import com.shopzy.common.dto.PagedResponse;
import com.shopzy.review.entity.ReviewModerationStatus;
import com.shopzy.security.ShopzyUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Customers & Reviews", description = "Customer account management and review moderation")
public class AdminCustomerReviewController {

    private final AdminManagementService managementService;

    public AdminCustomerReviewController(AdminManagementService managementService) {
        this.managementService = managementService;
    }

    @GetMapping("/customers")
    @Operation(summary = "Search and paginate customer accounts")
    public ApiResponse<PagedResponse<AdminCustomerDto>> listCustomers(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return ApiResponse.ok("Customers retrieved", managementService.listCustomers(q, page, size));
    }

    @PatchMapping("/customers/{id}/status")
    @Operation(summary = "Enable, disable, lock, or unlock a customer account")
    public ApiResponse<AdminCustomerDto> updateCustomerStatus(
            @PathVariable Long id,
            @Valid @RequestBody CustomerStatusRequest request,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        return ApiResponse.ok("Customer status updated", managementService.updateCustomerStatus(id, request, principal));
    }

    @PatchMapping("/customers/{id}/roles")
    @Operation(summary = "Update user roles")
    public ApiResponse<AdminCustomerDto> updateCustomerRoles(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRolesRequest request,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        return ApiResponse.ok("Customer roles updated", managementService.updateCustomerRoles(id, request, principal));
    }

    @GetMapping("/reviews")
    @Operation(summary = "List product reviews for moderation")
    public ApiResponse<PagedResponse<AdminReviewDto>> listReviews(
            @RequestParam(required = false) ReviewModerationStatus status,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return ApiResponse.ok("Reviews retrieved", managementService.listReviews(status, q, page, size));
    }

    @PatchMapping("/reviews/{id}/moderate")
    @Operation(summary = "Approve, reject, or hide a product review")
    public ApiResponse<AdminReviewDto> moderateReview(
            @PathVariable Long id,
            @Valid @RequestBody ModerateReviewRequest request,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        return ApiResponse.ok("Review moderated", managementService.moderateReview(id, request, principal));
    }
}
