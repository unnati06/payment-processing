package com.example.demo.payments.repository;

import com.example.demo.payments.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LedgerRepository extends JpaRepository<LedgerEntry, Long> {
    // Additional query methods can be added here if needed
}