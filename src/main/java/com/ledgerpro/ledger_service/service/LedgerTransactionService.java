package com.ledgerpro.ledger_service.service;

import com.ledgerpro.ledger_service.entity.LedgerTransaction;
import com.ledgerpro.ledger_service.repository.LedgerTransactionRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class LedgerTransactionService {

    private final LedgerTransactionRepository repository;

    public LedgerTransactionService(LedgerTransactionRepository repository) {
        this.repository = repository;
    }


    // ============================================================
    // CREATE TRANSACTION
    // ============================================================

    public LedgerTransaction createTransaction(LedgerTransaction transaction) {

        validateTransactionType(transaction.getTransactionType());

        transaction.setTransactionType(
                transaction.getTransactionType().toUpperCase()
        );

        return repository.save(transaction);
    }


    // ============================================================
    // GET ALL TRANSACTIONS
    // ============================================================

    public List<LedgerTransaction> getAllTransactions() {
        return repository.findAll();
    }


    // ============================================================
    // GET TRANSACTION BY ID
    // ============================================================

    public Optional<LedgerTransaction> getTransactionById(Long id) {
        return repository.findById(id);
    }


    // ============================================================
    // UPDATE TRANSACTION
    // ============================================================

    public LedgerTransaction updateTransaction(
            Long id,
            LedgerTransaction updatedTransaction) {

        validateTransactionType(updatedTransaction.getTransactionType());

        LedgerTransaction existingTransaction =
                repository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Transaction not found with ID: " + id
                                )
                        );

        existingTransaction.setCustomerId(
                updatedTransaction.getCustomerId()
        );

        existingTransaction.setAmount(
                updatedTransaction.getAmount()
        );

        existingTransaction.setTransactionType(
                updatedTransaction.getTransactionType().toUpperCase()
        );

        existingTransaction.setDescription(
                updatedTransaction.getDescription()
        );

        existingTransaction.setPaymentMode(
                updatedTransaction.getPaymentMode()
        );

        existingTransaction.setDate(
                updatedTransaction.getDate()
        );

        existingTransaction.setAttachment(
                updatedTransaction.getAttachment()
        );

        existingTransaction.setCreatedBy(
                updatedTransaction.getCreatedBy()
        );

        return repository.save(existingTransaction);
    }


    // ============================================================
    // DELETE TRANSACTION
    // ============================================================

    public void deleteTransaction(Long id) {

        if (!repository.existsById(id)) {
            throw new RuntimeException(
                    "Transaction not found with ID: " + id
            );
        }

        repository.deleteById(id);
    }


    // ============================================================
    // CUSTOMER-SPECIFIC TRANSACTIONS
    // ============================================================

    public List<LedgerTransaction> getCustomerTransactions(
            Long customerId) {

        return repository.findByCustomerIdOrderByDateDesc(customerId);
    }


    // ============================================================
    // TRANSACTION HISTORY
    // ============================================================

    public List<LedgerTransaction> getTransactionHistory(
            Long customerId) {

        return repository.findByCustomerIdOrderByDateAsc(customerId);
    }


    // ============================================================
    // CURRENT BALANCE
    // ============================================================

    public Double getCurrentBalance(Long customerId) {

        List<LedgerTransaction> transactions =
                repository.findByCustomerIdOrderByDateAsc(customerId);

        double balance = 0.0;

        for (LedgerTransaction transaction : transactions) {

            String type =
                    transaction.getTransactionType().toUpperCase();

            double amount = transaction.getAmount();

            if (type.equals("CREDIT")) {

                balance = balance + amount;

            } else if (type.equals("DEBIT")) {

                balance = balance - amount;

            } else if (type.equals("REFUND")) {

                balance = balance + amount;

            } else if (type.equals("ADJUSTMENT")) {

                balance = balance + amount;
            }
        }

        return balance;
    }


    // ============================================================
    // RUNNING BALANCE
    // ============================================================

    public List<Map<String, Object>> getRunningBalance(
            Long customerId) {

        List<LedgerTransaction> transactions =
                repository.findByCustomerIdOrderByDateAsc(customerId);

        double balance = 0.0;

        List<Map<String, Object>> result =
                new java.util.ArrayList<>();

        for (LedgerTransaction transaction : transactions) {

            String type =
                    transaction.getTransactionType().toUpperCase();

            double amount = transaction.getAmount();

            if (type.equals("CREDIT")) {

                balance = balance + amount;

            } else if (type.equals("DEBIT")) {

                balance = balance - amount;

            } else if (type.equals("REFUND")) {

                balance = balance + amount;

            } else if (type.equals("ADJUSTMENT")) {

                balance = balance + amount;
            }

            Map<String, Object> transactionData =
                    new LinkedHashMap<>();

            transactionData.put(
                    "transactionId",
                    transaction.getTransactionId()
            );

            transactionData.put(
                    "customerId",
                    transaction.getCustomerId()
            );

            transactionData.put(
                    "amount",
                    transaction.getAmount()
            );

            transactionData.put(
                    "transactionType",
                    transaction.getTransactionType()
            );

            transactionData.put(
                    "description",
                    transaction.getDescription()
            );

            transactionData.put(
                    "paymentMode",
                    transaction.getPaymentMode()
            );

            transactionData.put(
                    "date",
                    transaction.getDate()
            );

            transactionData.put(
                    "attachment",
                    transaction.getAttachment()
            );

            transactionData.put(
                    "createdBy",
                    transaction.getCreatedBy()
            );

            transactionData.put(
                    "runningBalance",
                    balance
            );

            result.add(transactionData);
        }

        return result;
    }


    // ============================================================
    // LEDGER STATEMENT
    // ============================================================

    public Map<String, Object> getLedgerStatement(
            Long customerId) {

        List<LedgerTransaction> transactions =
                repository.findByCustomerIdOrderByDateAsc(customerId);

        double totalCredit = 0.0;
        double totalDebit = 0.0;
        double balance = 0.0;

        for (LedgerTransaction transaction : transactions) {

            String type =
                    transaction.getTransactionType().toUpperCase();

            double amount = transaction.getAmount();

            if (type.equals("CREDIT")) {

                totalCredit += amount;
                balance += amount;

            } else if (type.equals("DEBIT")) {

                totalDebit += amount;
                balance -= amount;

            } else if (type.equals("REFUND")) {

                totalCredit += amount;
                balance += amount;

            } else if (type.equals("ADJUSTMENT")) {

                balance += amount;
            }
        }

        Map<String, Object> statement =
                new LinkedHashMap<>();

        statement.put("customerId", customerId);

        statement.put(
                "totalTransactions",
                transactions.size()
        );

        statement.put(
                "totalCredit",
                totalCredit
        );

        statement.put(
                "totalDebit",
                totalDebit
        );

        statement.put(
                "currentBalance",
                balance
        );

        statement.put(
                "transactions",
                transactions
        );

        return statement;
    }


    // ============================================================
    // VALIDATE TRANSACTION TYPE
    // ============================================================

    private void validateTransactionType(String transactionType) {

        if (transactionType == null ||
                transactionType.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Transaction type is required"
            );
        }

        String type =
                transactionType.toUpperCase();

        if (!type.equals("CREDIT") &&
                !type.equals("DEBIT") &&
                !type.equals("ADJUSTMENT") &&
                !type.equals("REFUND")) {

            throw new IllegalArgumentException(
                    "Invalid transaction type. " +
                            "Allowed values: CREDIT, DEBIT, ADJUSTMENT, REFUND"
            );
        }
    }
}