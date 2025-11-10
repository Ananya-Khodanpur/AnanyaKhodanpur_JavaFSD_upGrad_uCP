package com.bank.main;

import com.bank.service.BankService;
import com.bank.model.Account;
import com.bank.exceptions.*;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

/**
 * Console menu-driven application for the Banking System Simulator.
 */
public class BankingApp {
    private static final Scanner sc = new Scanner(System.in);
    private static final BankService bank = new BankService();

    public static void main(String[] args) {
        System.out.println("Welcome to Banking System Simulator");
        boolean running = true;
        while (running) {
            showMainMenu();
            try {
                int choice = Integer.parseInt(sc.nextLine().trim());
                switch (choice) {
                    case 1 -> createAccount();
                    case 2 -> operateOnAccount();
                    case 3 -> listAllAccounts();
                    case 4 -> runConcurrencyDemo();
                    case 5 -> {
                        System.out.println("Exiting. Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("Invalid choice. Try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer choice.");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        sc.close();
    }

    private static void showMainMenu() {
        System.out.println("\n==== Main Menu ====");
        System.out.println("1. Create Account");
        System.out.println("2. Perform operations on existing account");
        System.out.println("3. List all accounts");
        System.out.println("4. Run multithreading demo (concurrent deposits/withdrawals)");
        System.out.println("5. Exit");
        System.out.print("Enter choice: ");
    }

    private static void createAccount() {
        try {
            System.out.print("Enter full name: ");
            String name = sc.nextLine();
            Account acc = bank.createAccount(name);
            System.out.println("Account created: " + acc.getAccountNumber());
        } catch (InvalidNameException e) {
            System.out.println("Invalid name: " + e.getMessage());
        }
    }

    private static void operateOnAccount() {
        System.out.print("Enter account number: ");
        String accNo = sc.nextLine().trim();
        try {
            bank.getAccount(accNo); // validate
            boolean back = false;
            while (!back) {
                showAccountMenu();
                String input = sc.nextLine().trim();
                if (input.isEmpty()) continue; // skip empty newlines
                try {
                    int choice = Integer.parseInt(input);
                    switch (choice) {
                        case 1 -> deposit(accNo);
                        case 2 -> withdraw(accNo);
                        case 3 -> transfer(accNo);
                        case 4 -> showBalance(accNo);
                        case 5 -> back = true;
                        default -> System.out.println("Invalid choice.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid number.");
                }
            }
        } catch (AccountNotFoundException e) {
            System.out.println(e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Please enter numeric choices.");
        }
    }

    private static void showAccountMenu() {
        System.out.println("\n-- Account Menu --");
        System.out.println("1. Deposit");
        System.out.println("2. Withdraw");
        System.out.println("3. Transfer");
        System.out.println("4. Show Balance");
        System.out.println("5. Return to Main Menu");
        System.out.print("Enter choice: ");
    }

    private static void deposit(String accNo) {
        try {
            System.out.print("Enter amount to deposit: ");
            double amt = Double.parseDouble(sc.nextLine().trim());
            bank.deposit(accNo, amt);
            System.out.println("Deposit successful. New balance: ₹" + bank.getAccount(accNo).getBalance());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void withdraw(String accNo) {
        try {
            System.out.print("Enter amount to withdraw: ");
            double amt = Double.parseDouble(sc.nextLine().trim());
            bank.withdraw(accNo, amt);
            System.out.println("Withdrawal successful. New balance: ₹" + bank.getAccount(accNo).getBalance());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void transfer(String srcAcc) {
        try {
            System.out.print("Enter destination account number: ");
            String dest = sc.nextLine().trim();
            System.out.print("Enter amount to transfer: ");
            double amt = Double.parseDouble(sc.nextLine().trim());
            bank.transfer(srcAcc, dest, amt);
            System.out.println("Transfer successful.");
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void showBalance(String accNo) {
        try {
            bank.showBalance(accNo);
        } catch (AccountNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void listAllAccounts() {
        System.out.println("\nAll Accounts:");
        bank.getAllAccounts().forEach(a -> System.out.println(a));
    }

    private static void runConcurrencyDemo() {
        System.out.println("\n--> Running concurrency demo. It will create one account and run concurrent ops.");
        try {
            Account acc = bank.createAccount("Concurrency Test");
            System.out.println("Created account " + acc.getAccountNumber());
            // start threads
            Thread t1 = new Thread(() -> {
                try {
                    for (int i = 0; i < 5; i++) {
                        bank.deposit(acc.getAccountNumber(), 1000);
                        Thread.sleep(50);
                    }
                } catch (Exception e) {
                    System.out.println("T1 error: " + e.getMessage());
                }
            }, "Depositor-1");

            Thread t2 = new Thread(() -> {
                try {
                    for (int i = 0; i < 5; i++) {
                        bank.withdraw(acc.getAccountNumber(), 200);
                        Thread.sleep(30);
                    }
                } catch (Exception e) {
                    System.out.println("T2 error: " + e.getMessage());
                }
            }, "Withdrawer-1");

            t1.start();
            t2.start();
            t1.join();
            t2.join();

            System.out.println("Final balance: ₹" + bank.getAccount(acc.getAccountNumber()).getBalance());
        } catch (Exception e) {
            System.out.println("Demo error: " + e.getMessage());
        }
    }
}
