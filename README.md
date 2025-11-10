# Banking System Simulator (Core Java)

Features:
- Create account (auto-generated account number using initials + 4-digit random)
- Deposit / Withdraw with validation and custom exceptions
- Transfer between accounts with deadlock-safe locking
- Menu-driven console UI
- Collections (ConcurrentHashMap), Streams & Lambdas for searching
- Multithreading demo for concurrent deposits/withdrawals

How to build & run (using javac/java):
1. From project root:
   javac -d out src/com/bank/model/*.java src/com/bank/exceptions/*.java src/com/bank/service/*.java src/com/bank/main/*.java
   java -cp out com.bank.main.BankingApp

Or import into IntelliJ as a plain Java project and run `com.bank.main.BankingApp`.
