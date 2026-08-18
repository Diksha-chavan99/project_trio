package com.ledgerpro.ledger_service.repository;

import com.ledgerpro.ledger_service.entity.LedgerTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LedgerTransactionRepository
        extends JpaRepository<LedgerTransaction, Long> {

    // Get all transactions of a particular customer
    List<LedgerTransaction> findByCustomerIdOrderByDateDesc(Long customerId);

    // Get customer transactions in chronological order
    List<LedgerTransaction> findByCustomerIdOrderByDateAsc(Long customerId);

    // Get transactions by customer and transaction type
    List<LedgerTransaction> findByCustomerIdAndTransactionTypeOrderByDateDesc(
            Long customerId,
            String transactionType
    );
}