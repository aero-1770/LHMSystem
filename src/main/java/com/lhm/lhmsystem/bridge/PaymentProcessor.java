package com.lhm.lhmsystem.bridge;

import java.math.BigDecimal;

// Bridge: All payment methods follow the same rule.
public interface PaymentProcessor {

    // Returns true only when the full amount is accepted.
    boolean pay(BigDecimal amount);
}