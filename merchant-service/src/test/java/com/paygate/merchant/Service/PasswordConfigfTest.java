package com.paygate.merchant.Service;

import com.paygate.merchant.Repository.MerchantRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PasswordConfigfTest {
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    @Test
    void shouldEncodePassword() {
        String rawPassword = "SecurePassword";
        String encodedPassword = passwordEncoder.encode(rawPassword);
        assertNotEquals(rawPassword, encodedPassword);

        assertTrue(passwordEncoder.matches(
                rawPassword,
                encodedPassword
        ));

    }

}
