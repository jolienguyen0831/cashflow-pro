package com.pluralsight;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class CashFlowApp {
    public static Scanner input = new Scanner(System.in);
    public static LocalDate now = LocalDate.now();
    static ArrayList<AccountTransaction> transactions = new ArrayList<>();

    public static void main(String[] args) throws InterruptedException {
        readFile();
        System.out.println("""
                ========================================
                        CASHFLOW MANAGEMENT SYSTEM
                ----------------------------------------
                           • Add Deposits
                           • Record Payments
                           • View Ledger Reports
                           • Search Transactions
                ----------------------------------------
                          Welcome & Get Started!
                ========================================
                """);
        boolean isRunning = true;
        while (isRunning) {
            System.out.print("""
                    \n HOME SCREEN
                    D. Add Deposit
                    P. Make Payment (Debit)
                    L. Ledger
                    X. Exit
                    Please enter your choice: \s""");
            String choice = readString();
            switch (choice) {
                case "d" -> runDepositScreen();
                case "p" -> runPaymentScreen();
                case "l" -> displayLedgerScreen();
                case "x" -> isRunning = false;
                default -> System.out.println("Invalid input. Please re-enter!");
            }
        }
    }

    private static void runDepositScreen() throws InterruptedException {
        boolean isInDeposit = true;
        while (isInDeposit) {
            System.out.print("""
                    \n DEPOSIT SCREEN
                    E. Enter deposit information
                    H. Return to homescreen
                    Please enter your choice: \s""");
            String choice = readString();
            switch (choice) {
                case "e" -> enterDeposit();
                case "h" -> isInDeposit = false;
                default -> {
                    System.out.println("Invalid input. Please re-enter!");
                    Thread.sleep(3000);
                }
            }
        }
    }

    private static void runPaymentScreen() throws InterruptedException {
        boolean isInPayment = true;
        while (isInPayment) {
            System.out.print("""
                    \n PAYMENT SCREEN
                    E. Enter expense information
                    H. Return to homescreen
                    Please enter you choice: \s""");
            String choice = readString();
            switch (choice) {
                case "e" -> enterPayment();
                case "h" -> isInPayment = false;
                default -> {
                    System.out.println("Invalid input. Please re-enter!");
                    Thread.sleep(3000);
                }
            }
        }
    }

    private static void displayLedgerScreen() throws InterruptedException {
        boolean isInLedger = true;
        while (isInLedger) {
            System.out.print("""
                    \n LEDGER SCREEN
                    A. All
                    D. Deposit
                    P. Payment
                    R. Report
                    H. Return to homescreen
                    Please enter your choice: \s""");
            String choice = readString();
            switch (choice) {
                case "a" -> displayAllEntries();
                case "d" -> displayDepositEntries();
                case "p" -> displayPaymentEntries();
                case "r" -> displayReportScreen();
                case "h" -> isInLedger = false;
                default -> {
                    System.out.println("Invalid input. Please re-enter!");
                    Thread.sleep(3000);
                }
            }
        }
    }

    //read user input
    public static String readString() {
        return input.nextLine().trim().toLowerCase();
    }

    private static void enterTransaction(boolean isPayment) {
        boolean isCorrect = false;
        while (!isCorrect) {
            System.out.print("\nPlease enter amount: ");
            double amount = input.nextDouble();
            input.nextLine();
            //prevent zero/ negative input
            if (amount <= 0) {
                System.out.println("Invalid amount. Must be greater than 0.");
                continue;
            }
            //ensure payments are always negative
            if (isPayment) {
                amount = -Math.abs(amount);
            }
            System.out.print("Enter description: ");
            String description = readString();
            System.out.print("Enter vendor:  ");
            String vendor = readString();
            LocalDate date = null;
            //loop until valid or skip
            while (date == null) {
                System.out.print("Enter date (yyyy-MM-dd) or press Enter for today: ");
                String dateInput = readString();
                //if user hit Enter, it will be now
                if (dateInput.isEmpty()) {
                    date = now;
                    break;
                }
                date = parseDate(dateInput);
                if (date == null) {
                    System.out.println("Invalid input. Please use yyyy-MM-dd.");
                }
            }
            //display if isPayment true for spend and false for deposit
            if (isPayment) {
                System.out.printf("%nSpend $%s %s from %s on %s%n", amount, description, vendor, date);
            } else {
                System.out.printf("%nDeposit $%s %s from %s on %s%n", amount, description, vendor, date);
            }
            System.out.println("Please confirm if the information if correct.(yes/no)");

            String confirmation = readString();
            //check confirmation before write to file
            if (confirmation.equalsIgnoreCase("Yes") || confirmation.equalsIgnoreCase("Y")) {
                isCorrect = true;
                writeAction(date, amount, description, vendor);
            } else {
                System.out.println("Let's re-enter the information");
            }
        }
    }

    private static void enterDeposit() {
        enterTransaction(false);
    }

    private static void enterPayment() {
        enterTransaction(true);
    }

    private static void writeAction(LocalDate date, double amount, String description, String vendor) {
        try {
            FileWriter writer = new FileWriter("transactions.csv", true);
            BufferedWriter bufferedWriter = new BufferedWriter(writer);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd|HH:mm:ss");
            //combine user date and current time
            LocalDateTime localDateTime = LocalDateTime.of(date, LocalTime.now());
            String formattedTime = localDateTime.format(formatter);
            bufferedWriter.write(formattedTime + "|" + description + "|" + vendor + "|" + amount);
            bufferedWriter.newLine();
            AccountTransaction currentTransaction = new AccountTransaction();
            currentTransaction.setDate(localDateTime.toLocalDate());
            currentTransaction.setTime(localDateTime.toLocalTime());
            currentTransaction.setDescription(description);
            currentTransaction.setVendor(vendor);
            currentTransaction.setAmount(amount);

            transactions.add(currentTransaction);
            //keep list sorted after every transaction added
            sortTransactions();

            System.out.println("Successfully saved to the system!");
            bufferedWriter.close();
        } catch (IOException e) {
            System.out.println("ERROR: An unexpected error occurred");
            e.printStackTrace();
        }
    }

    private static void displayAllEntries() {
        printHeadLine();
        for (AccountTransaction t : transactions) {
            printTransactions(t);
        }
    }

    private static void printTransactions(AccountTransaction t) {
        String bold = "\033[1m";
        String reset = "\033[0m";
        String type;
        if (t.getAmount() < 0) {
            type = "PAYMENT";
            // payment to bold
            System.out.printf(bold + "%-12s %-10s %-20s %-20s %10s %-10s%n" + reset,
                    t.getDate(),
                    t.getTime(),
                    t.getDescription(),
                    t.getVendor(),
                    t.getAmount(),
                    type);
        } else {
            type = "DEPOSIT";
            // normal deposit
            System.out.printf("%-12s %-10s %-20s %-20s %10s %-10s%n",
                    t.getDate(),
                    t.getTime(),
                    t.getDescription(),
                    t.getVendor(),
                    t.getAmount(),
                    type);
        }

    }

    private static void printHeadLine() {
        System.out.println("-".repeat(100));
        System.out.printf("%-12s %-10s %-20s %-20s %10s %-10s%n",
                "Date", "Time", "Description", "Vendor", "Amount", "Type");
        System.out.println("-".repeat(100));
    }

    private static void readFile() {
        transactions.clear();
        try {
            FileReader fileReader = new FileReader("transactions.csv");
            BufferedReader bufferedReader = new BufferedReader(fileReader);
            bufferedReader.readLine();
            String line;

            while ((line = bufferedReader.readLine()) != null) {
                String[] tokens = line.split("\\|");
                AccountTransaction currentTransaction = new AccountTransaction();
                currentTransaction.setDate(LocalDate.parse(tokens[0]));
                currentTransaction.setTime(LocalTime.parse(tokens[1]));
                currentTransaction.setDescription(tokens[2]);
                currentTransaction.setVendor(tokens[3]);
                currentTransaction.setAmount(Double.parseDouble(tokens[4]));
                transactions.add(currentTransaction);
            }
            bufferedReader.close();
            sortTransactions();
        } catch (IOException e) {
            System.out.println("Error reading the transactions from the file.");
            e.printStackTrace();
        }
    }
    //sort newest to oldest transaction
    private static void sortTransactions() {
        Comparator<AccountTransaction> dateComparator = Comparator.comparing(AccountTransaction::getDate)
                .thenComparing(AccountTransaction::getTime).reversed();
        transactions.sort(dateComparator);
    }

    private static void displayDepositEntries() {
        printHeadLine();
        for (AccountTransaction t : transactions) {
            if (t.getAmount() > 0) {
                printTransactions(t);
            }
        }
    }

    private static void displayPaymentEntries() {
        printHeadLine();
        for (AccountTransaction t : transactions) {
            if (t.getAmount() < 0) {
                printTransactions(t);
            }
        }
    }

    private static void displayReportScreen() throws InterruptedException {
        boolean isInReportScreen = true;
        while (isInReportScreen) {
            System.out.print("""
                    \n REPORT SCREEN
                    1. Month to Date
                    2. Previous Month
                    3. Year to Date
                    4. Previous Year
                    5. Search by Vendor
                    6. Custom Search
                    0. Back
                    Please enter your choice: \s""");
            String choiceInput = readString();
            switch (choiceInput) {
                case "1" -> searchMonthToDate();
                case "2" -> searchPreviousMonth();
                case "3" -> searchYearToDate();
                case "4" -> searchPreviousYear();
                case "5" -> searchByVendor();
                case "6" -> searchByUserValues();
                case "0" -> isInReportScreen = false;
                default -> {
                    System.out.println("Invalid Input. Please re-enter");
                    Thread.sleep(3000);
                }
            }
        }
    }

    private static void searchMonthToDate() {
        double deposit = 0;
        double expense = 0;
        LocalDate startOfMonth = now.withDayOfMonth(1);
        System.out.println(" ".repeat(35) + "MONTH TO DATE REPORT");
        System.out.println("-".repeat(100));
        printHeadLine();
        for (AccountTransaction t : transactions) {
            if (!t.getDate().isBefore(startOfMonth)) {
                printTransactions(t);
                if (t.getAmount() > 0) {
                    deposit += t.getAmount();
                } else {
                    expense += t.getAmount();
                }
            }
        }
        System.out.printf("\nMonth to date(MTD) deposit: $%.2f%n", deposit);
        System.out.printf("Month to date(MTD) expense: $%.2f%n", expense);
        System.out.printf("Month to date(MTD) balance: $%.2f%n", deposit + expense);
    }

    private static void searchPreviousMonth() {
        double deposit = 0;
        double expense = 0;
        LocalDate startPreviousMonth = now.minusMonths(1).withDayOfMonth(1);
        LocalDate endPreviousMonth = startPreviousMonth.withDayOfMonth(startPreviousMonth.lengthOfMonth());

        System.out.println(" ".repeat(35) + "PREVIOUS MONTH REPORT");
        System.out.println("-".repeat(100));
        printHeadLine();
        for (AccountTransaction t : transactions) {
            if (!t.getDate().isBefore(startPreviousMonth) && !t.getDate().isAfter(endPreviousMonth)) {
                printTransactions(t);
                if (t.getAmount() > 0) {
                    deposit += t.getAmount();
                } else {
                    expense += t.getAmount();
                }
            }
        }
        System.out.printf("\nPrevious month deposit: $%.2f%n", deposit);
        System.out.printf("Previous month expense: $%.2f%n", expense);
        System.out.printf("Previous month balance: $%.2f%n", deposit + expense);
    }

    private static void searchYearToDate() {
        double deposit = 0;
        double expense = 0;
        LocalDate startYear = now.withDayOfYear(1);
        LocalDate endYear = now;
        System.out.println(" ".repeat(35) + "YEAR TO DATE REPORT");
        System.out.println("-".repeat(100));
        printHeadLine();
        for (AccountTransaction t : transactions) {
            if (!t.getDate().isBefore(startYear) && !t.getDate().isAfter(endYear)) {
                printTransactions(t);
                if (t.getAmount() > 0) {
                    deposit += t.getAmount();
                } else {
                    expense += t.getAmount();
                }
            }
        }
        System.out.printf("\nYear to Date(YTD) deposit: $%.2f%n", deposit);
        System.out.printf("Year to Date(YTD) expense: $%.2f%n", expense);
        System.out.printf("Year to Date(YTD) balance: $%.2f%n", deposit + expense);
    }

    private static void searchPreviousYear() {
        LocalDate startPreviousYear = now.minusYears(1).withDayOfYear(1);
        LocalDate endPreviousYear = startPreviousYear.withDayOfYear(startPreviousYear.lengthOfYear());
        double deposit = 0;
        double expense = 0;
        System.out.println(" ".repeat(35) + " PREVIOUS YEAR REPORT");
        System.out.println("-".repeat(100));
        printHeadLine();
        for (AccountTransaction t : transactions) {
            if (!t.getDate().isBefore(startPreviousYear) && !t.getDate().isAfter(endPreviousYear)) {
                printTransactions(t);
                if (t.getAmount() > 0) {
                    deposit += t.getAmount();
                } else {
                    expense += t.getAmount();
                }
            }
        }
        System.out.printf("\nPrevious year deposit: $%.2f%n", deposit);
        System.out.printf("Previous year expense: $%.2f%n", expense);
        System.out.printf("Previous year balance: $%.2f%n", deposit + expense);
    }

    private static void searchByVendor() throws InterruptedException {
        System.out.print("\nEnter vendor name: ");
        String search = readString();
        System.out.println("-".repeat(100));
        boolean found = false;

        printHeadLine();
        for (AccountTransaction t : transactions) {
            if (t.getVendor().toLowerCase().contains(search)) {
                printTransactions(t);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No matching records found.");
            Thread.sleep(5000);
        }
    }

    private static void searchByUserValues() {
        System.out.println("\n--- CUSTOM SEARCH ---");
        LocalDate startDate = null;
        LocalDate endDate = null;
        //loop until user enters valid date OR skips
        while (startDate == null) {
            System.out.print("\nStart Date (yyyy-MM-dd) or press Enter to skip: ");
            String start = readString();
            //if user presses Enter, skip filter
            if (start.isEmpty()) {
                break;
            }
            //convert String into LocalDate
            startDate = parseDate(start);
            //if parsing failed, ask user again
            if (startDate == null) {
                System.out.println("Invalid input. Please use yyyy-MM-dd.");
            }
        }
        while (endDate == null) {
            System.out.print("\nEnd Date (yyyy-MM-dd) or press Enter to skip: ");
            String end = readString();
            if (end.isEmpty()) {
                break;
            }
            endDate = parseDate(end);
            if (endDate == null) {
                System.out.println("Invalid input. Please use yyyy-MM-dd.");
            }
        }
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            System.out.println("Invalid input. Start date can't be after end date.");
            return;
        }
        System.out.print("\nEnter description or press Enter to skip: ");
        String description = readString();
        System.out.print("\nEnter vendor name or press Enter to skip: ");
        String vendor = readString();
        System.out.print("\nEnter amount or press Enter to skip: ");
        String amountInput = readString();
        double amount = 0;
        //only convert if user entered something, if not mean they skip filter
        if (!amountInput.isEmpty()) {
            amount = Double.parseDouble(amountInput);
        }
        printHeadLine();
        boolean found = false;
        for (AccountTransaction t : transactions) {
            //skip if date exists and before start date
            if (startDate != null && t.getDate().isBefore(startDate)) continue;
            //skip it date exist and after end date
            if (endDate != null && t.getDate().isAfter(endDate)) continue;
            //skip if description isn't empty and doesn't match
            if (!description.isEmpty() && !t.getDescription().toLowerCase().contains(description)) continue;
            //skip if vendor isn't empty and doesn't match
            if (!vendor.isEmpty() && !t.getVendor().toLowerCase().contains(vendor)) continue;
            //skip if amountInput was entered and doesn't match(check both payment and deposit for absolute amount
            if (!amountInput.isEmpty() && Math.abs(t.getAmount()) != amount) continue;
            printTransactions(t);
            found = true;
        }
        if (!found) {
            System.out.println("\nNo matching transactions found");
        }
    }

    private static LocalDate parseDate(String input) {
        if (input.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(input);
        } catch (Exception e) {
            return null;
        }
    }
}

