package com.paygate.merchant.Controller;

import com.paygate.common.ApiResponse;
import com.paygate.merchant.DTO.LoginRequest;
import com.paygate.merchant.DTO.LoginResponse;
import com.paygate.merchant.Service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = authService.login(request);

        return ApiResponse.success(
                "Login successful",
                response
        );
    }
}