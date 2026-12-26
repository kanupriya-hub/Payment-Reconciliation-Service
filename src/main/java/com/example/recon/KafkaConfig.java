package com.example.recon;

// KafkaConfig.java
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.*;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.*;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfig {
    @Bean NewTopic payments() {
        return TopicBuilder.name("payments").partitions(3).build();
    }
    @Bean NewTopic deadLetters() {
        return TopicBuilder.name("payments-dlt").partitions(3).build();
    }
    @Bean DefaultErrorHandler errorHandler(KafkaTemplate<String, String> kafka) {
        return new DefaultErrorHandler(
                new DeadLetterPublishingRecoverer(kafka), new FixedBackOff(1000, 3));
    }
}
