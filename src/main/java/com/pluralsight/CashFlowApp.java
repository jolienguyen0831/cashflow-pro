package com.pluralsight;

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
                case "e" -> promptDeposit();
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
                    E. Enter payment information
                    H. Return to homescreen
                    Please enter you choice: \s""");
            String choice = input.nextLine().toLowerCase().trim();
            switch (choice) {
                case "e" -> promptPayment();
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

    private static void promptDeposit() {
    }

    private static void promptPayment() {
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
