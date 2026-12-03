package com.paygate.merchant.Service;

import com.paygate.merchant.DTO.WebhookConfigResponse;
import com.paygate.merchant.Entity.Merchant;
import com.paygate.merchant.Exception.ResourceNotFoundException;
import com.paygate.merchant.Repository.MerchantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MerchantWebhookTest {

    @Mock
    private MerchantRepository merchantRepository;

    @Mock
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @InjectMocks
    private MerchantService merchantService;

    @Test
    void shouldConfigureWebhookSuccessfully() {

        UUID merchantId = UUID.randomUUID();

        Merchant merchant = new Merchant();
        merchant.setId(merchantId);

        String webhookUrl = "https://abc.com/webhook";

        when(merchantRepository.findById(merchantId))
                .thenReturn(Optional.of(merchant));

        when(merchantRepository.save(any(Merchant.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        WebhookConfigResponse response =
                merchantService.configureWebhook(merchantId, webhookUrl);

        assertEquals(webhookUrl, response.getWebhookUrl());
        assertNotNull(response.getWebhookSecret());
        assertEquals(merchant.getWebhookSecret(), response.getWebhookSecret());

        verify(merchantRepository).save(merchant);
    }

    @Test
    void shouldThrowExceptionWhenMerchantDoesNotExist() {

        UUID merchantId = UUID.randomUUID();

        when(merchantRepository.findById(merchantId))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> merchantService.configureWebhook(
                        merchantId, "https://abc.com/webhook"));

        verify(merchantRepository, never()).save(any(Merchant.class));
    }
}