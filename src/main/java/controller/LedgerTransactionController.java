package com.ledgerpro.ledger_service.controller;

import com.ledgerpro.ledger_service.entity.LedgerTransaction;
import com.ledgerpro.ledger_service.service.LedgerTransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/transactions")
public class LedgerTransactionController {

    private final LedgerTransactionService service;

    public LedgerTransactionController(
            LedgerTransactionService service) {

        this.service = service;
    }


    // ============================================================
    // CREATE
    // POST /api/transactions
    // ============================================================

    @PostMapping
    public ResponseEntity<LedgerTransaction> createTransaction(
            @Valid @RequestBody LedgerTransaction transaction) {

        LedgerTransaction created =
                service.createTransaction(transaction);

        return new ResponseEntity<>(
                created,
                HttpStatus.CREATED
        );
    }


    // ============================================================
    // GET ALL
    // GET /api/transactions
    // ============================================================

    @GetMapping
    public ResponseEntity<List<LedgerTransaction>>
    getAllTransactions() {

        return ResponseEntity.ok(
                service.getAllTransactions()
        );
    }


    // ============================================================
    // GET BY ID
    // GET /api/transactions/{id}
    // ============================================================

    @GetMapping("/{id}")
    public ResponseEntity<?> getTransactionById(
            @PathVariable Long id) {

        Optional<LedgerTransaction> transaction =
                service.getTransactionById(id);

        if (transaction.isPresent()) {

            return ResponseEntity.ok(
                    transaction.get()
            );
        }

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(
                        Map.of(
                                "error",
                                "Transaction Not Found",
                                "message",
                                "Transaction not found with ID: " + id,
                                "status",
                                404
                        )
                );
    }


    // ============================================================
    // UPDATE
    // PUT /api/transactions/{id}
    // ============================================================

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTransaction(
            @PathVariable Long id,
            @Valid @RequestBody LedgerTransaction transaction) {

        try {

            LedgerTransaction updated =
                    service.updateTransaction(
                            id,
                            transaction
                    );

            return ResponseEntity.ok(updated);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(
                            Map.of(
                                    "error",
                                    "Transaction Not Found",
                                    "message",
                                    e.getMessage(),
                                    "status",
                                    404
                            )
                    );
        }
    }


    // ============================================================
    // DELETE
    // DELETE /api/transactions/{id}
    // ============================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTransaction(
            @PathVariable Long id) {

        try {

            service.deleteTransaction(id);

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "Transaction deleted successfully"
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(
                            Map.of(
                                    "error",
                                    "Transaction Not Found",
                                    "message",
                                    e.getMessage(),
                                    "status",
                                    404
                            )
                    );
        }
    }


    // ============================================================
    // CUSTOMER TRANSACTIONS
    // GET /api/transactions/customer/{customerId}
    // ============================================================

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<LedgerTransaction>>
    getCustomerTransactions(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                service.getCustomerTransactions(customerId)
        );
    }


    // ============================================================
    // TRANSACTION HISTORY
    // GET /api/transactions/customer/{customerId}/history
    // ============================================================

    @GetMapping("/customer/{customerId}/history")
    public ResponseEntity<List<LedgerTransaction>>
    getTransactionHistory(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                service.getTransactionHistory(customerId)
        );
    }


    // ============================================================
    // CURRENT BALANCE
    // GET /api/transactions/customer/{customerId}/balance
    // ============================================================

    @GetMapping("/customer/{customerId}/balance")
    public ResponseEntity<Map<String, Object>>
    getCurrentBalance(
            @PathVariable Long customerId) {

        Double balance =
                service.getCurrentBalance(customerId);

        return ResponseEntity.ok(
                Map.of(
                        "customerId",
                        customerId,
                        "currentBalance",
                        balance
                )
        );
    }


    // ============================================================
    // RUNNING BALANCE
    // GET /api/transactions/customer/{customerId}/running-balance
    // ============================================================

    @GetMapping("/customer/{customerId}/running-balance")
    public ResponseEntity<List<Map<String, Object>>>
    getRunningBalance(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                service.getRunningBalance(customerId)
        );
    }


    // ============================================================
    // LEDGER STATEMENT
    // GET /api/transactions/customer/{customerId}/statement
    // ============================================================

    @GetMapping("/customer/{customerId}/statement")
    public ResponseEntity<Map<String, Object>>
    getLedgerStatement(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                service.getLedgerStatement(customerId)
        );
    }
}