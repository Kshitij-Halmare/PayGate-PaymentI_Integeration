package com.paygate.merchant.Service;

import com.paygate.common.PayGateException;
import com.paygate.merchant.DTO.MerchantRequest;
import com.paygate.merchant.DTO.MerchantResponse;
import com.paygate.merchant.DTO.MerchantUpdateRequest;
import com.paygate.merchant.DTO.WebhookConfigResponse;
import com.paygate.merchant.Entity.Merchant;
import com.paygate.merchant.Exception.DuplicateResourceException;
import com.paygate.merchant.Exception.ResourceNotFoundException;
import com.paygate.merchant.Repository.MerchantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MerchantService {

    private final MerchantRepository merchantRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom = new SecureRandom();

    public Merchant registerMerchant(MerchantRequest request) {

        if (merchantRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }

        Merchant merchant = new Merchant();

        merchant.setName(request.getMerchantName());
        merchant.setEmail(request.getEmail());
        merchant.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        merchant.setWebhookUrl(request.getWebhookUrl());
        merchant.setStatus("ACTIVE");

        return merchantRepository.save(merchant);
    }
    public MerchantResponse getMerchantById(UUID id) {

        Merchant merchant = merchantRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Merchant not found"));

        MerchantResponse response = new MerchantResponse();

        response.setId(merchant.getId());
        response.setName(merchant.getName());
        response.setEmail(merchant.getEmail());
        response.setStatus(merchant.getStatus());
        response.setWebhookUrl(merchant.getWebhookUrl());
        response.setCreatedAt(merchant.getCreatedAt());

        return response;
    }
    public Page<MerchantResponse> getAllMerchants(Pageable pageable) {

        return merchantRepository.findAll(pageable)
                .map(merchant -> {

                    MerchantResponse response = new MerchantResponse();

                    response.setId(merchant.getId());
                    response.setName(merchant.getName());
                    response.setEmail(merchant.getEmail());
                    response.setStatus(merchant.getStatus());
                    response.setWebhookUrl(merchant.getWebhookUrl());
                    response.setCreatedAt(merchant.getCreatedAt());

                    return response;
                });
    }
    public MerchantResponse updateMerchant(
            UUID id, MerchantUpdateRequest request) {

        Merchant merchant = merchantRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Merchant not found"));

        merchant.setName(request.getName());
        merchant.setWebhookUrl(request.getWebhookUrl());

        Merchant updatedMerchant = merchantRepository.save(merchant);

        MerchantResponse response = new MerchantResponse();
        response.setId(updatedMerchant.getId());
        response.setName(updatedMerchant.getName());
        response.setEmail(updatedMerchant.getEmail());
        response.setStatus(updatedMerchant.getStatus());
        response.setWebhookUrl(updatedMerchant.getWebhookUrl());
        response.setCreatedAt(updatedMerchant.getCreatedAt());

        return response;
    }

    public MerchantResponse updateMerchantStatus(UUID id, String status) {

        Merchant merchant = merchantRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Merchant not found"));

        if (!status.equals("ACTIVE") && !status.equals("INACTIVE")) {
            throw new IllegalArgumentException("Invalid merchant status");
        }

        merchant.setStatus(status);

        Merchant updatedMerchant = merchantRepository.save(merchant);

        MerchantResponse response = new MerchantResponse();
        response.setId(updatedMerchant.getId());
        response.setName(updatedMerchant.getName());
        response.setEmail(updatedMerchant.getEmail());
        response.setStatus(updatedMerchant.getStatus());
        response.setWebhookUrl(updatedMerchant.getWebhookUrl());
        response.setCreatedAt(updatedMerchant.getCreatedAt());

        return response;
    }

    public WebhookConfigResponse configureWebhook(UUID merchantId, String webhookUrl) {

        // Find merchant
        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Merchant not found"));

        // Generate random webhook secret
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String webhookSecret = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        // Update merchant webhook details
        merchant.setWebhookUrl(webhookUrl);
        merchant.setWebhookSecret(webhookSecret);

        Merchant savedMerchant = merchantRepository.save(merchant);

        // Prepare response
        WebhookConfigResponse response = new WebhookConfigResponse();
        response.setWebhookUrl(savedMerchant.getWebhookUrl());
        response.setWebhookSecret(savedMerchant.getWebhookSecret());

        return response;
    }
}