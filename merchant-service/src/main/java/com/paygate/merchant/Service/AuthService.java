package com.paygate.merchant.Service;

import com.paygate.merchant.DTO.LoginRequest;
import com.paygate.merchant.DTO.LoginResponse;
import com.paygate.merchant.Entity.Merchant;
import com.paygate.merchant.Exception.ResourceNotFoundException;
import com.paygate.merchant.Repository.MerchantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final MerchantRepository merchantRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {

        // Find merchant by email
        Merchant merchant = merchantRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Invalid email or password"));

        // Verify password
        if (!passwordEncoder.matches(
                request.getPassword(),
                merchant.getPasswordHash())) {

            throw new IllegalArgumentException("Invalid email or password");
        }

        // Check merchant status
        if (!merchant.getStatus().equals("ACTIVE")) {
            throw new IllegalArgumentException("Merchant account is inactive");
        }

        // Generate JWT
        String token = jwtService.generateToken(merchant.getId());

        // Prepare response
        LoginResponse response = new LoginResponse();
        response.setAccessToken(token);

        return response;
    }
}