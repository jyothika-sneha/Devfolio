package org.example.devfolio.controller;

import org.example.devfolio.dto.ApiResponse;
import org.example.devfolio.dto.TransactionDTO;
import org.example.devfolio.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST Controller for transaction management.
 * Provides endpoints for transaction history tracking and auditing.
 */
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    /**
     * Create a new transaction.
     * POST /api/transactions
     */
    @PostMapping
    public ResponseEntity<ApiResponse<TransactionDTO>> createTransaction(@RequestBody TransactionDTO transactionDTO) {
        TransactionDTO created = transactionService.createTransaction(transactionDTO);
        ApiResponse<TransactionDTO> response = ApiResponse.<TransactionDTO>builder()
                .status(201)
                .message("Transaction created successfully")
                .data(created)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get transaction by ID.
     * GET /api/transactions/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TransactionDTO>> getTransaction(@PathVariable Long id) {
        TransactionDTO transaction = transactionService.getTransactionById(id);
        ApiResponse<TransactionDTO> response = ApiResponse.<TransactionDTO>builder()
                .status(200)
                .message("Transaction retrieved successfully")
                .data(transaction)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * Get all transactions with pagination.
     * GET /api/transactions?page=0&size=20
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<TransactionDTO>>> getAllTransactions(Pageable pageable) {
        Page<TransactionDTO> transactions = transactionService.getAllTransactions(pageable);
        ApiResponse<Page<TransactionDTO>> response = ApiResponse.<Page<TransactionDTO>>builder()
                .status(200)
                .message("Transactions retrieved successfully")
                .data(transactions)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * Get transactions for a specific holding.
     * GET /api/transactions/holding/{holdingId}?page=0&size=20
     */
    @GetMapping("/holding/{holdingId}")
    public ResponseEntity<ApiResponse<Page<TransactionDTO>>> getTransactionsByHolding(
            @PathVariable Long holdingId,
            Pageable pageable) {
        Page<TransactionDTO> transactions = transactionService.getTransactionsByHolding(holdingId, pageable);
        ApiResponse<Page<TransactionDTO>> response = ApiResponse.<Page<TransactionDTO>>builder()
                .status(200)
                .message("Transactions for holding retrieved successfully")
                .data(transactions)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * Get transaction history for a holding (ordered by date).
     * GET /api/transactions/history/{holdingId}
     */
    @GetMapping("/history/{holdingId}")
    public ResponseEntity<ApiResponse<List<TransactionDTO>>> getTransactionHistory(@PathVariable Long holdingId) {
        List<TransactionDTO> history = transactionService.getTransactionHistory(holdingId);
        ApiResponse<List<TransactionDTO>> response = ApiResponse.<List<TransactionDTO>>builder()
                .status(200)
                .message("Transaction history retrieved successfully")
                .data(history)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * Get transactions by type.
     * GET /api/transactions/type/{transactionType}
     */
    @GetMapping("/type/{transactionType}")
    public ResponseEntity<ApiResponse<List<TransactionDTO>>> getTransactionsByType(
            @PathVariable String transactionType) {
        List<TransactionDTO> transactions = transactionService.getTransactionsByType(transactionType);
        ApiResponse<List<TransactionDTO>> response = ApiResponse.<List<TransactionDTO>>builder()
                .status(200)
                .message("Transactions of type " + transactionType + " retrieved successfully")
                .data(transactions)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * Get transactions within a date range.
     * GET /api/transactions/date-range?startDate=2026-01-01&endDate=2026-01-31
     */
    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<TransactionDTO>>> getTransactionsByDateRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        List<TransactionDTO> transactions = transactionService.getTransactionsByDateRange(
                startDate.atStartOfDay(),
                endDate.atTime(23, 59, 59)
        );
        ApiResponse<List<TransactionDTO>> response = ApiResponse.<List<TransactionDTO>>builder()
                .status(200)
                .message("Transactions retrieved for date range")
                .data(transactions)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * Get transactions for a holding within a date range.
     * GET /api/transactions/holding/{holdingId}/date-range?startDate=2026-01-01&endDate=2026-01-31
     */
    @GetMapping("/holding/{holdingId}/date-range")
    public ResponseEntity<ApiResponse<List<TransactionDTO>>> getHoldingTransactionsByDateRange(
            @PathVariable Long holdingId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        List<TransactionDTO> transactions = transactionService.getHoldingTransactionsByDateRange(
                holdingId,
                startDate.atStartOfDay(),
                endDate.atTime(23, 59, 59)
        );
        ApiResponse<List<TransactionDTO>> response = ApiResponse.<List<TransactionDTO>>builder()
                .status(200)
                .message("Transactions retrieved for holding and date range")
                .data(transactions)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * Update a transaction.
     * PUT /api/transactions/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TransactionDTO>> updateTransaction(
            @PathVariable Long id,
            @RequestBody TransactionDTO transactionDTO) {
        TransactionDTO updated = transactionService.updateTransaction(id, transactionDTO);
        ApiResponse<TransactionDTO> response = ApiResponse.<TransactionDTO>builder()
                .status(200)
                .message("Transaction updated successfully")
                .data(updated)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * Delete a transaction.
     * DELETE /api/transactions/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .status(204)
                .message("Transaction deleted successfully")
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.noContent().build();
    }
}
