package com.paygate.merchant.Repository;

import com.paygate.merchant.Entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApiKeyRepository extends JpaRepository<ApiKey, UUID> {
    Optional<ApiKey> findByKeyHashAndActiveTrue(String keyHash);

    List<ApiKey> findByMerchantId(UUID merchantId);

    List<ApiKey> findByMerchant_Id(UUID merchantId);

    Optional<ApiKey> findByIdAndMerchant_Id(UUID id, UUID merchantId);

    Optional<ApiKey> findByKeyPrefixAndActiveTrue(String keyPrefix);
}
