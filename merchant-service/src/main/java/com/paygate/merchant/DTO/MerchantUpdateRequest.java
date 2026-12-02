package com.paygate.merchant.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MerchantUpdateRequest {

    @NotBlank(message = "Merchant name is required")
    @Size(max = 150)
    private String name;

    @Size(max = 300)
    private String webhookUrl;
}