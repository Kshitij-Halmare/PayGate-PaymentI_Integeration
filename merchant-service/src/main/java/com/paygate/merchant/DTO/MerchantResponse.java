package com.paygate.merchant.DTO;

import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class MerchantResponse {

    private UUID id;
    private String name;
    private String email;
    private String status;
    private String webhookUrl;
    private Instant createdAt;
}