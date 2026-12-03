package com.paygate.merchant.DTO;

import lombok.Data;

@Data
public class WebhookConfigResponse {

    private String webhookUrl;
    private String webhookSecret;
}