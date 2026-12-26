package com.example.recon;

// LedgerEntry.java
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity @Table(name = "ledger_entry")
public class LedgerEntry {
    @Id private String transactionId;
    private BigDecimal amount;
    private String currency;
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
}
