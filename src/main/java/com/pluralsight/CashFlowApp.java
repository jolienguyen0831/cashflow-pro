package com.pluralsight;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class CashFlowApp {
    public static Scanner input = new Scanner(System.in);
    static ArrayList<AccountTransaction> transactions = new ArrayList<>();

    public static void main(String[] args) {
        readFile();
        System.out.println("""
                 ===========================================
                        CASH FLOW MANAGEMENT SYSTEM
                 ===========================================
                             • Add Deposits
                             • Record Payments
                             • View Ledger Reports
                             • Search Transactions
                 ===========================================
                         Welcome & Get Started!
                 ===========================================
                 """);
        pause(2000);
        boolean isRunning = true;
        while (isRunning) {
            System.out.println("""
                    \n
                    =============================================
                                    HOME SCREEN
                    ---------------------------------------------
                     D. Add Deposit
                     P. Make Payment (Debit)
                     L. Ledger
                     X. Exit
                    ---------------------------------------------
                     Please enter your choice:
                    =============================================""");
            String choice = readInput();
            switch (choice) {
                case "d" -> displayDepositScreen();
                case "p" -> displayPaymentScreen();
                case "l" -> displayLedgerScreen();
                case "x" -> isRunning = false;
                default -> {
                    System.out.println("Invalid input. Please re-enter!");
                    pause(2000);
                }
            }
        }
    }

    private static void pause(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void displayDepositScreen() {
        boolean inDepositScreen = true;
        while (inDepositScreen) {
            System.out.print("""
                            \n
                            DEPOSIT SCREEN
                    ===============================
                    E. Enter deposit information
                    H. Return to homescreen
                    Please enter your choice: \s""");
            String choice = readInput();
            switch (choice) {
                case "e" -> enterDeposit();
                case "h" -> inDepositScreen = false;
                default -> {
                    System.out.println("Invalid input. Please re-enter!");
                    pause(3000);
                }
            }
        }
    }

    private static void displayPaymentScreen() {
        boolean inPaymentScreen = true;
        while (inPaymentScreen) {
            System.out.print("""
                            \n
                            PAYMENT SCREEN
                    ===============================
                    E. Enter payment information
                    H. Return to homescreen
                    Please enter you choice: \s""");
            String choice = readInput();
            switch (choice) {
                case "e" -> enterPayment();
                case "h" -> inPaymentScreen = false;
                default -> {
                    System.out.println("Invalid input. Please re-enter!");
                    pause(3000);
                }
            }
        }
    }

    private static void displayLedgerScreen() {
        boolean inLedgerScreen = true;
        while (inLedgerScreen) {
            System.out.println("""
                    \n
                    =============================================
                                    LEDGER SCREEN
                    ---------------------------------------------
                     A. All
                     D. Deposit
                     P. Payment
                     R. Report
                     H. Return to homescreen
                    ---------------------------------------------
                     Please enter your choice:
                    =============================================""");
            String choice = readInput();
            switch (choice) {
                case "a" -> displayAllEntries();
                case "d" -> displayDepositEntries();
                case "p" -> displayPaymentEntries();
                case "r" -> displayReportScreen();
                case "h" -> inLedgerScreen = false;
                default -> {
                    System.out.println("Invalid input. Please re-enter!");
                    pause(3000);
                }
            }
        }
    }

    //read user input
    public static String readInput() {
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
            String description = readInput();
            System.out.print("Enter vendor:  ");
            String vendor = readInput();

            LocalDate date = null;
            //loop until valid or skip
            while (date == null) {
                System.out.print("Enter date (yyyy-MM-dd) or press Enter for today: ");
                String dateInput = readInput();
                //if user hit Enter, it will be now
                if (dateInput.isEmpty()) {
                    date = LocalDate.now();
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
            //confirm before write to file
            System.out.println("Please confirm if the information if correct.(yes/no)");
            String confirmation = readInput();
            if (confirmation.equalsIgnoreCase("Yes") || confirmation.equalsIgnoreCase("Y")) {
                isCorrect = true;
                saveTransaction(date, amount, description, vendor);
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

    private static void saveTransaction(LocalDate date, double amount, String description, String vendor) {
        try {
            FileWriter writer = new FileWriter("transactions.csv", true);
            BufferedWriter bufferedWriter = new BufferedWriter(writer);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd|HH:mm:ss");
            //combine user date and current time
            LocalDateTime localDateTime;
            if (date.equals(LocalDate.now())) {
                localDateTime = LocalDateTime.now().withNano(0);
            } else {
                localDateTime = LocalDateTime.of(date, LocalTime.MIDNIGHT);
            }
            String formattedTime = localDateTime.format(formatter);
            bufferedWriter.write(formattedTime + "|" + description + "|" + vendor + "|" + amount);
            bufferedWriter.newLine();

            //make new empty transaction and fill in that transaction object
            AccountTransaction currentTransaction = new AccountTransaction();
            currentTransaction.setDate(localDateTime.toLocalDate());
            currentTransaction.setTime(localDateTime.toLocalTime());
            currentTransaction.setDescription(description);
            currentTransaction.setVendor(vendor);
            currentTransaction.setAmount(amount);
            //add that transaction to ArrayList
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
        printHeaderLine();
        for (AccountTransaction t : transactions) {
            printTransaction(t);
        }
    }

    private static void printTransaction(AccountTransaction transaction) {
        String bold = "\033[1m";
        String reset = "\033[0m";
        String type;
        if (transaction.getAmount() < 0) {
            type = "PAYMENT";
            // payment to bold
            System.out.printf(bold + "%-12s %-10s %-20s %-20s %10s %-10s%n" + reset,
                    transaction.getDate(),
                    transaction.getTime(),
                    transaction.getDescription(),
                    transaction.getVendor(),
                    transaction.getAmount(),
                    type);
        } else {
            type = "DEPOSIT";
            // normal deposit
            System.out.printf("%-12s %-10s %-20s %-20s %10s %-10s%n",
                    transaction.getDate(),
                    transaction.getTime(),
                    transaction.getDescription(),
                    transaction.getVendor(),
                    transaction.getAmount(),
                    type);
        }

    }

    private static void printHeaderLine() {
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
            //skip the headline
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
        printHeaderLine();
        for (AccountTransaction transaction : transactions) {
            if (transaction.getAmount() > 0) {
                printTransaction(transaction);
            }
        }
    }

    private static void displayPaymentEntries() {
        printHeaderLine();
        for (AccountTransaction transaction : transactions) {
            if (transaction.getAmount() < 0) {
                printTransaction(transaction);
            }
        }
    }

    private static void displayReportScreen() {
        boolean inReportScreen = true;
        while (inReportScreen) {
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
            String choiceInput = readInput();
            switch (choiceInput) {
                case "1" -> searchMonthToDate();
                case "2" -> searchPreviousMonth();
                case "3" -> searchYearToDate();
                case "4" -> searchPreviousYear();
                case "5" -> searchByVendor();
                case "6" -> searchByCustomFilters();
                case "0" -> inReportScreen = false;
                default -> {
                    System.out.println("Invalid Input. Please re-enter");
                    pause(3000);
                }
            }
        }
    }

    private static void searchMonthToDate() {
        double deposit = 0;
        double payment = 0;
        LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
        System.out.println("\n" + " ".repeat(35) + "MONTH TO DATE REPORT");
        System.out.println("-".repeat(100));
        printHeaderLine();
        for (AccountTransaction transaction : transactions) {
            //if transaction date is not before the first day of the month
            if (!transaction.getDate().isBefore(startOfMonth)) {
                printTransaction(transaction);
                if (transaction.getAmount() > 0) {
                    deposit += transaction.getAmount();
                } else {
                    payment += transaction.getAmount();
                }
            }
        }
        printTotal(deposit, payment);
    }

    private static void searchPreviousMonth() {
        double deposit = 0;
        double payment = 0;
        LocalDate startPreviousMonth = LocalDate.now().minusMonths(1).withDayOfMonth(1);
        LocalDate endPreviousMonth = startPreviousMonth.withDayOfMonth(startPreviousMonth.lengthOfMonth());

        System.out.println("\n" + " ".repeat(35) + "PREVIOUS MONTH REPORT");
        System.out.println("-".repeat(100));
        printHeaderLine();
        for (AccountTransaction transaction : transactions) {
            //of transaction date is not before the first day and not after last day of previous month
            if (!transaction.getDate().isBefore(startPreviousMonth) && !transaction.getDate().isAfter(endPreviousMonth)) {
                printTransaction(transaction);
                if (transaction.getAmount() > 0) {
                    deposit += transaction.getAmount();
                } else {
                    payment += transaction.getAmount();
                }
            }
        }
        printTotal(deposit, payment);
    }

    private static void searchYearToDate() {
        double deposit = 0;
        double payment = 0;
        LocalDate startYear = LocalDate.now().withDayOfYear(1);
        LocalDate endYear = LocalDate.now();
        System.out.println("\n" + " ".repeat(35) + "YEAR TO DATE REPORT");
        System.out.println("-".repeat(100));
        printHeaderLine();
        for (AccountTransaction transaction : transactions) {
            //if transaction date is not before the first day of the year and not after today
            if (!transaction.getDate().isBefore(startYear) && !transaction.getDate().isAfter(endYear)) {
                printTransaction(transaction);
                if (transaction.getAmount() > 0) {
                    deposit += transaction.getAmount();
                } else {
                    payment += transaction.getAmount();
                }
            }
        }
        printTotal(deposit, payment);
    }

    private static void searchPreviousYear() {
        LocalDate startPreviousYear = LocalDate.now().minusYears(1).withDayOfYear(1);
        LocalDate endPreviousYear = startPreviousYear.withDayOfYear(startPreviousYear.lengthOfYear());
        double deposit = 0;
        double payment = 0;
        System.out.println("\n" + " ".repeat(35) + " PREVIOUS YEAR REPORT");
        System.out.println("-".repeat(100));
        printHeaderLine();
        for (AccountTransaction transaction : transactions) {
            //if transaction date is not before beginning and last day of last year
            if (!transaction.getDate().isBefore(startPreviousYear) && !transaction.getDate().isAfter(endPreviousYear)) {
                printTransaction(transaction);
                if (transaction.getAmount() > 0) {
                    deposit += transaction.getAmount();
                } else {
                    payment += transaction.getAmount();
                }
            }
        }
        printTotal(deposit, payment);
    }

    private static void searchByVendor() {
        System.out.print("\nEnter vendor name: ");
        String search = readInput();
        System.out.println("-".repeat(100));
        boolean found = false;

        printHeaderLine();
        for (AccountTransaction transaction : transactions) {
            if (transaction.getVendor().toLowerCase().contains(search)) {
                printTransaction(transaction);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No matching records found.");
            pause(5000);
        }
    }

    private static void searchByCustomFilters() {
        System.out.println("\n--- CUSTOM SEARCH ---");
        LocalDate startDate = promptDate("\nStart Date (yyyy-MM-dd) or press Enter to skip:");
        LocalDate endDate = promptDate("\nEnd Date (yyyy-MM-dd) or press Enter to skip: ");
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            System.out.println("Invalid input. Start date can't be after end date.");
            return;
        }
        System.out.print("\nEnter description or press Enter to skip: ");
        String description = readInput();
        System.out.print("\nEnter vendor name or press Enter to skip: ");
        String vendor = readInput();
        Double exactAmount = null;
        Double minAmount = null;
        Double maxAmount = null;

        boolean isEnteringAmount = true;
        while (isEnteringAmount) {
            System.out.print("""
                    \nAmount Filter Options:
                    E. Exact amount
                    R. Range (min and max)
                    Enter to Skip
                    Please choose your option:""");
            String choice = readInput();
            if (choice.isEmpty()) {
                //skip amount filters
                break;
            }
            switch (choice) {
                case "e" -> {
                    exactAmount = promptExactAmount();
                    isEnteringAmount = false;
                }
                case "r" -> {
                    boolean inMaxMin = true;
                    while (inMaxMin) {
                        System.out.print("Enter minimum amount (or press Enter to skip): ");
                        String minInput = readInput();
                        System.out.print("Enter maximum amount (or press Enter to skip): ");
                        String maxInput = readInput();
                        try {
                            if (!minInput.isEmpty()) {
                                minAmount = Double.parseDouble(minInput);
                            }
                            if (!maxInput.isEmpty()) {
                                maxAmount = Double.parseDouble(maxInput);
                            }
                            if (minAmount != null && maxAmount != null && minAmount > maxAmount) {
                                System.out.println("Min cannot be greater than max. Please try again.");
                                continue;
                            }
                            inMaxMin = false;
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid input. Please try again.");
                        }
                    }
                    isEnteringAmount = false;
                }
                default -> {
                    System.out.println("Invalid Input. Please re-enter");
                    pause(3000);
                }
            }
        }
        printHeaderLine();
        boolean found = false;
        for (AccountTransaction transaction : transactions) {
            //skip if date exists and before start/ after end date
            if (matches(transaction, startDate, endDate, description, vendor, exactAmount, minAmount, maxAmount)) {
                printTransaction(transaction);
                found = true;
            }
        }
        System.out.println("-".repeat(100));
        if (!found) {
            System.out.println("\nNo matching transactions found");
        }
    }

    private static boolean matches(AccountTransaction t, LocalDate startDate, LocalDate endDate, String description, String vendor, Double exactAmount, Double minAmount, Double maxAmount) {
        //skip if transaction before start date
        if (startDate != null && t.getDate().isBefore(startDate)) return false;
        //skip if transaction after end date
        if (endDate != null && t.getDate().isAfter(endDate)) return false;
        //skip if description isn't empty and doesn't match
        if (!description.isEmpty() && !t.getDescription().toLowerCase().contains(description)) return false;
        //skip if vendor isn't empty and doesn't match
        if (!vendor.isEmpty() && !t.getVendor().toLowerCase().contains(vendor)) return false;
        //skip if amount was entered null and doesn't match(check both payment and deposit for absolute amount
        if (exactAmount != null && Math.abs(t.getAmount()) != exactAmount) return false;
        //skip if min and max are null and check with saved data
        if (minAmount != null && Math.abs(t.getAmount()) < minAmount) return false;
        if (maxAmount != null && Math.abs(t.getAmount()) > maxAmount) return false;
        return true;
    }

    private static LocalDate promptDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = readInput();
            if (input.isEmpty()) {
                return null;
            }
            LocalDate date = parseDate(input);
            if (date != null) {
                return date;
            }
            System.out.println("Invalid input. Please use yyyy-MM-dd.");
        }
    }

    private static LocalDate parseDate(String input) {
        try {
            //try to convert the String into a LocalDate
            return LocalDate.parse(input);
        } catch (Exception e) {
            // this tell the program: invalid date entered
            return null;
        }
    }

    private static Double promptExactAmount() {
        Double exactAmount = null;
        boolean isEnteringExactAmount = true;
        while (isEnteringExactAmount) {
            System.out.print("Enter exact amount: ");
            String amountInput = readInput();
            if (amountInput.isEmpty()) {
                System.out.println("Amount cannot be empty");
                continue;
            }
            try {
                exactAmount = Double.parseDouble(amountInput);
                isEnteringExactAmount = false;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
        return exactAmount;
    }

    private static void printTotal(double deposit, double payment) {
        System.out.println("-".repeat(100));
        System.out.printf("%-64s $%10.2f%n%n", "Net Balance:", deposit + payment);
        System.out.printf("Total Deposits: $%.2f%n", deposit);
        System.out.printf("Total Payments: $%.2f%n", payment);
    }
}

