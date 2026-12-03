package com.paygate.merchant.Service;

import com.paygate.merchant.DTO.ApiKeyListResponse;
import com.paygate.merchant.DTO.ApiKeyResponse;
import com.paygate.merchant.Entity.ApiKey;
import com.paygate.merchant.Entity.Merchant;
import com.paygate.merchant.Exception.ResourceNotFoundException;
import com.paygate.merchant.Repository.ApiKeyRepository;
import com.paygate.merchant.Repository.MerchantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;
    private final MerchantRepository merchantRepository;
    private final PasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom = new SecureRandom();

    public ApiKeyResponse generateApiKey(UUID merchantId, String mode) {

        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Merchant not found"));

        if (!mode.equals("TEST") && !mode.equals("LIVE")) {
            throw new IllegalArgumentException("Mode must be TEST or LIVE");
        }

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String secret = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        String apiKey = "pg_" + mode.toLowerCase() + "_" + secret;

        String keyPrefix = apiKey.substring(0, 16);

        String keyHash = passwordEncoder.encode(apiKey);

        ApiKey apiKeyEntity = new ApiKey();
        apiKeyEntity.setMerchant(merchant);
        apiKeyEntity.setKeyPrefix(keyPrefix);
        apiKeyEntity.setKeyHash(keyHash);
        apiKeyEntity.setMode(mode);
        apiKeyEntity.setActive(true);

        ApiKey savedKey = apiKeyRepository.save(apiKeyEntity);

        ApiKeyResponse response = new ApiKeyResponse();
        response.setId(savedKey.getId());
        response.setApiKey(apiKey);
        response.setKeyPrefix(savedKey.getKeyPrefix());
        response.setMode(savedKey.getMode());
        response.setCreatedAt(savedKey.getCreatedAt());

        return response;
    }

    public List<ApiKeyListResponse> getApiKeys(UUID merchantId) {

        // Check whether merchant exists
        merchantRepository.findById(merchantId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Merchant not found"));

        // Fetch all API keys belonging to this merchant
        List<ApiKey> apiKeys =
                apiKeyRepository.findByMerchant_Id(merchantId);

        // Convert entities into response DTOs
        return apiKeys.stream().map(apiKey -> {

            ApiKeyListResponse response = new ApiKeyListResponse();

            response.setId(apiKey.getId());
            response.setKeyPrefix(apiKey.getKeyPrefix());
            response.setMode(apiKey.getMode());
            response.setActive(apiKey.isActive());
            response.setCreatedAt(apiKey.getCreatedAt());

            return response;

        }).toList();
    }

    public void revokeApiKey(UUID merchantId, UUID apiKeyId) {

        ApiKey apiKey = apiKeyRepository
                .findByIdAndMerchant_Id(apiKeyId, merchantId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("API key not found"));

        if (!apiKey.isActive()) {
            throw new IllegalArgumentException("API key is already revoked");
        }

        apiKey.setActive(false);

        apiKeyRepository.save(apiKey);
    }

    public boolean verifyApiKey(String apiKey) {

        if (apiKey == null || !apiKey.startsWith("pg_")) {
            return false;
        }

        String keyPrefix = apiKey.substring(0, 16);

        ApiKey storedKey = apiKeyRepository
                .findByKeyPrefixAndActiveTrue(keyPrefix)
                .orElse(null);

        if (storedKey == null) {
            return false;
        }

        return passwordEncoder.matches(
                apiKey,
                storedKey.getKeyHash()
        );
    }
}