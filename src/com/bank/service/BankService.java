package com.bank.service;

import com.bank.model.Account;
import com.bank.exceptions.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * BankService: holds accounts and provides operations.
 * Uses ConcurrentHashMap for thread-safety of the collection.
 */
public class BankService {
    private final Map<String, Account> accounts = new ConcurrentHashMap<>();

    public Account createAccount(String name) throws InvalidNameException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidNameException("Account holder name cannot be empty.");
        }
        String initials = generateInitials(name);
        String accNo;
        do {
            accNo = initials + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
        } while (accounts.containsKey(accNo));
        Account acc = new Account(accNo, name.trim());
        accounts.put(accNo, acc);
        return acc;
    }

    private String generateInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (!p.isEmpty()) sb.append(Character.toUpperCase(p.charAt(0)));
            if (sb.length() >= 2) break;
        }
        while (sb.length() < 2) sb.append('X');
        return sb.toString();
    }

    public void deposit(String accountNumber, double amount)
            throws InvalidAmountException, AccountNotFoundException {
        if (amount <= 0) throw new InvalidAmountException("Deposit amount must be positive.");
        Account acc = getAccount(accountNumber);
        acc.deposit(amount);
    }

    public void withdraw(String accountNumber, double amount)
            throws InvalidAmountException, InsufficientBalanceException, AccountNotFoundException {
        if (amount <= 0) throw new InvalidAmountException("Withdrawal amount must be positive.");
        Account acc = getAccount(accountNumber);
        synchronized (acc.getLock()) {
            if (acc.getBalance() < amount) {
                throw new InsufficientBalanceException("Insufficient balance.");
            }
            acc.withdraw(amount);
        }
    }

    public void transfer(String fromAcc, String toAcc, double amount)
            throws InvalidAmountException, AccountNotFoundException, InsufficientBalanceException {
        if (amount <= 0) throw new InvalidAmountException("Transfer amount must be positive.");
        if (fromAcc.equals(toAcc)) throw new InvalidAmountException("Source and destination cannot be same.");

        Account src = getAccount(fromAcc);
        Account dest = getAccount(toAcc);

        // lock ordering to avoid deadlock: lock on account with smaller accountNumber first
        Account first = src.getAccountNumber().compareTo(dest.getAccountNumber()) < 0 ? src : dest;
        Account second = first == src ? dest : src;

        first.getLock().lock();
        second.getLock().lock();
        try {
            if (src.getBalance() < amount) {
                throw new InsufficientBalanceException("Insufficient balance for transfer.");
            }
            src.withdraw(amount);
            dest.deposit(amount);
        } finally {
            second.getLock().unlock();
            first.getLock().unlock();
        }
    }

    public Account getAccount(String accountNumber) throws AccountNotFoundException {
        Account acc = accounts.get(accountNumber);
        if (acc == null) throw new AccountNotFoundException("Account not found: " + accountNumber);
        return acc;
    }

    public List<Account> findAccountsByHolder(String nameFragment) {
        return accounts.values()
                .stream()
                .filter(a -> a.getAccountHolderName().toLowerCase().contains(nameFragment.toLowerCase()))
                .collect(Collectors.toList());
    }

    public void showBalance(String accountNumber) throws AccountNotFoundException {
        Account acc = getAccount(accountNumber);
        System.out.println("Account No: " + acc.getAccountNumber());
        System.out.println("Holder: " + acc.getAccountHolderName());
        System.out.println("Balance: ₹" + acc.getBalance());
    }

    public Collection<Account> getAllAccounts() {
        return accounts.values();
    }
}
