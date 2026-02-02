package org.example.devfolio.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * JPA Entity representing generated reports.
 * Tracks all generated portfolio reports including performance, transaction history, and risk analysis.
 */
@Entity
@Table(name = "reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String reportType; // PERFORMANCE, TRANSACTION, RISK, PORTFOLIO_SUMMARY

    @Column(nullable = false, length = 255)
    private String reportName;

    @Column(nullable = false, length = 20)
    private String reportFormat; // PDF, EXCEL, JSON

    @Column(length = 500)
    private String filePath;

    @Column(length = 255)
    private String generatedBy;

    @Column(nullable = false)
    private LocalDateTime generatedAt;

    @Column
    private LocalDate periodStartDate;

    @Column
    private LocalDate periodEndDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
