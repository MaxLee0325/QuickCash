package com.example.csci_3130_iteration1;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class EmployerPaymentUnitTest {

    private PaymentManager paymentManager;

    @Before
    public void setUp() {
        paymentManager = new PaymentManager();
    }

    @Test
    public void testValidAmount() {
        assertTrue("10.00 should be a valid payment amount", paymentManager.isAmountValid("10.00"));
    }

    @Test
    public void testEmptyAmount() {
        assertFalse("Empty amount should not be valid", paymentManager.isAmountValid(""));
    }

    @Test
    public void testNegativeAmount() {
        assertFalse("Negative amount should not be valid", paymentManager.isAmountValid("-5"));
    }

    @Test
    public void testNonNumericAmount() {
        assertFalse("Non-numeric amount should not be valid", paymentManager.isAmountValid("abc"));
    }

    private static class PaymentManager {
        public boolean isAmountValid(String amountStr) {
            try {
                if (amountStr == null || amountStr.trim().isEmpty()) return false;
                double amount = Double.parseDouble(amountStr);
                return amount > 0;
            } catch (NumberFormatException e) {
                return false;
            }
        }
    }
}
