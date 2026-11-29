package com.paygate.common;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PayGateExceptionTest {

    @Test
    void shouldCreateExceptionWithMessage() {
        String expectedMessage = "Payment processing failed";

        PayGateException exception = new PayGateException(expectedMessage);

        assertEquals(expectedMessage, exception.getMessage());
        assertNull(exception.getCause());
        assertInstanceOf(RuntimeException.class, exception);
    }

    @Test
    void shouldThrowPayGateException() {
        String expectedMessage = "Insufficient funds";

        PayGateException thrown = assertThrows(
                PayGateException.class,
                () -> {
                    throw new PayGateException(expectedMessage);
                }
        );

        assertEquals(expectedMessage, thrown.getMessage());
    }
}
