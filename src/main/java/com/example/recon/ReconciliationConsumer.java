package com.example.recon;

// ReconciliationConsumer.java
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ReconciliationConsumer {
    private final LedgerRepository ledger;
    private final ResultRepository results;
    private final JsonMapper json;

    public ReconciliationConsumer(LedgerRepository ledger,
                                  ResultRepository results, JsonMapper json) {
        this.ledger = ledger;
        this.results = results;
        this.json = json;
    }

    @KafkaListener(topics = "payments")
    @Transactional
    public void consume(String message) {
        PaymentEvent e = json.readValue(message, PaymentEvent.class);
        if (results.existsById(e.eventId())) return; // redelivery
        results.save(new ReconResult(e.eventId(), e.transactionId(), match(e)));
    }

    private Status match(PaymentEvent e) {
        if (results.existsByTransactionId(e.transactionId())) return Status.DUPLICATE;
        return ledger.findById(e.transactionId())
                .map(l -> l.getAmount().compareTo(e.amount()) == 0
                        && l.getCurrency().equals(e.currency())
                        ? Status.MATCHED : Status.MISMATCHED)
                .orElse(Status.MISSING);
    }
}
