package com.example.recon;

// ResultRepository.java
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultRepository extends JpaRepository<ReconResult, String> {
    boolean existsByTransactionId(String transactionId);
    List<ReconResult> findByStatus(Status status);
}