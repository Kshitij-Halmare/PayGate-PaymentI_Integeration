package com.paygate.merchant.Service;

import com.paygate.merchant.DTO.ApiKeyListResponse;
import com.paygate.merchant.Entity.ApiKey;
import com.paygate.merchant.Repository.ApiKeyRepository;
import com.paygate.merchant.Repository.MerchantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.paygate.merchant.DTO.ApiKeyResponse;
import com.paygate.merchant.Entity.Merchant;
import com.paygate.merchant.Exception.ResourceNotFoundException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class ApiKeyServiceTest {

    @Mock
    private ApiKeyRepository apiKeyRepository;

    @Mock
    private MerchantRepository merchantRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private ApiKeyService apiKeyService;

    @Test
    void shouldVerifyValidApiKey() {

        String apiKey = "pg_test_12345678abcdefgh";

        ApiKey storedKey = new ApiKey();
        storedKey.setKeyPrefix(apiKey.substring(0, 16));
        storedKey.setKeyHash("hashed_api_key");
        storedKey.setActive(true);

        when(apiKeyRepository.findByKeyPrefixAndActiveTrue(
                apiKey.substring(0, 16)))
                .thenReturn(Optional.of(storedKey));

        when(passwordEncoder.matches(apiKey, "hashed_api_key"))
                .thenReturn(true);

        boolean result = apiKeyService.verifyApiKey(apiKey);

        assertTrue(result);

        verify(passwordEncoder).matches(apiKey, "hashed_api_key");
    }

    @Test
    void shouldRejectInvalidApiKey() {

        String apiKey = "pg_test_12345678abcdefgh";

        ApiKey storedKey = new ApiKey();
        storedKey.setKeyPrefix(apiKey.substring(0, 16));
        storedKey.setKeyHash("hashed_api_key");

        when(apiKeyRepository.findByKeyPrefixAndActiveTrue(
                apiKey.substring(0, 16)))
                .thenReturn(Optional.of(storedKey));

        when(passwordEncoder.matches(apiKey, "hashed_api_key"))
                .thenReturn(false);

        boolean result = apiKeyService.verifyApiKey(apiKey);

        assertFalse(result);
    }

    @Test
    void shouldRejectApiKeyWhenNotFound() {

        String apiKey = "pg_test_12345678abcdefgh";

        when(apiKeyRepository.findByKeyPrefixAndActiveTrue(
                apiKey.substring(0, 16)))
                .thenReturn(Optional.empty());

        boolean result = apiKeyService.verifyApiKey(apiKey);

        assertFalse(result);

        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    void shouldRejectNullApiKey() {

        assertFalse(apiKeyService.verifyApiKey(null));

        verifyNoInteractions(apiKeyRepository);
    }

    @Test
    void shouldGenerateApiKeySuccessfully() {

        UUID merchantId = UUID.randomUUID();

        Merchant merchant = new Merchant();
        merchant.setId(merchantId);

        when(merchantRepository.findById(merchantId))
                .thenReturn(Optional.of(merchant));

        when(passwordEncoder.encode(anyString()))
                .thenReturn("hashed_api_key");

        when(apiKeyRepository.save(any(ApiKey.class)))
                .thenAnswer(invocation -> {
                    ApiKey key = invocation.getArgument(0);
                    key.setId(UUID.randomUUID());
                    return key;
                });

        ApiKeyResponse response =
                apiKeyService.generateApiKey(merchantId, "TEST");

        assertNotNull(response.getApiKey());
        assertTrue(response.getApiKey().startsWith("pg_test_"));
        assertEquals("TEST", response.getMode());

        verify(passwordEncoder).encode(response.getApiKey());
        verify(apiKeyRepository).save(any(ApiKey.class));
    }

    @Test
    void shouldThrowExceptionWhenMerchantDoesNotExist() {

        UUID merchantId = UUID.randomUUID();

        when(merchantRepository.findById(merchantId))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> apiKeyService.generateApiKey(merchantId, "TEST"));

        verify(apiKeyRepository, never()).save(any(ApiKey.class));
    }

    @Test
    void shouldRejectInvalidMode() {

        UUID merchantId = UUID.randomUUID();

        Merchant merchant = new Merchant();
        merchant.setId(merchantId);

        when(merchantRepository.findById(merchantId))
                .thenReturn(Optional.of(merchant));

        assertThrows(IllegalArgumentException.class,
                () -> apiKeyService.generateApiKey(merchantId, "INVALID"));

        verify(apiKeyRepository, never()).save(any(ApiKey.class));
    }
    @Test
    void shouldGetAllApiKeysForMerchant() {

        UUID merchantId = UUID.randomUUID();

        Merchant merchant = new Merchant();
        merchant.setId(merchantId);

        ApiKey key1 = new ApiKey();
        key1.setId(UUID.randomUUID());
        key1.setKeyPrefix("pg_test_123456");
        key1.setMode("TEST");
        key1.setActive(true);

        ApiKey key2 = new ApiKey();
        key2.setId(UUID.randomUUID());
        key2.setKeyPrefix("pg_live_123456");
        key2.setMode("LIVE");
        key2.setActive(false);

        when(merchantRepository.findById(merchantId))
                .thenReturn(Optional.of(merchant));

        when(apiKeyRepository.findByMerchant_Id(merchantId))
                .thenReturn(List.of(key1, key2));

        List<ApiKeyListResponse> response =
                apiKeyService.getApiKeys(merchantId);

        assertEquals(2, response.size());

        assertEquals("TEST", response.get(0).getMode());
        assertTrue(response.get(0).isActive());

        assertEquals("LIVE", response.get(1).getMode());
        assertFalse(response.get(1).isActive());

        verify(apiKeyRepository).findByMerchant_Id(merchantId);
    }
    @Test
    void shouldRevokeApiKeySuccessfully() {

        UUID merchantId = UUID.randomUUID();
        UUID apiKeyId = UUID.randomUUID();

        ApiKey apiKey = new ApiKey();
        apiKey.setId(apiKeyId);
        apiKey.setActive(true);

        when(apiKeyRepository.findByIdAndMerchant_Id(apiKeyId, merchantId))
                .thenReturn(Optional.of(apiKey));

        apiKeyService.revokeApiKey(merchantId, apiKeyId);

        assertFalse(apiKey.isActive());

        verify(apiKeyRepository).save(apiKey);
    }

    @Test
    void shouldThrowExceptionWhenApiKeyDoesNotBelongToMerchant() {

        UUID merchantId = UUID.randomUUID();
        UUID apiKeyId = UUID.randomUUID();

        when(apiKeyRepository.findByIdAndMerchant_Id(apiKeyId, merchantId))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> apiKeyService.revokeApiKey(merchantId, apiKeyId));

        verify(apiKeyRepository, never()).save(any(ApiKey.class));
    }

    @Test
    void shouldRejectAlreadyRevokedApiKey() {

        UUID merchantId = UUID.randomUUID();
        UUID apiKeyId = UUID.randomUUID();

        ApiKey apiKey = new ApiKey();
        apiKey.setId(apiKeyId);
        apiKey.setActive(false);

        when(apiKeyRepository.findByIdAndMerchant_Id(apiKeyId, merchantId))
                .thenReturn(Optional.of(apiKey));

        assertThrows(IllegalArgumentException.class,
                () -> apiKeyService.revokeApiKey(merchantId, apiKeyId));

        verify(apiKeyRepository, never()).save(any(ApiKey.class));
    }
}