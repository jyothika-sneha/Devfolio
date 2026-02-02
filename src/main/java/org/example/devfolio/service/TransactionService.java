package org.example.devfolio.service;

import org.example.devfolio.dto.TransactionDTO;
import org.example.devfolio.exception.InvalidInputException;
import org.example.devfolio.exception.ResourceNotFoundException;
import org.example.devfolio.model.Holding;
import org.example.devfolio.model.Transaction;
import org.example.devfolio.model.TransactionType;
import org.example.devfolio.repository.HoldingRepository;
import org.example.devfolio.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for transaction management.
 * Handles transaction history tracking, auditing, and retrieval.
 */
@Service
@Transactional
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private HoldingRepository holdingRepository;

    /**
     * Create a new transaction record.
     */
    public TransactionDTO createTransaction(TransactionDTO transactionDTO) {
        // Validate input
        validateTransactionDTO(transactionDTO);

        // Get holding
        Holding holding = holdingRepository.findById(transactionDTO.getHoldingId())
                .orElseThrow(() -> new ResourceNotFoundException("Holding", "id", transactionDTO.getHoldingId()));

        // Create transaction entity
        Transaction transaction = Transaction.builder()
                .holding(holding)
                .transactionType(TransactionType.valueOf(transactionDTO.getTransactionType()))
                .quantity(transactionDTO.getQuantity())
                .price(transactionDTO.getPrice())
                .transactionDate(transactionDTO.getTransactionDate())
                .notes(transactionDTO.getNotes())
                .build();

        // Save transaction
        Transaction saved = transactionRepository.save(transaction);
        return convertEntityToDTO(saved);
    }

    /**
     * Get a transaction by ID.
     */
    public TransactionDTO getTransactionById(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", "id", id));
        return convertEntityToDTO(transaction);
    }

    /**
     * Get all transactions for a holding with pagination.
     */
    public Page<TransactionDTO> getTransactionsByHolding(Long holdingId, Pageable pageable) {
        // Verify holding exists
        if (!holdingRepository.existsById(holdingId)) {
            throw new ResourceNotFoundException("Holding", "id", holdingId);
        }

        return transactionRepository.findByHoldingId(holdingId, pageable)
                .map(this::convertEntityToDTO);
    }

    /**
     * Get transaction history for a holding ordered by date.
     */
    public List<TransactionDTO> getTransactionHistory(Long holdingId) {
        // Verify holding exists
        if (!holdingRepository.existsById(holdingId)) {
            throw new ResourceNotFoundException("Holding", "id", holdingId);
        }

        return transactionRepository.findByHoldingIdOrderByTransactionDateDesc(holdingId)
                .stream()
                .map(this::convertEntityToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get transactions within a date range.
     */
    public List<TransactionDTO> getTransactionsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate.isAfter(endDate)) {
            throw new InvalidInputException("Start date must be before end date");
        }

        return transactionRepository.findTransactionsByDateRange(startDate, endDate)
                .stream()
                .map(this::convertEntityToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get transactions for a holding within a date range.
     */
    public List<TransactionDTO> getHoldingTransactionsByDateRange(Long holdingId, LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate.isAfter(endDate)) {
            throw new InvalidInputException("Start date must be before end date");
        }

        if (!holdingRepository.existsById(holdingId)) {
            throw new ResourceNotFoundException("Holding", "id", holdingId);
        }

        return transactionRepository.findTransactionsByHoldingAndDateRange(holdingId, startDate, endDate)
                .stream()
                .map(this::convertEntityToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get all transactions with pagination.
     */
    public Page<TransactionDTO> getAllTransactions(Pageable pageable) {
        return transactionRepository.findAllByOrderByTransactionDateDesc(pageable)
                .map(this::convertEntityToDTO);
    }

    /**
     * Get transactions by type.
     */
    public List<TransactionDTO> getTransactionsByType(String transactionType) {
        try {
            TransactionType type = TransactionType.valueOf(transactionType);
            return transactionRepository.findByTransactionType(type)
                    .stream()
                    .map(this::convertEntityToDTO)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            throw new InvalidInputException("Invalid transaction type: " + transactionType);
        }
    }

    /**
     * Count transactions by type.
     */
    public Long countByType(String transactionType) {
        try {
            TransactionType type = TransactionType.valueOf(transactionType);
            return transactionRepository.countByTransactionType(type);
        } catch (IllegalArgumentException e) {
            throw new InvalidInputException("Invalid transaction type: " + transactionType);
        }
    }

    /**
     * Update a transaction.
     */
    public TransactionDTO updateTransaction(Long id, TransactionDTO transactionDTO) {
        validateTransactionDTO(transactionDTO);

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", "id", id));

        transaction.setTransactionType(TransactionType.valueOf(transactionDTO.getTransactionType()));
        transaction.setQuantity(transactionDTO.getQuantity());
        transaction.setPrice(transactionDTO.getPrice());
        transaction.setTransactionDate(transactionDTO.getTransactionDate());
        transaction.setNotes(transactionDTO.getNotes());

        Transaction updated = transactionRepository.save(transaction);
        return convertEntityToDTO(updated);
    }

    /**
     * Delete a transaction.
     */
    public void deleteTransaction(Long id) {
        if (!transactionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Transaction", "id", id);
        }
        transactionRepository.deleteById(id);
    }

    /**
     * Validate transaction DTO.
     */
    private void validateTransactionDTO(TransactionDTO dto) {
        if (dto.getHoldingId() == null) {
            throw new InvalidInputException("Holding ID is required");
        }
        if (dto.getTransactionType() == null || dto.getTransactionType().isEmpty()) {
            throw new InvalidInputException("Transaction type is required");
        }
        if (dto.getQuantity() == null || dto.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidInputException("Quantity must be greater than 0");
        }
        if (dto.getPrice() == null || dto.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidInputException("Price must be greater than 0");
        }
        if (dto.getTransactionDate() == null) {
            throw new InvalidInputException("Transaction date is required");
        }
    }

    /**
     * Convert Transaction entity to DTO.
     */
    private TransactionDTO convertEntityToDTO(Transaction transaction) {
        Holding holding = transaction.getHolding();
        return TransactionDTO.builder()
                .id(transaction.getId())
                .holdingId(holding.getId())
                .ticker(holding.getTicker())
                .assetName(holding.getAssetName())
                .transactionType(transaction.getTransactionType().name())
                .quantity(transaction.getQuantity())
                .price(transaction.getPrice())
                .transactionDate(transaction.getTransactionDate())
                .transactionValue(transaction.calculateTransactionValue())
                .notes(transaction.getNotes())
                .createdAt(transaction.getCreatedAt())
                .updatedAt(transaction.getUpdatedAt())
                .build();
    }
}
