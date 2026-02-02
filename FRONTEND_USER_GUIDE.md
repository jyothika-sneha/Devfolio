# Devfolio Frontend - User Guide

**Version:** 1.0  
**Date:** January 31, 2026  
**Status:** ✅ Complete  

---

## 🎯 Welcome to Devfolio

Devfolio is a comprehensive financial portfolio management system that helps you track, analyze, and manage your investments with professional-grade analytics and reporting.

---

## 🚀 Getting Started

### 1. Access the Application
```
http://localhost:8080/
```

### 2. First Time Setup
- Click "Add Holding" button on Dashboard
- Add your first investment:
  - **Ticker:** Stock symbol (e.g., AAPL)
  - **Asset Name:** Full name (e.g., Apple Inc.)
  - **Asset Type:** STOCK, BOND, or CASH
  - **Quantity:** Amount you own
  - **Buy Price:** Price you paid per unit

### 3. Start Using
- Dashboard shows your portfolio overview
- Holdings page lists all your investments
- Analytics shows performance and allocation
- Risk Analysis displays risk metrics
- Transaction History tracks all activity
- Reports generates comprehensive analysis

---

## 📱 Main Features

### Dashboard
- **Portfolio Value:** Current total value of all holdings
- **Total Invested:** Your initial investment amount
- **Total Holdings:** Number of different assets
- **Portfolio Risk:** Overall risk level (LOW/MEDIUM/HIGH)
- **Quick Actions:** Common tasks readily accessible
- **Performance Metrics:** Annual return, YTD return, unrealized gains

### Holdings Management
- View all holdings in a sortable table
- See real-time calculations:
  - Current value (quantity × current price)
  - Gain/Loss (current value - invested amount)
  - Return percentage
- Add new holdings via modal dialog
- Delete holdings with confirmation
- Edit holdings (coming soon)

### Performance Analytics
- **Asset Allocation Chart:** Visual breakdown of your portfolio by type
- **Performance Chart:** Comparison of different return metrics
- **Annual Return:** Year-to-date performance
- **YTD Return:** Return since January 1st
- **Unrealized Gain:** Current paper gains/losses

### Risk Analysis
- **Volatility:** Measure of price fluctuation (annualized)
- **Sharpe Ratio:** Risk-adjusted return metric
- **Value at Risk (VaR):** Maximum potential loss at confidence levels:
  - 95% confidence level (1 in 20 chance of larger loss)
  - 99% confidence level (1 in 100 chance of larger loss)
- **Risk Radar Chart:** Visual representation of risk factors
- **Risk Level:** Overall portfolio risk assessment

### Transaction History
- View all portfolio transactions
- Filter by:
  - **Date Range:** Select start and end dates
  - **Transaction Type:** BUY, SELL, DIVIDEND, etc.
- See complete transaction details:
  - Date and type
  - Ticker and asset name
  - Quantity and price
  - Total transaction value
  - Notes and comments

### Reports & Exports
- **Portfolio Report:** Complete portfolio overview
- **Performance Report:** Detailed performance analysis
- **Risk Report:** Comprehensive risk assessment
- **Transaction Report:** Complete transaction history
- Select date range for each report
- Download reports as JSON format

---

## 🔧 Navigation

### Top Navigation Bar
- **Dashboard:** Home page with KPIs
- **Holdings:** Manage your investments
- **Analytics:** Performance visualization
- **Risk Analysis:** Risk metrics and charts
- **Transactions:** Transaction history
- **Reports:** Generate and export reports

### Quick Actions
- **Add Holding:** Modal to add new investment
- **Refresh Data:** Update all data from server
- **Generate Report:** Quick report generation
- **Update Prices:** Simulate price changes

---

## 💡 Tips & Tricks

### Dashboard
- Hover over cards for additional details
- Click "Refresh Data" to get latest metrics
- Portfolio metrics update automatically when holdings change

### Holdings Table
- Hover over rows to highlight
- Red text indicates losses
- Green text indicates gains
- Click delete to remove holding (requires confirmation)

### Charts
- Hover over chart elements for exact values
- Charts are responsive and mobile-friendly
- Click legend items to toggle series visibility

### Filtering
- Combine date range and type filters for precise results
- Filters reset when navigating away
- Export filtered results to JSON

### Reports
- Select date range before generating
- Reports capture data at generation time
- JSON format can be imported to other tools
- Print-friendly layout available

---

## ❓ Common Questions

### Q: How do I add a holding?
A: Click "Add Holding" button, fill in the form, and click "Add Holding" in the modal.

### Q: How are gains/losses calculated?
A: Gain/Loss = (Current Price - Buy Price) × Quantity
   Return % = Gain/Loss / (Buy Price × Quantity) × 100

### Q: What does Risk Level mean?
A: LOW: Volatility < 10%, MEDIUM: 10-30%, HIGH: > 30%

### Q: Can I edit a holding?
A: Currently you can delete and re-add. Edit feature coming soon.

### Q: How often are prices updated?
A: Click "Update Prices" to simulate new prices (demo feature).

### Q: Can I export my data?
A: Yes! Generate reports and download as JSON format.

### Q: Is my data secure?
A: All data is stored in local MySQL database. Implement authentication in production.

### Q: What's the difference between 95% and 99% VaR?
A: 95% VaR: 95% confident losses won't exceed this amount
   99% VaR: 99% confident losses won't exceed this amount

---

## 🎨 Interface Guide

### Colors & Meaning
- **Blue:** Primary actions and information
- **Green:** Positive values and success messages
- **Red:** Negative values and errors
- **Yellow:** Warnings
- **Gray:** Neutral information

### Icons
- **📊 Dashboard:** Portfolio overview
- **💼 Holdings:** Your investments
- **📈 Analytics:** Performance charts
- **⚠️ Risk:** Risk metrics
- **🕐 Transactions:** Transaction history
- **📄 Reports:** Generate reports

---

## 📱 Mobile Features

- Responsive design adapts to all screen sizes
- Touch-friendly buttons and forms
- Collapsible navigation menu
- Scrollable tables on small screens
- Full functionality on mobile devices
- Optimized for tablets and phones

---

## 🔍 Data Interpretation

### Asset Allocation
Shows what percentage of your portfolio is in each asset type:
- STOCK: Company shares
- BOND: Fixed income securities
- CASH: Cash and cash equivalents

### Performance Metrics
- **Annual Return:** Extrapolated yearly return (%)
- **YTD Return:** Return from January 1 to today (%)
- **Total Return:** Cumulative return since purchase (%)

### Risk Metrics
- **Volatility:** Standard deviation of returns (annualized)
- **Sharpe Ratio:** Return per unit of risk (higher is better)
- **Beta:** Market sensitivity (1.0 = moves with market)
- **VaR:** Dollar amount of potential loss

---

## 🆘 Troubleshooting

### Dashboard not loading?
1. Check that backend is running (port 8080)
2. Click "Refresh Data"
3. Check browser console for errors
4. Try clearing browser cache

### Charts not showing?
1. Ensure you have holdings added
2. Check that analytics data is loaded
3. Try refreshing the page
4. Check browser console for errors

### Can't add holding?
1. Verify all fields are filled
2. Check ticker is not already used
3. Ensure quantity and price are positive
4. Try refreshing and try again

### Data not updating?
1. Click "Refresh Data" button
2. Check browser console for API errors
3. Verify backend is running
4. Check database connection

### Prices not changing?
1. Click "Update Prices" button (simulates price changes)
2. This is a demo feature - in production connects to live data
3. Check that holdings exist before updating

---

## 📚 Keyboard Shortcuts

- **Ctrl/Cmd + R:** Refresh Dashboard
- **Tab:** Navigate between elements
- **Enter:** Submit forms
- **Esc:** Close modals

---

## 🔐 Data Privacy

- Data stored locally in MySQL database
- No data sent to external services
- Implement authentication for production use
- Regular backups recommended
- Use HTTPS in production

---

## 📞 Support

### Common Issues
See Troubleshooting section above

### Documentation
- API Documentation: http://localhost:8080/swagger-ui.html
- Backend Docs: See PHASE4_COMPLETE.md
- Frontend Docs: See FRONTEND_IMPLEMENTATION.md

### Backend Issues
- Check MySQL is running
- Verify database is initialized
- Check application logs

---

## ✅ Verification Checklist

After installation, verify:
- [ ] Dashboard loads with data
- [ ] Can add a holding
- [ ] Holdings appear in table
- [ ] Charts render correctly
- [ ] Can filter transactions
- [ ] Can generate reports
- [ ] Responsive on mobile
- [ ] All buttons work
- [ ] No console errors

---

## 🎯 Next Steps

1. **Add Holdings:** Build your portfolio by adding investments
2. **Monitor Performance:** Track gains/losses and returns
3. **Analyze Risk:** Review risk metrics to understand exposure
4. **Track Transactions:** Keep history of all activities
5. **Generate Reports:** Create comprehensive reports for analysis

---

## 🚀 Advanced Usage

### Creating Reports
1. Go to Reports section
2. Select date range
3. Click desired report type
4. Download JSON file
5. Import to Excel/other tools if needed

### Asset Allocation Strategy
- Monitor allocation percentages
- Rebalance when drifting from targets
- Track changes over time

### Risk Management
- Review volatility regularly
- Monitor VaR for worst-case scenarios
- Adjust allocation for desired risk level

### Performance Tracking
- Compare returns to benchmarks
- Track annual vs YTD performance
- Monitor unrealized gains/losses

---

## 📊 Example Use Cases

### Case 1: Individual Investor
- Add stock holdings
- Monitor performance
- Track allocation
- Generate annual report

### Case 2: Portfolio Manager
- Track multiple positions
- Analyze risk metrics
- Generate client reports
- Export transaction history

### Case 3: Tax Planning
- Track transaction history
- Export for tax reporting
- Analyze realized gains/losses
- Generate period reports

---

## 💪 Getting the Most Value

1. **Regular Updates:** Keep holdings current
2. **Monitor Metrics:** Check performance frequently
3. **Review Reports:** Generate periodic reports
4. **Track Changes:** Monitor allocation shifts
5. **Analyze Risk:** Stay aware of portfolio risk

---

## 📈 Performance Tips

- Diversify across asset types
- Monitor allocation regularly
- Track performance metrics
- Review risk levels
- Rebalance as needed
- Generate regular reports

---

## 📞 Getting Help

1. Check documentation in browser
2. Review API documentation at /swagger-ui.html
3. Check troubleshooting section
4. Review backend logs
5. Check database connection

---

## 🎉 You're Ready!

You now have access to a professional-grade portfolio management system. Start by:
1. Adding your investments
2. Monitoring performance
3. Analyzing risk
4. Generating reports

Enjoy managing your portfolio with Devfolio!

---

**Version:** 1.0  
**Last Updated:** January 31, 2026  
**Status:** ✅ Production Ready  

For more detailed documentation, see:
- FRONTEND_IMPLEMENTATION.md - Technical frontend guide
- PHASE4_COMPLETE.md - Backend features
- API_DOCUMENTATION.md - API reference

🎯 **Happy Investing!** 🎯
