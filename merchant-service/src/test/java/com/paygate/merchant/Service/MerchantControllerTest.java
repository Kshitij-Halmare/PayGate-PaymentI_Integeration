package com.paygate.merchant.Service;

import com.paygate.merchant.Controller.MerchantController;
import com.paygate.merchant.Service.MerchantService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.*;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MerchantController.class)
class MerchantControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MerchantService merchantService;

    @Test
    void shouldRegisterMerchantSuccessfully() throws Exception {

        String requestBody = """
                {
                    "merchantName": "ABC Store",
                    "email": "abc@example.com",
                    "password": "SecurePass123",
                    "webhookUrl": "https://abc.com/webhook"
                }
                """;

        mockMvc.perform(post("/api/merchants/register")
                        .contentType("application/json")
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Merchant Registered Successfully"));

        verify(merchantService).registerMerchant(any());
    }
}