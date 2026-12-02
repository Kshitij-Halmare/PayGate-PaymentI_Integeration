package com.paygate.merchant.Service;

import com.paygate.common.PayGateException;
import com.paygate.merchant.DTO.MerchantRequest;
import com.paygate.merchant.Entity.Merchant;
import com.paygate.merchant.Exception.DuplicateResourceException;
import com.paygate.merchant.Repository.MerchantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MerchantService {

    private final MerchantRepository merchantRepository;
    private final PasswordEncoder passwordEncoder;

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

}