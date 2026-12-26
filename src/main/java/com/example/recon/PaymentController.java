package com.example.recon;

// PaymentController.java
import java.util.List;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.json.JsonMapper;

@RestController
public class PaymentController {
    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;
    private final ResultRepository results;

    public PaymentController(KafkaTemplate<String, String> kafka,
                             JsonMapper json, ResultRepository results) {
        this.kafka = kafka;
        this.json = json;
        this.results = results;
    }

    @PostMapping("/payments")
    public void publish(@RequestBody PaymentEvent e) {
        kafka.send("payments", e.transactionId(), json.writeValueAsString(e));
    }

    @GetMapping("/results")
    public List<ReconResult> results(@RequestParam Status status) {
        return results.findByStatus(status);
    }
}
