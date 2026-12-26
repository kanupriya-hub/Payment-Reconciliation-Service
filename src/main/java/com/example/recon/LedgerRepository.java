package com.example.recon;

// LedgerRepository.java
import org.springframework.data.jpa.repository.JpaRepository;
public interface LedgerRepository extends JpaRepository<LedgerEntry, String> {}
