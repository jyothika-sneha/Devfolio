// ===================================
// DEVFOLIO - FRONTEND APPLICATION
// ===================================

// Configuration
const API_BASE_URL = 'http://localhost:8080/api';

// Global state
let portfolioData = {};
let holdingsData = [];
let transactionsData = [];
let chartsInstances = {};

// ===================================
// INITIALIZATION
// ===================================

document.addEventListener('DOMContentLoaded', function() {
    console.log('Devfolio Application Initialized');
    initializeApp();
});

async function initializeApp() {
    try {
        showLoading(true);
        await loadDashboard();
        await loadHoldings();
        await loadTransactions();
        await loadAnalytics();
        await loadRiskMetrics();
        showLoading(false);
    } catch (error) {
        console.error('Error initializing app:', error);
        showError('Failed to initialize application');
        showLoading(false);
    }
}

// ===================================
// DASHBOARD FUNCTIONS
// ===================================

async function loadDashboard() {
    try {
        // Load portfolio analytics
        const response = await fetch(`${API_BASE_URL}/performance/portfolio`);
        const data = await response.json();

        if (data.status === 'SUCCESS') {
            portfolioData = data.data;
            updateDashboardUI();
        }
    } catch (error) {
        console.error('Error loading dashboard:', error);
    }
}

function updateDashboardUI() {
    // Update portfolio cards
    document.getElementById('portfolioValue').textContent =
        formatCurrency(portfolioData.totalPortfolioValue);
    document.getElementById('totalInvested').textContent =
        formatCurrency(portfolioData.totalInvested);
    document.getElementById('portfolioGain').textContent =
        formatPercentage(portfolioData.totalGainPercent);
    document.getElementById('totalHoldings').textContent =
        portfolioData.totalHoldings || 0;

    // Update performance metrics
    document.getElementById('annualReturn').textContent =
        formatPercentage(portfolioData.annualReturnPercent);
    document.getElementById('ytdReturn').textContent =
        formatPercentage(portfolioData.ytdReturnPercent);
    document.getElementById('unrealizedGain').textContent =
        formatCurrency(portfolioData.unrealizedGain);
}

// ===================================
// HOLDINGS FUNCTIONS
// ===================================

async function loadHoldings() {
    try {
        const response = await fetch(`${API_BASE_URL}/holdings`);
        const data = await response.json();

        if (data.status === 'SUCCESS') {
            holdingsData = data.data;
            updateHoldingsTable();
        }
    } catch (error) {
        console.error('Error loading holdings:', error);
    }
}

function updateHoldingsTable() {
    const tbody = document.getElementById('holdingsTableBody');
    tbody.innerHTML = '';

    if (holdingsData.length === 0) {
        tbody.innerHTML = '<tr><td colspan="10" class="text-center text-muted">No holdings found</td></tr>';
        return;
    }

    holdingsData.forEach(holding => {
        const row = document.createElement('tr');
        const gainLoss = (holding.currentValue || 0) - (holding.totalInvested || 0);
        const gainPercent = holding.totalInvested > 0
            ? (gainLoss / holding.totalInvested * 100).toFixed(2)
            : 0;

        const gainClass = gainLoss >= 0 ? 'text-success' : 'text-danger';

        row.innerHTML = `
            <td><strong>${holding.ticker}</strong></td>
            <td>${holding.assetName}</td>
            <td><span class="badge bg-info">${holding.assetType}</span></td>
            <td>${formatNumber(holding.quantity)}</td>
            <td>${formatCurrency(holding.buyPrice)}</td>
            <td>${formatCurrency(holding.currentPrice || holding.buyPrice)}</td>
            <td>${formatCurrency(holding.currentValue || holding.totalInvested)}</td>
            <td class="${gainClass}">${formatCurrency(gainLoss)}</td>
            <td class="${gainClass}">${gainPercent}%</td>
            <td>
                <button class="btn btn-sm btn-primary" onclick="editHolding(${holding.id})">
                    <i class="bi bi-pencil"></i>
                </button>
                <button class="btn btn-sm btn-danger" onclick="deleteHolding(${holding.id})">
                    <i class="bi bi-trash"></i>
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

async function submitAddHolding() {
    try {
        const holding = {
            ticker: document.getElementById('ticker').value,
            assetName: document.getElementById('assetName').value,
            assetType: document.getElementById('assetType').value,
            quantity: parseFloat(document.getElementById('quantity').value),
            buyPrice: parseFloat(document.getElementById('buyPrice').value)
        };

        showLoading(true);
        const response = await fetch(`${API_BASE_URL}/holdings`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(holding)
        });

        const data = await response.json();
        showLoading(false);

        if (data.status === 'SUCCESS') {
            showSuccess('Holding added successfully!');
            document.getElementById('addHoldingForm').reset();
            bootstrap.Modal.getInstance(document.getElementById('addHoldingModal')).hide();
            await loadHoldings();
            await loadDashboard();
        } else {
            showError(data.message || 'Failed to add holding');
        }
    } catch (error) {
        showLoading(false);
        showError('Error adding holding: ' + error.message);
    }
}

async function deleteHolding(id) {
    if (!confirm('Are you sure you want to delete this holding?')) return;

    try {
        showLoading(true);
        const response = await fetch(`${API_BASE_URL}/holdings/${id}`, {
            method: 'DELETE'
        });

        const data = await response.json();
        showLoading(false);

        if (data.status === 'SUCCESS') {
            showSuccess('Holding deleted successfully!');
            await loadHoldings();
            await loadDashboard();
        } else {
            showError(data.message || 'Failed to delete holding');
        }
    } catch (error) {
        showLoading(false);
        showError('Error deleting holding: ' + error.message);
    }
}

// ===================================
// ANALYTICS FUNCTIONS
// ===================================

async function loadAnalytics() {
    try {
        const response = await fetch(`${API_BASE_URL}/performance/portfolio`);
        const data = await response.json();

        if (data.status === 'SUCCESS') {
            renderAssetAllocationChart(data.data.assetAllocation);
            renderPerformanceChart();
        }
    } catch (error) {
        console.error('Error loading analytics:', error);
    }
}

function renderAssetAllocationChart(allocation) {
    const ctx = document.getElementById('assetAllocationChart').getContext('2d');

    if (chartsInstances.assetAllocation) {
        chartsInstances.assetAllocation.destroy();
    }

    const labels = Object.keys(allocation || {});
    const values = Object.values(allocation || {});

    chartsInstances.assetAllocation = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: labels,
            datasets: [{
                data: values,
                backgroundColor: [
                    '#0d6efd',
                    '#28a745',
                    '#ffc107',
                    '#dc3545',
                    '#17a2b8'
                ]
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: true,
            plugins: {
                legend: {
                    position: 'bottom'
                }
            }
        }
    });
}

function renderPerformanceChart() {
    const ctx = document.getElementById('performanceChart').getContext('2d');

    if (chartsInstances.performance) {
        chartsInstances.performance.destroy();
    }

    chartsInstances.performance = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: ['Annual Return', 'YTD Return', 'Total Return'],
            datasets: [{
                label: 'Returns (%)',
                data: [
                    portfolioData.annualReturnPercent || 0,
                    portfolioData.ytdReturnPercent || 0,
                    portfolioData.totalGainPercent || 0
                ],
                backgroundColor: [
                    '#0d6efd',
                    '#28a745',
                    '#17a2b8'
                ]
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: true,
            scales: {
                y: {
                    beginAtZero: true
                }
            }
        }
    });
}

// ===================================
// RISK ANALYSIS FUNCTIONS
// ===================================

async function loadRiskMetrics() {
    try {
        const response = await fetch(`${API_BASE_URL}/risk/portfolio`);
        const data = await response.json();

        if (data.status === 'SUCCESS') {
            updateRiskUI(data.data);
            renderRiskChart(data.data);
        }
    } catch (error) {
        console.error('Error loading risk metrics:', error);
    }
}

function updateRiskUI(risk) {
    document.getElementById('volatility').textContent =
        formatPercentage(risk.annualVolatility) || '--';
    document.getElementById('sharpeRatio').textContent =
        formatNumber(risk.sharpeRatio) || '--';
    document.getElementById('var95').textContent =
        formatCurrency(risk.valueAtRisk95) || '--';
    document.getElementById('var99').textContent =
        formatCurrency(risk.valueAtRisk99) || '--';
    document.getElementById('portfolioRisk').textContent =
        risk.riskLevel || '--';
}

function renderRiskChart(risk) {
    const ctx = document.getElementById('riskChart').getContext('2d');

    if (chartsInstances.risk) {
        chartsInstances.risk.destroy();
    }

    chartsInstances.risk = new Chart(ctx, {
        type: 'radar',
        data: {
            labels: ['Volatility', 'Sharpe Ratio', 'Beta'],
            datasets: [{
                label: 'Risk Metrics',
                data: [
                    Math.min((risk.annualVolatility || 0) * 100, 100),
                    Math.min((risk.sharpeRatio || 0) * 100, 100),
                    Math.min((risk.beta || 0) * 50, 100)
                ],
                borderColor: '#dc3545',
                backgroundColor: 'rgba(220, 53, 69, 0.1)'
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: true,
            scales: {
                r: {
                    beginAtZero: true,
                    max: 100
                }
            }
        }
    });
}

// ===================================
// TRANSACTIONS FUNCTIONS
// ===================================

async function loadTransactions() {
    try {
        const response = await fetch(`${API_BASE_URL}/transactions?page=0&size=100`);
        const data = await response.json();

        if (data.status === 'SUCCESS') {
            transactionsData = data.data.content || [];
            updateTransactionsTable();
        }
    } catch (error) {
        console.error('Error loading transactions:', error);
    }
}

function updateTransactionsTable() {
    const tbody = document.getElementById('transactionsTableBody');
    tbody.innerHTML = '';

    if (transactionsData.length === 0) {
        tbody.innerHTML = '<tr><td colspan="8" class="text-center text-muted">No transactions found</td></tr>';
        return;
    }

    transactionsData.forEach(transaction => {
        const row = document.createElement('tr');
        const date = new Date(transaction.transactionDate).toLocaleDateString();

        row.innerHTML = `
            <td>${date}</td>
            <td><span class="badge bg-primary">${transaction.transactionType}</span></td>
            <td><strong>${transaction.ticker}</strong></td>
            <td>${transaction.assetName}</td>
            <td>${formatNumber(transaction.quantity)}</td>
            <td>${formatCurrency(transaction.price)}</td>
            <td>${formatCurrency(transaction.transactionValue)}</td>
            <td>${transaction.notes || '-'}</td>
        `;
        tbody.appendChild(row);
    });
}

async function filterTransactions() {
    try {
        const startDate = document.getElementById('transactionStartDate').value;
        const endDate = document.getElementById('transactionEndDate').value;
        const type = document.getElementById('transactionTypeFilter').value;

        let url = `${API_BASE_URL}/transactions?page=0&size=100`;

        if (startDate && endDate) {
            url = `${API_BASE_URL}/transactions/date-range?startDate=${startDate}&endDate=${endDate}`;
        }

        showLoading(true);
        const response = await fetch(url);
        const data = await response.json();
        showLoading(false);

        if (data.status === 'SUCCESS') {
            let filtered = data.data.content || data.data;

            if (type) {
                filtered = filtered.filter(t => t.transactionType === type);
            }

            transactionsData = filtered;
            updateTransactionsTable();
        }
    } catch (error) {
        showLoading(false);
        showError('Error filtering transactions: ' + error.message);
    }
}

// ===================================
// REPORTS FUNCTIONS
// ===================================

async function generatePortfolioReport() {
    const startDate = document.getElementById('reportStartDate').value;
    const endDate = document.getElementById('reportEndDate').value;

    if (!startDate || !endDate) {
        showError('Please select both start and end dates');
        return;
    }

    try {
        showLoading(true);
        const response = await fetch(
            `${API_BASE_URL}/reports/portfolio?startDate=${startDate}&endDate=${endDate}`
        );
        const data = await response.json();
        showLoading(false);

        if (data.status === 'SUCCESS') {
            showSuccess('Portfolio report generated successfully!');
            downloadReport(data.data);
        }
    } catch (error) {
        showLoading(false);
        showError('Error generating report: ' + error.message);
    }
}

async function generatePerformanceReport() {
    const startDate = document.getElementById('reportStartDate').value;
    const endDate = document.getElementById('reportEndDate').value;

    if (!startDate || !endDate) {
        showError('Please select both start and end dates');
        return;
    }

    try {
        showLoading(true);
        const response = await fetch(
            `${API_BASE_URL}/reports/performance?startDate=${startDate}&endDate=${endDate}`
        );
        const data = await response.json();
        showLoading(false);

        if (data.status === 'SUCCESS') {
            showSuccess('Performance report generated successfully!');
            downloadReport(data.data);
        }
    } catch (error) {
        showLoading(false);
        showError('Error generating report: ' + error.message);
    }
}

async function generateRiskReport() {
    const startDate = document.getElementById('reportStartDate').value;
    const endDate = document.getElementById('reportEndDate').value;

    if (!startDate || !endDate) {
        showError('Please select both start and end dates');
        return;
    }

    try {
        showLoading(true);
        const response = await fetch(
            `${API_BASE_URL}/reports/risk?startDate=${startDate}&endDate=${endDate}`
        );
        const data = await response.json();
        showLoading(false);

        if (data.status === 'SUCCESS') {
            showSuccess('Risk report generated successfully!');
            downloadReport(data.data);
        }
    } catch (error) {
        showLoading(false);
        showError('Error generating report: ' + error.message);
    }
}

async function generateTransactionReport() {
    const startDate = document.getElementById('reportStartDate').value;
    const endDate = document.getElementById('reportEndDate').value;

    if (!startDate || !endDate) {
        showError('Please select both start and end dates');
        return;
    }

    try {
        showLoading(true);
        const response = await fetch(
            `${API_BASE_URL}/reports/transactions?startDate=${startDate}&endDate=${endDate}`
        );
        const data = await response.json();
        showLoading(false);

        if (data.status === 'SUCCESS') {
            showSuccess('Transaction report generated successfully!');
            downloadReport(data.data);
        }
    } catch (error) {
        showLoading(false);
        showError('Error generating report: ' + error.message);
    }
}

function downloadReport(reportData) {
    const element = document.createElement('a');
    element.setAttribute('href', 'data:text/plain;charset=utf-8,' +
        encodeURIComponent(JSON.stringify(reportData, null, 2)));
    element.setAttribute('download', `report-${Date.now()}.json`);
    element.style.display = 'none';
    document.body.appendChild(element);
    element.click();
    document.body.removeChild(element);
}

// ===================================
// REFRESH FUNCTIONS
// ===================================

async function refreshDashboard() {
    try {
        showLoading(true);
        await loadDashboard();
        await loadHoldings();
        await loadAnalytics();
        showLoading(false);
        showSuccess('Dashboard refreshed successfully!');
    } catch (error) {
        showLoading(false);
        showError('Error refreshing dashboard: ' + error.message);
    }
}

async function updatePrices() {
    try {
        showLoading(true);
        const response = await fetch(`${API_BASE_URL}/prices/simulate-all`, {
            method: 'POST'
        });
        const data = await response.json();
        showLoading(false);

        if (data.status === 'SUCCESS') {
            showSuccess('Prices updated successfully!');
            await loadDashboard();
            await loadHoldings();
            await loadAnalytics();
        }
    } catch (error) {
        showLoading(false);
        showError('Error updating prices: ' + error.message);
    }
}

async function generateReport() {
    // Set today's date
    const today = new Date().toISOString().split('T')[0];
    const firstDay = new Date(new Date().getFullYear(), 0, 1).toISOString().split('T')[0];

    document.getElementById('reportStartDate').value = firstDay;
    document.getElementById('reportEndDate').value = today;

    // Scroll to reports section
    document.getElementById('reports').scrollIntoView({ behavior: 'smooth' });
}

// ===================================
// UTILITY FUNCTIONS
// ===================================

function formatCurrency(value) {
    if (!value && value !== 0) return '$0.00';
    return new Intl.NumberFormat('en-US', {
        style: 'currency',
        currency: 'USD'
    }).format(value);
}

function formatPercentage(value) {
    if (!value && value !== 0) return '0%';
    return (parseFloat(value) || 0).toFixed(2) + '%';
}

function formatNumber(value) {
    if (!value && value !== 0) return '0';
    return parseFloat(value).toFixed(4);
}

function showLoading(show) {
    const spinner = document.getElementById('loadingSpinner');
    if (show) {
        spinner.style.display = 'flex';
    } else {
        spinner.style.display = 'none';
    }
}

function showSuccess(message) {
    showNotification(message, 'success');
}

function showError(message) {
    showNotification(message, 'danger');
}

function showWarning(message) {
    showNotification(message, 'warning');
}

function showNotification(message, type) {
    const alertClass = `alert alert-${type} alert-dismissible fade show`;
    const alertHTML = `
        <div class="${alertClass}" role="alert">
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    `;

    const alertContainer = document.createElement('div');
    alertContainer.innerHTML = alertHTML;
    alertContainer.style.position = 'fixed';
    alertContainer.style.top = '80px';
    alertContainer.style.right = '20px';
    alertContainer.style.zIndex = '9998';
    alertContainer.style.minWidth = '300px';

    document.body.appendChild(alertContainer);

    setTimeout(() => {
        alertContainer.remove();
    }, 5000);
}

// ===================================
// EVENT LISTENERS
// ===================================

document.addEventListener('keydown', function(event) {
    // Ctrl/Cmd + R to refresh
    if ((event.ctrlKey || event.metaKey) && event.key === 'r') {
        event.preventDefault();
        refreshDashboard();
    }
});

console.log('Devfolio App Loaded Successfully');
