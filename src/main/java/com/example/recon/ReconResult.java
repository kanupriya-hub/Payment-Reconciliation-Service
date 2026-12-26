package com.example.recon;

// ReconResult.java
import jakarta.persistence.*;

@Entity @Table(name = "recon_result")
public class ReconResult {
    @Id private String eventId;
    private String transactionId;
    @Enumerated(EnumType.STRING) private Status status;
    protected ReconResult() {}
    public ReconResult(String eventId, String transactionId, Status status) {
        this.eventId = eventId;
        this.transactionId = transactionId;
        this.status = status;
    }
    public String getEventId() { return eventId; }
    public String getTransactionId() { return transactionId; }
    public Status getStatus() { return status; }
}
