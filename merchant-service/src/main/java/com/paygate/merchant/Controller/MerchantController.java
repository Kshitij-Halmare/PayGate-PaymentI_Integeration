package com.paygate.merchant.Controller;

import com.paygate.common.ApiResponse;
import com.paygate.merchant.DTO.MerchantRequest;
import com.paygate.merchant.Entity.Merchant;
import com.paygate.merchant.Service.MerchantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
