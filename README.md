🔗 **Repository:** [Cash Flow Pro](https://github.com/jolienguyen0831/cashflow-pro)

# 💰Cash Flow Pro Management System

## 🎯Overview
 > The Cash Flow Managing System is a Java console application that allows users to track financial transactions, including deposits and payments. Users can view transaction history, generate reports, and search using custom filters.

## 🚀 Features

### 📋 Transaction Management
- Add deposits
- Record payments
- Automatically saves transactions to a file(`transactions.csv`)

### 📊 Ledger
- View all transactions
- Filter by :
  - Deposits only
  - Payments only

  ### 📈 Reports
  - Month to Date
  - Previous Month
  - Year to Date
  - Previous Year
  - Search by Vendor
  - Custom search with
    - Date range
    - Description
    - Vendor
    - Exact amount or amount range

### 📌 Technical Highlights
- File I/O(**BufferedReader**, **BufferedWriter**) using buffered streams for read/write file
- Java Time API(**LocalDate**, **LocalTime**, **LocalDateTime**) for accurate date/time handleling
- Collections(**ArrayList**)
- Data consistency:
  - Transactions are sorted after each insertion
  - Time precision normalized
- Handling concerns:
  - Input validation:
    - Prevents negative or zero amounts for deposits
    - Ensures correct date format (**yyyy-MM-dd**)
    - Handles invalid numeric input safely
  - Business logic( filtering, calculations)
  - Data persistence

### 📂 Project Structure
- `CashFlowApp.java` -> Main application, menu navigation, and core features
- `AccountTransaction.java` -> Transaction class
- `transactions.csv` -> Stores transaction data

### ▶️ How to Run
1. Clone or download the project
2. Open the project in IntelliJ
3. Make sure `transactions.csv` exists in the project root
4. Run `CashFlowApp.java`
5. Follow on-screen prompts to interact with the system

### 🖥️ Sample Workflow
1. User selects "Add Deposit"
2. Enters amount, description, vendor, and date
3. Confirms transaction
4. System saves data and updates ledger
5. User views reports or searches transactions

### 💡 Example Use Cases
- Track personal expenses and income
- Review spending patterns over time
- Quickly search for transactions by option filters
  

## 🔮 Future Improvements
- Add graphical user interface (GUI)
- Add user authentication
- Improve search performance for large datasets
- Enable editing and deletion of existing transactions




 



