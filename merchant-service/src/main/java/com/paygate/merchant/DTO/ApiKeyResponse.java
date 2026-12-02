package com.paygate.merchant.DTO;

import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class ApiKeyResponse {

    private UUID id;
    private String apiKey;
    private String keyPrefix;
    private String mode;
    private Instant createdAt;
}