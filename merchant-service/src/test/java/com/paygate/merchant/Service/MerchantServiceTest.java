package com.paygate.merchant.Service;

import com.paygate.merchant.DTO.MerchantRequest;
import com.paygate.merchant.Entity.Merchant;
import com.paygate.merchant.Exception.DuplicateResourceException;
import com.paygate.merchant.Repository.MerchantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MerchantServiceTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private MerchantRepository merchantRepository;

    @InjectMocks
    private MerchantService merchantService;

    @Test
    void shouldRegisterMerchantSuccessfully() {

        MerchantRequest request = new MerchantRequest();
        request.setMerchantName("ABC Store");
        request.setEmail("abc@example.com");
        request.setPassword("SecurePass123");
        request.setWebhookUrl("https://abc.com/webhook");

        when(merchantRepository.existsByEmail("abc@example.com"))
                .thenReturn(false);

        when(merchantRepository.save(any(Merchant.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(passwordEncoder.encode("SecurePass123"))
                .thenReturn("hashed_password_123");

        Merchant result = merchantService.registerMerchant(request);

        assertNotNull(result);
        assertEquals("ABC Store", result.getName());
        assertEquals("abc@example.com", result.getEmail());
        assertEquals("hashed_password_123", result.getPasswordHash());;
        assertEquals("https://abc.com/webhook", result.getWebhookUrl());
        assertEquals("ACTIVE", result.getStatus());

        verify(merchantRepository).existsByEmail("abc@example.com");
        verify(merchantRepository).save(any(Merchant.class));
        verify(passwordEncoder).encode("SecurePass123");
    }
    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        MerchantRequest request = new MerchantRequest();
        request.setMerchantName("ABC Store");
        request.setEmail("abc@example.com");
        request.setPassword("SecurePass123");
        request.setWebhookUrl("https://abc.com/webhook");

        when(merchantRepository.existsByEmail("abc@example.com"))
                .thenReturn(true);

        DuplicateResourceException  exception = assertThrows(
                DuplicateResourceException.class,
                () -> merchantService.registerMerchant(request)
        );

        assertEquals("Email already exists", exception.getMessage());

        verify(merchantRepository).existsByEmail("abc@example.com");
        verify(merchantRepository, never()).save(any(Merchant.class));
    }
    @Test
    void shouldEncodePasswordBeforeSaving() {

        MerchantRequest request = new MerchantRequest();
        request.setMerchantName("ABC Store");
        request.setEmail("abc@example.com");
        request.setPassword("SecurePass123");

        when(merchantRepository.existsByEmail("abc@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("SecurePass123"))
                .thenReturn("hashed_password_123");

        when(merchantRepository.save(any(Merchant.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        merchantService.registerMerchant(request);

        verify(passwordEncoder).encode("SecurePass123");

        verify(merchantRepository).save(argThat(merchant ->
                merchant.getPasswordHash().equals("hashed_password_123")
        ));
    }
}