// Assignment Solution: BIT2115 - Working with Access Modifiers
// Made more human and easy to follow with clear explanations in comments.

# Package: com.bank.core

// File: com/bank/core/Account.java
package com.bank.core;

/**
 * Represents a simple bank account.
 * We use different access modifiers (private, package-private, protected, public)
 * to show how data can be hidden or shared depending on the situation.
 */
public class Account {

    // Private details: cannot be accessed directly from outside this class.
    private String accountNumber;
    private double balance;
    private String ownerName;

    // Package-private: visible only to classes inside com.bank.core
    String branchCode;

    // Protected: visible inside the package AND to subclasses
    protected boolean flaggedForReview;

    // Public constructor (any code can create an account)
    public Account(String accountNumber, String ownerName, double initialDeposit, String branchCode) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.balance = initialDeposit;
        this.branchCode = branchCode;
        this.flaggedForReview = false;
    }

    // Public getters: safe read-only access
    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }
    public String getOwnerName() { return ownerName; }

    // Package-private setter: only the bank’s internal system can change the owner
    void setOwnerName(String newOwnerName) { this.ownerName = newOwnerName; }

    // Protected setter: can be used by subclasses or internal processes
    protected void setFlaggedForReview(boolean flag) { this.flaggedForReview = flag; }

    // Public deposit and withdraw: any part of the system can use these safely
    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit must be positive");
        balance += amount;
    }

    public boolean withdraw(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Withdraw must be positive");
        if (amount > balance) return false; // not enough money
        balance -= amount;
        return true;
    }

    // Package-private: corrections/fees should only be done by bank staff
    void internalAdjustBalance(double amount) {
        balance += amount;
    }

    // Protected: subclasses (like AdminAccount) may apply interest
    protected void applyInterest(double rate) {
        if (rate > 0) balance += balance * rate;
    }

    // Debug string (internal only)
    String debugString() {
        return "Account {#" + accountNumber + ", owner=" + ownerName + ", balance=" + balance + "}";
    }
}


// File: com/bank/core/Transaction.java
package com.bank.core;

/**
 * Represents a bank transaction. Shows different access rules on its methods.
 */
public class Transaction {
    private String txId;
    private String fromAccount;
    private String toAccount;
    private double amount;

    public Transaction(String txId, String from, String to, double amount) {
        this.txId = txId;
        this.fromAccount = from;
        this.toAccount = to;
        this.amount = amount;
    }

    // Public: anyone can view a transaction summary
    public String getSummary() {
        return String.format("Tx %s: %s -> %s : %.2f", txId, fromAccount, toAccount, amount);
    }

    // Package-private: only the bank system should audit
    void auditRecord() {
        System.out.println("[AUDIT] " + getSummary());
    }

    // Protected: subclasses (like ReversibleTransaction) can call reverse
    protected void reverse(TransactionLog log) {
        log.record("Reversal for " + txId);
    }
}


// File: com/bank/core/TransactionLog.java
package com.bank.core;

/**
 * Simple logger for transactions.
 */
public class TransactionLog {
    public void record(String entry) {
        System.out.println("[LOG] " + entry);
    }

    // Package-private: internal summary view
    void summarize() {
        System.out.println("Summary: (internal only)");
    }
}


// File: com/bank/core/InternalBanking.java
package com.bank.core;

/**
 * Represents the internal operations of the bank.
 * This class shows how the bank itself can access package-private and protected methods.
 */
public class InternalBanking {

    public void correctCustomerBalance(Account account, double correctionAmount) {
        account.internalAdjustBalance(correctionAmount); // allowed
    }

    public void changeAccountOwner(Account account, String newOwner) {
        account.setOwnerName(newOwner); // allowed
    }

    public void flagAccountForReview(Account account) {
        account.setFlaggedForReview(true); // allowed
    }

    public void performAudit(Transaction tx) {
        tx.auditRecord(); // allowed
    }
}


# Package: com.bank.test

// File: com/bank/test/TestAccess.java
package com.bank.test;

import com.bank.core.*;

/**
 * Simulates a testing environment outside of the banking system.
 * Shows what works and what does not depending on the access modifier.
 */
public class TestAccess {
    public static void main(String[] args) {
        Account acc = new Account("123-ABC", "Alice", 1000.0, "BR001");
        Transaction tx = new Transaction("T100", "123-ABC", "999-XYZ", 250.0);
        TransactionLog log = new TransactionLog();
        InternalBanking internal = new InternalBanking();

        // Allowed: public access
        System.out.println("Account#: " + acc.getAccountNumber());
        System.out.println("Owner: " + acc.getOwnerName());
        System.out.println("Balance: " + acc.getBalance());

        acc.deposit(200);
        acc.withdraw(50);
        System.out.println("Balance after ops: " + acc.getBalance());

        System.out.println(tx.getSummary()); // public

        // Not allowed: uncomment to see compile errors
        // acc.internalAdjustBalance(-100);
        // acc.setOwnerName("Mallory");
        // System.out.println(acc.branchCode);
        // tx.auditRecord();
        // tx.reverse(log);

        // But InternalBanking can do restricted things
        internal.correctCustomerBalance(acc, -20.0);
        internal.performAudit(tx);

        log.record("Manual log entry");

        System.out.println("\n=== Summary of Access ===");
        System.out.println("Public methods -> accessible everywhere");
        System.out.println("Private fields -> only inside class");
        System.out.println("Package-private -> only inside com.bank.core");
        System.out.println("Protected -> package + subclasses");
    }
}

// End of modified assignment code (simpler and more human-readable).
