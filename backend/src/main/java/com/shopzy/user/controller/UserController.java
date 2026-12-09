package com.shopzy.user.controller;

import com.shopzy.common.dto.ApiResponse;
import com.shopzy.security.ShopzyUserDetails;
import com.shopzy.user.dto.ChangePasswordRequest;
import com.shopzy.user.dto.UpdateProfileRequest;
import com.shopzy.user.dto.UserProfileDto;
import com.shopzy.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Customer Account", description = "Authenticated customer profile and password management")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasAuthority('PROFILE_READ')")
    @Operation(summary = "Get authenticated user profile")
    public ApiResponse<UserProfileDto> getMyProfile(@AuthenticationPrincipal ShopzyUserDetails principal) {
        return ApiResponse.ok("Profile retrieved", userService.getProfile(principal.getUserId()));
    }

    @PutMapping("/me")
    @PreAuthorize("hasAuthority('PROFILE_WRITE')")
    @Operation(summary = "Update authenticated user personal information")
    public ApiResponse<UserProfileDto> updateMyProfile(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        return ApiResponse.ok("Profile updated successfully", userService.updateProfile(principal.getUserId(), request));
    }

    @PutMapping("/me/password")
    @PreAuthorize("hasAuthority('PROFILE_WRITE')")
    @Operation(summary = "Change authenticated user password and revoke active refresh sessions")
    public ApiResponse<Void> changeMyPassword(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        userService.changePassword(principal.getUserId(), request);
        return ApiResponse.ok("Password updated successfully. Active sessions have been revoked.", null);
    }
}
