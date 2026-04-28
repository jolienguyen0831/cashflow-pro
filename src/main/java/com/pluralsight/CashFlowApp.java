package com.pluralsight;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

public class CashFlowApp {
    public static Scanner input = new Scanner(System.in);
    static ArrayList<AccountTransaction> transactions = new ArrayList<>();

    public static void main(String[] args) throws InterruptedException {
        boolean isRunning = true;
        while (isRunning) {
            System.out.print("""
                    \n HOME SCREEN
                    D. Add Deposit
                    P. Make Payment (Debit)
                    L. Ledger
                    X. Exit
                    Please enter your choice: \s""");
            String choice = input.nextLine().toLowerCase().trim();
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
        boolean inDeposit = true;
        while (inDeposit) {
            System.out.print("""
                    \n DEPOSIT SCREEN
                    E. Enter deposit information
                    H. Return to homescreen
                    Please enter your choice: \s""");
            String choice = input.nextLine().toLowerCase().trim();
            switch (choice) {
                case "e" -> enterDeposit();
                case "h" -> inDeposit = false;
                default -> {
                    System.out.println("Invalid input. Please re-enter!");
                    Thread.sleep(3000);
                }
            }
        }
    }

    private static void runPaymentScreen() throws InterruptedException {
        boolean inPayment = true;
        while (inPayment) {
            System.out.print("""
                    \n PAYMENT SCREEN
                    E. Enter expense information
                    H. Return to homescreen
                    Please enter you choice: \s""");
            String choice = input.nextLine().toLowerCase().trim();
            switch (choice) {
                case "e" -> enterPayment();
                case "h" -> inPayment = false;
                default -> {
                    System.out.println("Invalid input. Please re-enter!");
                    Thread.sleep(3000);
                }
            }
        }
    }

    private static void displayLedgerScreen() throws InterruptedException {
        boolean inLedger = true;
        while (inLedger) {
            System.out.print("""
                    \n LEDGER SCREEN
                    A. All
                    D. Deposit
                    P. Payment
                    R. Report
                    H. Return to homescreen
                    Please enter your choice: \s""");
            String choice = input.nextLine().toLowerCase().trim();
            switch (choice) {
                case "a" -> displayAllEntries();
                case "d" -> displayDepositEntries();
                case "p" -> displayPaymentEntries();
                case "r" -> displayReportScreen();
                case "h" -> inLedger = false;
                default -> {
                    System.out.println("Invalid input. Please re-enter!");
                    Thread.sleep(3000);
                }
            }
        }
    }

    private static void enterDeposit() {
        boolean isCorrect = false;
        while (!isCorrect) {
            System.out.print("\nPlease enter your deposit amount: ");
            double amount = input.nextDouble();
            input.nextLine();
            System.out.print("Enter your deposit description: ");
            String description = input.nextLine().trim();
            System.out.print("Enter your deposit vendor:  ");
            String vendor = input.nextLine().trim();
            System.out.printf("""
                    Please confirm if the information if correct.
                    Deposit $%s %s from %s
                    Is this correct?\s""", amount, description, vendor);
            String confirmation = input.nextLine().trim();
            if (confirmation.equalsIgnoreCase("Yes") || confirmation.equalsIgnoreCase("y")) {
                isCorrect = true;
            }
            writeAction(amount, description, vendor);
        }
    }

    private static void enterPayment() {
        boolean isCorrect = false;
        while (!isCorrect) {
            System.out.print("\nPlease enter your spending amount: ");
            double amount = input.nextDouble();
            input.nextLine();
            amount = -Math.abs(amount);
            System.out.print("Enter your expense description: ");
            String description = input.nextLine().trim();
            System.out.print("Enter your expense vendor:  ");
            String vendor = input.nextLine().trim();
            System.out.printf("""
                    Please confirm if the information if correct.
                    Spend $%s %s from %s
                    Is this correct?\s""", amount, description, vendor);
            String confirmation = input.nextLine().trim();
            if (confirmation.equalsIgnoreCase("Yes") || confirmation.equalsIgnoreCase("y")) {
                isCorrect = true;
            }
            writeAction(amount, description, vendor);
        }
    }

    private static void writeAction(double amount, String description, String vendor) {
        try {
            FileWriter writer = new FileWriter("transactions.csv", true);
            BufferedWriter bufferedWriter = new BufferedWriter(writer);
            LocalDateTime localDateTime = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd|HH:mm:ss");
            String formaterTime = localDateTime.format(formatter);
            bufferedWriter.write(formaterTime + "|" + description + "|" + vendor + "|" + amount);
            bufferedWriter.newLine();
            System.out.println("Successfully saved to the system!");
            Thread.sleep(1000);
            bufferedWriter.close();
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private static void displayAllEntries() {
        readFile();
        printHeadLine();
        for (AccountTransaction t : transactions) {
            printTransactions(t);
        }
    }

    private static void printTransactions(AccountTransaction t) {
        System.out.printf("%s %-18s %-20s %-20s %10s%n",
                t.getDate(),
                t.getTime(),
                t.getDescription(),
                t.getVendor(),
                t.getAmount());
    }

    private static void printHeadLine() {
        System.out.println("-".repeat(100));
        System.out.printf("%-28s %-20s %-20s %10s%n", "Date/Time", "Description", "Vendor", "Amount");
        System.out.println("-".repeat(100));
    }

    private static void readFile() {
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

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void displayDepositEntries() {
        readFile();
        printHeadLine();
        for (AccountTransaction t : transactions) {
            if (t.getAmount() > 0) {
                printTransactions(t);
            }
        }
    }

    private static void displayPaymentEntries() {
        readFile();
        printHeadLine();
        for (AccountTransaction t : transactions) {
            if (t.getAmount() < 0) {
                printTransactions(t);
            }
        }
    }

    private static void displayReportScreen() throws InterruptedException {
        boolean inReportScreen = true;
        while (inReportScreen) {
            System.out.print("""
                    \n REPORT SCREEN
                    1. Month to Date
                    2. Previous Month
                    3. Year to Date
                    4. Previous Year
                    5. Search by Vendor
                    0. Back
                    Please enter your choice: \s""");
            byte choice = input.nextByte();
            switch (choice) {
                case 1 -> searchMonthtoDate();
                case 2 -> searchPreviousMonth();
                case 3 -> searchYearToDate();
                case 4 -> searchPreviousYear();
                case 5 -> searchByVendor();
                case 0 -> inReportScreen = false;
                default -> {
                    System.out.println("Invalid Input. Please re-enter");
                    Thread.sleep(3000);
                }
            }
        }
    }

    private static void searchMonthtoDate() throws InterruptedException {
        double deposit = 0;
        double expense = 0;
        readFile();
        LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
        System.out.println("\n\tREPORT MONTH TO DATE");
        for (AccountTransaction t : transactions){
            if (!t.getDate().isBefore(startOfMonth)){
                printTransactions(t);
                if(t.getAmount() >0){
                    deposit += t.getAmount();
                }else{
                    expense += t.getAmount();
                }
            }
        }
        System.out.printf("\nMonth to date income: $%.2f%n", deposit);
        System.out.printf("Month to date expense: $%.2f%n", expense);
        System.out.printf("Month to date balance: $%.2f%n", deposit + expense);
        Thread.sleep(5000);


    }

    private static void searchPreviousMonth() {
    }

    private static void searchYearToDate() {
    }

    private static void searchPreviousYear() {
    }

    private static void searchByVendor() {
    }


}
