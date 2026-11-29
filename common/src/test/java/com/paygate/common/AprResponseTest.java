package com.paygate.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AprResponseTest {
    @Test
    void shouldCreateSuccessResponse() {

        ApiResponse<String> apiResponse =
                ApiResponse.success("success", "Pay-101");

        assertTrue(apiResponse.isSuccess());
        assertEquals("success", apiResponse.getMessage());
        assertEquals("Pay-101", apiResponse.getData());
    }
    @Test
    void shouldCreateErrorResponse() {

        ApiResponse<String> response =
                ApiResponse.error("Payment failed");

        assertFalse(response.isSuccess());
        assertEquals("Payment failed", response.getMessage());
        assertNull(response.getData());
    }
}
