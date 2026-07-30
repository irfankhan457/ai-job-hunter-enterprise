package com.aijobhunter.identity.web;

import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import com.aijobhunter.identity.service.AuthService;
import com.aijobhunter.identity.web.dto.AuthResponse;
import com.aijobhunter.identity.web.dto.LoginRequest;
import com.aijobhunter.identity.web.dto.LogoutRequest;
import com.aijobhunter.identity.web.dto.RefreshRequest;
import com.aijobhunter.identity.web.dto.RegisterRequest;
import com.aijobhunter.identity.web.dto.UpdateMeRequest;
import com.aijobhunter.identity.web.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_V1)
@Tag(name = "Authentication", description = "Register, login, refresh, and current user")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirements
    @Operation(summary = "Register organization and owner account")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Tenant and owner created"),
        @ApiResponse(responseCode = "400", description = "Validation failed"),
        @ApiResponse(responseCode = "409", description = "Email or slug already exists")
    })
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/auth/login")
    @SecurityRequirements
    @Operation(summary = "Login with email and password")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Authenticated"),
        @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/auth/refresh")
    @SecurityRequirements
    @Operation(summary = "Rotate refresh token and issue new access token")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Tokens rotated"),
        @ApiResponse(responseCode = "401", description = "Invalid or revoked refresh token")
    })
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request.refreshToken());
    }

    @PostMapping("/auth/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirements
    @Operation(summary = "Revoke refresh token")
    @ApiResponse(responseCode = "204", description = "Refresh token revoked if present")
    public void logout(@RequestBody(required = false) LogoutRequest request) {
        if (request != null) {
            authService.logout(request.refreshToken());
        }
    }

    @GetMapping("/me")
    @Operation(summary = "Current authenticated user")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Current user"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
    })
    public UserResponse me() {
        return authService.me(SecurityUtils.requirePrincipal());
    }

    @PatchMapping("/me")
    @Operation(summary = "Update current user display name")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User updated"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
    })
    public UserResponse updateMe(@Valid @RequestBody UpdateMeRequest request) {
        return authService.updateMe(SecurityUtils.requirePrincipal(), request.fullName());
    }
}
