-- =========================================================
-- DEVFOLIO DATABASE INITIALIZATION SCRIPT
-- This script creates the initial database and schema
-- =========================================================

-- Create the database if it doesn't exist
CREATE DATABASE IF NOT EXISTS devfolio_db;
USE devfolio_db;

-- Create the holdings table
CREATE TABLE IF NOT EXISTS holdings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticker VARCHAR(10) NOT NULL UNIQUE,
    asset_name VARCHAR(255) NOT NULL,
    asset_type VARCHAR(50) NOT NULL,
    quantity DECIMAL(19,4) NOT NULL,
    buy_price DECIMAL(19,4) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_ticker (ticker),
    INDEX idx_asset_type (asset_type),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create transactions table for transaction history
CREATE TABLE IF NOT EXISTS transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    holding_id BIGINT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL, -- BUY, SELL, DIVIDEND, ADJUSTMENT
    quantity DECIMAL(19,4) NOT NULL,
    price DECIMAL(19,4) NOT NULL,
    transaction_date TIMESTAMP NOT NULL,
    notes VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (holding_id) REFERENCES holdings(id) ON DELETE CASCADE,
    INDEX idx_holding_id (holding_id),
    INDEX idx_transaction_date (transaction_date),
    INDEX idx_transaction_type (transaction_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create price history table for real-time price tracking
CREATE TABLE IF NOT EXISTS price_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    holding_id BIGINT NOT NULL,
    current_price DECIMAL(19,4) NOT NULL,
    price_date TIMESTAMP NOT NULL,
    price_change DECIMAL(19,4),
    price_change_percent DECIMAL(8,4),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (holding_id) REFERENCES holdings(id) ON DELETE CASCADE,
    INDEX idx_holding_id (holding_id),
    INDEX idx_price_date (price_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create performance metrics table
CREATE TABLE IF NOT EXISTS performance_metrics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    holding_id BIGINT NOT NULL,
    total_return DECIMAL(19,4),
    total_return_percent DECIMAL(8,4),
    unrealized_gain DECIMAL(19,4),
    realized_gain DECIMAL(19,4),
    annual_return_percent DECIMAL(8,4),
    ytd_return_percent DECIMAL(8,4),
    calculated_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (holding_id) REFERENCES holdings(id) ON DELETE CASCADE,
    INDEX idx_holding_id (holding_id),
    INDEX idx_calculated_at (calculated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create portfolio performance table
CREATE TABLE IF NOT EXISTS portfolio_performance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    portfolio_total_value DECIMAL(19,4),
    portfolio_total_return DECIMAL(19,4),
    portfolio_total_return_percent DECIMAL(8,4),
    unrealized_gain DECIMAL(19,4),
    realized_gain DECIMAL(19,4),
    annual_return_percent DECIMAL(8,4),
    ytd_return_percent DECIMAL(8,4),
    calculated_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_calculated_at (calculated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create risk metrics table
CREATE TABLE IF NOT EXISTS risk_metrics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    holding_id BIGINT,
    volatility DECIMAL(8,6),
    daily_volatility DECIMAL(8,6),
    annual_volatility DECIMAL(8,6),
    value_at_risk_95 DECIMAL(19,4),
    value_at_risk_99 DECIMAL(19,4),
    sharpe_ratio DECIMAL(8,4),
    beta DECIMAL(8,4),
    calculated_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (holding_id) REFERENCES holdings(id) ON DELETE CASCADE,
    INDEX idx_holding_id (holding_id),
    INDEX idx_calculated_at (calculated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create reports table
CREATE TABLE IF NOT EXISTS reports (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    report_type VARCHAR(50) NOT NULL, -- PERFORMANCE, TRANSACTION, RISK, PORTFOLIO_SUMMARY
    report_name VARCHAR(255) NOT NULL,
    report_format VARCHAR(20) NOT NULL, -- PDF, EXCEL, JSON
    file_path VARCHAR(500),
    generated_by VARCHAR(255),
    generated_at TIMESTAMP NOT NULL,
    period_start_date DATE,
    period_end_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_report_type (report_type),
    INDEX idx_generated_at (generated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create asset allocation table
CREATE TABLE IF NOT EXISTS asset_allocation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    asset_type VARCHAR(50) NOT NULL,
    allocation_value DECIMAL(19,4),
    allocation_percent DECIMAL(8,4),
    holding_count INT,
    calculated_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_asset_type (asset_type),
    INDEX idx_calculated_at (calculated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insert sample data (optional)
INSERT INTO holdings (ticker, asset_name, asset_type, quantity, buy_price) VALUES
('AAPL', 'Apple Inc.', 'STOCK', 10.5000, 150.25),
('GOOGL', 'Alphabet Inc.', 'STOCK', 5.2500, 2800.75),
('TSLA', 'Tesla Inc.', 'STOCK', 8.7500, 850.50),
('US10Y', '10-Year US Treasury Bond', 'BOND', 20.0000, 1000.00),
('CASH', 'Cash Reserve', 'CASH', 50000.0000, 1.00);
