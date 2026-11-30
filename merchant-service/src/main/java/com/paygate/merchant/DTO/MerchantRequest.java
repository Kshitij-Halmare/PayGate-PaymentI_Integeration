package com.paygate.merchant.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MerchantRequest {

    @NotBlank(message = "Merchant name required")
    @Size(max = 150, message = "Merchant name cannot exceed 150 characters")
    private String merchantName;

    @NotBlank(message = "Email required")
    @Email(message = "Please provide valid email")
    @Size(max = 150)
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    @Size(max = 300)
    private String webhookUrl;
}