package com.pluralsight;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class CashFlowApp {
    public static Scanner input = new Scanner(System.in);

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
            if(confirmation.equalsIgnoreCase("Yes")|| confirmation.equalsIgnoreCase("y")){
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
            if(confirmation.equalsIgnoreCase("Yes")|| confirmation.equalsIgnoreCase("y")){
                isCorrect = true;
            }
            writeAction(amount, description, vendor);
        }
    }

    private static void writeAction(double amount, String description, String vendor){
        try {
            FileWriter writer = new FileWriter("transactions.csv", true);
            BufferedWriter bufferedWriter = new BufferedWriter(writer);
            LocalDateTime localDateTime = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd|HH:mm:ss");
            String formaterTime = localDateTime.format(formatter);
            bufferedWriter.write(formaterTime + "|"+ description + "|"+vendor+ "|"+amount);
            bufferedWriter.newLine();
            System.out.println("Successfully save to the system!");
            Thread.sleep(1000);
            bufferedWriter.close();
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private static void displayAllEntries() {
    }

    private static void displayDepositEntries() {
    }

    private static void displayPaymentEntries() {
    }

    private static void displayReportScreen() {
    }


}
