package com.example.recon;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.math.BigDecimal;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ReconciliationTest {

    @Autowired KafkaTemplate<String, String> kafka;
    @Autowired JsonMapper json;
    @Autowired ResultRepository results;

    private void send(String eventId, String txId, int amount) {
        var e = new PaymentEvent(eventId, txId, new BigDecimal(amount), "INR");
        kafka.send("payments", txId, json.writeValueAsString(e));
    }

    private Status waitFor(String eventId) {
        await().atMost(Duration.ofSeconds(20))
                .until(() -> results.existsById(eventId));
        return results.findById(eventId).get().getStatus();
    }

    @Test
    void matched() {
        send("TE1", "T1", 500);
        assertThat(waitFor("TE1")).isEqualTo(Status.MATCHED);
    }

    @Test
    void mismatched() {
        send("TE2", "T2", 100);
        assertThat(waitFor("TE2")).isEqualTo(Status.MISMATCHED);
    }

    @Test
    void missing() {
        send("TE3", "T99", 300);
        assertThat(waitFor("TE3")).isEqualTo(Status.MISSING);
    }
    @Test
    void duplicate() {
        send("TE4", "T100", 100);
        assertThat(waitFor("TE4")).isEqualTo(Status.MISSING);

        send("TE5", "T100", 100);
        assertThat(waitFor("TE5")).isEqualTo(Status.DUPLICATE);
    }
}
