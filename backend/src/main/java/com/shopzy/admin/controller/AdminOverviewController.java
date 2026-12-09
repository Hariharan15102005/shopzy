package com.shopzy.admin.controller;

import com.shopzy.common.dto.ApiResponse;
import com.shopzy.security.ShopzyUserDetails;
import com.shopzy.user.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "Admin Security Guard", description = "Role-protected admin endpoint (full admin console in Phase 7)")
public class AdminOverviewController {

    public record AdminOverviewDto(
            String adminEmail,
            long registeredUsersCount,
            List<String> authorities,
            String phaseStatus
    ) {
    }

    private final UserRepository userRepository;

    public AdminOverviewController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/overview")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Verify ADMIN role access and view basic account count")
    public ApiResponse<AdminOverviewDto> overview(@AuthenticationPrincipal ShopzyUserDetails principal) {
        List<String> authorities = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .sorted()
                .toList();
        AdminOverviewDto dto = new AdminOverviewDto(
                principal.getEmail(),
                userRepository.count(),
                authorities,
                "Phase 4 RBAC active — Full Admin Dashboard scheduled for Phase 7"
        );
        return ApiResponse.ok("Admin overview retrieved", dto);
    }
}
