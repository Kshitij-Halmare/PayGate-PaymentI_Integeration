package com.paygate.merchant.DTO;

import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class ApiKeyListResponse {

    private UUID id;
    private String keyPrefix;
    private String mode;
    private boolean active;
    private Instant createdAt;
}