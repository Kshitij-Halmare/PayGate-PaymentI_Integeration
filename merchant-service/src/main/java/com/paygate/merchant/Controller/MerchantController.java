package com.paygate.merchant.Controller;

import com.paygate.common.ApiResponse;
import com.paygate.merchant.DTO.MerchantRequest;
import com.paygate.merchant.DTO.MerchantResponse;
import com.paygate.merchant.DTO.MerchantUpdateRequest;
import com.paygate.merchant.DTO.WebhookConfigResponse;
import com.paygate.merchant.Entity.Merchant;
import com.paygate.merchant.Service.MerchantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/merchants")
@RequiredArgsConstructor
public class MerchantController {
    private final MerchantService merchantService;
    @PostMapping("/register")
    public ApiResponse<String> registerMerchant(@RequestBody MerchantRequest request) {
        merchantService.registerMerchant(request);
        return ApiResponse.success("Merchant Registered Successfully",null);
    }
    @GetMapping("/{id}")
    public ApiResponse<MerchantResponse> getMerchantById(
            @PathVariable UUID id) {

        MerchantResponse response = merchantService.getMerchantById(id);

        return ApiResponse.success("Merchant fetched successfully", response);
    }
    @GetMapping
    public ApiResponse<Page<MerchantResponse>> getAllMerchants(
            @PageableDefault(size = 10, sort = "createdAt",
                    direction = Sort.Direction.DESC) Pageable pageable) {

        Page<MerchantResponse> merchants =
                merchantService.getAllMerchants(pageable);

        return ApiResponse.success("Merchants fetched successfully", merchants);
    }
    @PutMapping("/{id}")
    public ApiResponse<MerchantResponse> updateMerchant(
            @PathVariable UUID id,
            @Valid @RequestBody MerchantUpdateRequest request) {

        MerchantResponse response =
                merchantService.updateMerchant(id, request);

        return ApiResponse.success("Merchant updated successfully", response);
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<MerchantResponse> updateMerchantStatus(
            @PathVariable UUID id,
            @RequestParam String status) {

        MerchantResponse response =
                merchantService.updateMerchantStatus(id, status);

        return ApiResponse.success("Merchant status updated successfully", response);
    }

    @PutMapping("/{merchantId}/webhook")
    public ApiResponse<WebhookConfigResponse> configureWebhook(
            @PathVariable UUID merchantId,
            @RequestParam String webhookUrl) {

        WebhookConfigResponse response =
                merchantService.configureWebhook(merchantId, webhookUrl);

        return ApiResponse.success(
                "Webhook configured successfully",
                response
        );
    }
}
