package com.paygate.merchant.Controller;

import com.paygate.common.ApiResponse;
import com.paygate.merchant.DTO.ApiKeyListResponse;
import com.paygate.merchant.DTO.ApiKeyResponse;
import com.paygate.merchant.Service.ApiKeyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/merchants")
@RequiredArgsConstructor
public class ApiKeyController {

    private final ApiKeyService apiKeyService;

    @PostMapping("/{merchantId}/api-keys")
    public ApiResponse<ApiKeyResponse> generateApiKey(
            @PathVariable UUID merchantId,
            @RequestParam(defaultValue = "TEST") String mode) {

        ApiKeyResponse response =
                apiKeyService.generateApiKey(merchantId, mode.toUpperCase());

        return ApiResponse.success(
                "API key generated successfully",
                response
        );
    }

    @GetMapping("/{merchantId}/api-keys")
    public ApiResponse<List<ApiKeyListResponse>> getApiKeys(
            @PathVariable UUID merchantId) {

        List<ApiKeyListResponse> response =
                apiKeyService.getApiKeys(merchantId);

        return ApiResponse.success(
                "API keys fetched successfully",
                response
        );
    }

    @DeleteMapping("/{merchantId}/api-keys/{apiKeyId}")
    public ApiResponse<String> revokeApiKey(
            @PathVariable UUID merchantId,
            @PathVariable UUID apiKeyId) {

        apiKeyService.revokeApiKey(merchantId, apiKeyId);

        return ApiResponse.success(
                "API key revoked successfully",
                null
        );
    }
}