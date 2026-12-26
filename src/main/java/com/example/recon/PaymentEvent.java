package com.example.recon;

// PaymentEvent.java
import java.math.BigDecimal;
public record PaymentEvent(String eventId, String transactionId,
                           BigDecimal amount, String currency) {}
