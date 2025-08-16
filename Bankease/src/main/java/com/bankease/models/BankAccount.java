package com.bankease.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * BankAccount class representing a bank account in the system.
 * Implements encapsulation and provides banking operations.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class BankAccount {
    
    // Encapsulated fields with private access
    private String accountNumber;
    private String accountId;
    private String userId;
    private AccountType accountType;
    private double balance;
    private double minimumBalance;
    private double dailyTransactionLimit;
    private double monthlyTransactionLimit;
    private LocalDateTime dateCreated;
    private LocalDateTime lastTransactionDate;
    private AccountStatus status;
    private String currency;
    private double interestRate;
    private List<Transaction> transactions;
    
    /**
     * Enumeration of account types.
     */
    public enum AccountType {
        SAVINGS,
        CHECKING,
        FIXED_DEPOSIT,
        CURRENT,
        BUSINESS
    }
    
    /**
     * Enumeration of account statuses.
     */
    public enum AccountStatus {
        ACTIVE,
        FROZEN,
        CLOSED,
        SUSPENDED,
        PENDING_VERIFICATION
    }
    
    /**
     * Default constructor for BankAccount.
     */
    public BankAccount() {
        this.accountId = UUID.randomUUID().toString();
        this.dateCreated = LocalDateTime.now();
        this.status = AccountStatus.PENDING_VERIFICATION;
        this.currency = "USD";
        this.transactions = new ArrayList<>();
        this.balance = 0.0;
    }
    
    /**
     * Constructor with basic account information.
     * 
     * @param userId the user ID who owns this account
     * @param accountType the type of account
     * @param initialBalance the initial balance
     */
    public BankAccount(String userId, AccountType accountType, double initialBalance) {
        this();
        this.userId = userId;
        this.accountType = accountType;
        this.balance = initialBalance;
        this.accountNumber = generateAccountNumber();
        initializeAccountSettings();
    }
    
    /**
     * Full constructor with all account details.
     * 
     * @param accountNumber the account number
     * @param userId the user ID who owns this account
     * @param accountType the type of account
     * @param balance the current balance
     * @param minimumBalance the minimum balance requirement
     * @param dailyTransactionLimit the daily transaction limit
     * @param monthlyTransactionLimit the monthly transaction limit
     * @param currency the currency of the account
     * @param interestRate the interest rate
     */
    public BankAccount(String accountNumber, String userId, AccountType accountType, 
                      double balance, double minimumBalance, double dailyTransactionLimit,
                      double monthlyTransactionLimit, String currency, double interestRate) {
        this();
        this.accountNumber = accountNumber;
        this.userId = userId;
        this.accountType = accountType;
        this.balance = balance;
        this.minimumBalance = minimumBalance;
        this.dailyTransactionLimit = dailyTransactionLimit;
        this.monthlyTransactionLimit = monthlyTransactionLimit;
        this.currency = currency;
        this.interestRate = interestRate;
        this.status = AccountStatus.ACTIVE;
    }
    
    // Getters and Setters with proper encapsulation
    
    /**
     * Gets the account number.
     * 
     * @return the account number
     */
    public String getAccountNumber() {
        return accountNumber;
    }
    
    /**
     * Sets the account number.
     * 
     * @param accountNumber the account number to set
     */
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
    
    /**
     * Gets the unique account identifier.
     * 
     * @return the account ID
     */
    public String getAccountId() {
        return accountId;
    }
    
    /**
     * Sets the unique account identifier.
     * 
     * @param accountId the account ID to set
     */
    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }
    
    /**
     * Gets the user ID who owns this account.
     * 
     * @return the user ID
     */
    public String getUserId() {
        return userId;
    }
    
    /**
     * Sets the user ID who owns this account.
     * 
     * @param userId the user ID to set
     */
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    /**
     * Gets the account type.
     * 
     * @return the account type
     */
    public AccountType getAccountType() {
        return accountType;
    }
    
    /**
     * Sets the account type.
     * 
     * @param accountType the account type to set
     */
    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
        initializeAccountSettings();
    }
    
    /**
     * Gets the current balance.
     * 
     * @return the current balance
     */
    public double getBalance() {
        return balance;
    }
    
    /**
     * Sets the current balance.
     * 
     * @param balance the balance to set
     */
    public void setBalance(double balance) {
        this.balance = balance;
    }
    
    /**
     * Gets the minimum balance requirement.
     * 
     * @return the minimum balance
     */
    public double getMinimumBalance() {
        return minimumBalance;
    }
    
    /**
     * Sets the minimum balance requirement.
     * 
     * @param minimumBalance the minimum balance to set
     */
    public void setMinimumBalance(double minimumBalance) {
        this.minimumBalance = minimumBalance;
    }
    
    /**
     * Gets the daily transaction limit.
     * 
     * @return the daily transaction limit
     */
    public double getDailyTransactionLimit() {
        return dailyTransactionLimit;
    }
    
    /**
     * Sets the daily transaction limit.
     * 
     * @param dailyTransactionLimit the daily transaction limit to set
     */
    public void setDailyTransactionLimit(double dailyTransactionLimit) {
        this.dailyTransactionLimit = dailyTransactionLimit;
    }
    
    /**
     * Gets the monthly transaction limit.
     * 
     * @return the monthly transaction limit
     */
    public double getMonthlyTransactionLimit() {
        return monthlyTransactionLimit;
    }
    
    /**
     * Sets the monthly transaction limit.
     * 
     * @param monthlyTransactionLimit the monthly transaction limit to set
     */
    public void setMonthlyTransactionLimit(double monthlyTransactionLimit) {
        this.monthlyTransactionLimit = monthlyTransactionLimit;
    }
    
    /**
     * Gets the date when the account was created.
     * 
     * @return the creation date
     */
    public LocalDateTime getDateCreated() {
        return dateCreated;
    }
    
    /**
     * Sets the date when the account was created.
     * 
     * @param dateCreated the creation date to set
     */
    public void setDateCreated(LocalDateTime dateCreated) {
        this.dateCreated = dateCreated;
    }
    
    /**
     * Gets the date of the last transaction.
     * 
     * @return the last transaction date
     */
    public LocalDateTime getLastTransactionDate() {
        return lastTransactionDate;
    }
    
    /**
     * Sets the date of the last transaction.
     * 
     * @param lastTransactionDate the last transaction date to set
     */
    public void setLastTransactionDate(LocalDateTime lastTransactionDate) {
        this.lastTransactionDate = lastTransactionDate;
    }
    
    /**
     * Gets the account status.
     * 
     * @return the account status
     */
    public AccountStatus getStatus() {
        return status;
    }
    
    /**
     * Sets the account status.
     * 
     * @param status the status to set
     */
    public void setStatus(AccountStatus status) {
        this.status = status;
    }
    
    /**
     * Gets the currency of the account.
     * 
     * @return the currency
     */
    public String getCurrency() {
        return currency;
    }
    
    /**
     * Sets the currency of the account.
     * 
     * @param currency the currency to set
     */
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    /**
     * Gets the interest rate.
     * 
     * @return the interest rate
     */
    public double getInterestRate() {
        return interestRate;
    }
    
    /**
     * Sets the interest rate.
     * 
     * @param interestRate the interest rate to set
     */
    public void setInterestRate(double interestRate) {
        this.interestRate = interestRate;
    }
    
    /**
     * Gets the list of transactions for this account.
     * 
     * @return the list of transactions
     */
    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions); // Return a copy for encapsulation
    }
    
    /**
     * Sets the list of transactions for this account.
     * 
     * @param transactions the list of transactions to set
     */
    public void setTransactions(List<Transaction> transactions) {
        this.transactions = new ArrayList<>(transactions);
    }
    
    // Banking Operations
    
    /**
     * Deposits money into the account.
     * 
     * @param amount the amount to deposit
     * @param description the description of the deposit
     * @return the transaction ID
     * @throws IllegalArgumentException if amount is negative
     */
    public String deposit(double amount, String description) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        
        if (status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active for transactions");
        }
        
        this.balance += amount;
        this.lastTransactionDate = LocalDateTime.now();
        
        // Create and add transaction
        Transaction transaction = new Transaction(
            this.accountNumber, 
            Transaction.TransactionType.DEPOSIT, 
            amount, 
            description
        );
        transactions.add(transaction);
        
        return transaction.getTransactionId();
    }
    
    /**
     * Withdraws money from the account.
     * 
     * @param amount the amount to withdraw
     * @param description the description of the withdrawal
     * @return the transaction ID
     * @throws IllegalArgumentException if amount is negative
     * @throws IllegalStateException if insufficient funds or account not active
     */
    public String withdraw(double amount, String description) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        
        if (status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active for transactions");
        }
        
        if (balance - amount < minimumBalance) {
            throw new IllegalStateException("Insufficient funds. Minimum balance requirement not met.");
        }
        
        // Check daily transaction limit
        double todayTotal = getTodayTransactionTotal();
        if (todayTotal + amount > dailyTransactionLimit) {
            throw new IllegalStateException("Daily transaction limit exceeded");
        }
        
        this.balance -= amount;
        this.lastTransactionDate = LocalDateTime.now();
        
        // Create and add transaction
        Transaction transaction = new Transaction(
            this.accountNumber, 
            Transaction.TransactionType.WITHDRAWAL, 
            amount, 
            description
        );
        transactions.add(transaction);
        
        return transaction.getTransactionId();
    }
    
    /**
     * Transfers money from this account to another account.
     * 
     * @param targetAccount the target account to transfer to
     * @param amount the amount to transfer
     * @param description the description of the transfer
     * @return the transaction ID
     * @throws IllegalArgumentException if amount is negative or target account is null
     * @throws IllegalStateException if insufficient funds or account not active
     */
    public String transfer(BankAccount targetAccount, double amount, String description) {
        if (targetAccount == null) {
            throw new IllegalArgumentException("Target account cannot be null");
        }
        
        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }
        
        if (status != AccountStatus.ACTIVE || targetAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("One or both accounts are not active for transactions");
        }
        
        if (balance - amount < minimumBalance) {
            throw new IllegalStateException("Insufficient funds for transfer. Minimum balance requirement not met.");
        }
        
        // Check daily transaction limit
        double todayTotal = getTodayTransactionTotal();
        if (todayTotal + amount > dailyTransactionLimit) {
            throw new IllegalStateException("Daily transaction limit exceeded");
        }
        
        // Perform the transfer
        this.balance -= amount;
        targetAccount.setBalance(targetAccount.getBalance() + amount);
        
        this.lastTransactionDate = LocalDateTime.now();
        targetAccount.setLastTransactionDate(LocalDateTime.now());
        
        // Create transactions for both accounts
        Transaction outgoingTransaction = new Transaction(
            this.accountNumber, 
            Transaction.TransactionType.TRANSFER_OUT, 
            amount, 
            "Transfer to " + targetAccount.getAccountNumber() + ": " + description
        );
        transactions.add(outgoingTransaction);
        
        Transaction incomingTransaction = new Transaction(
            targetAccount.getAccountNumber(), 
            Transaction.TransactionType.TRANSFER_IN, 
            amount, 
            "Transfer from " + this.accountNumber + ": " + description
        );
        targetAccount.getTransactions().add(incomingTransaction);
        
        return outgoingTransaction.getTransactionId();
    }
    
    /**
     * Gets the total amount of transactions made today.
     * 
     * @return the total amount of today's transactions
     */
    public double getTodayTransactionTotal() {
        LocalDateTime today = LocalDateTime.now().toLocalDate().atStartOfDay();
        return transactions.stream()
                          .filter(t -> t.getTimestamp().isAfter(today))
                          .mapToDouble(Transaction::getAmount)
                          .sum();
    }
    
    /**
     * Gets the total amount of transactions made this month.
     * 
     * @return the total amount of this month's transactions
     */
    public double getMonthlyTransactionTotal() {
        LocalDateTime monthStart = LocalDateTime.now()
                                               .withDayOfMonth(1)
                                               .toLocalDate()
                                               .atStartOfDay();
        return transactions.stream()
                          .filter(t -> t.getTimestamp().isAfter(monthStart))
                          .mapToDouble(Transaction::getAmount)
                          .sum();
    }
    
    /**
     * Calculates and adds interest to the account.
     * 
     * @return the interest amount added
     */
    public double addInterest() {
        if (balance > 0 && interestRate > 0) {
            double interest = balance * (interestRate / 100.0) / 12.0; // Monthly interest
            this.balance += interest;
            
            Transaction interestTransaction = new Transaction(
                this.accountNumber, 
                Transaction.TransactionType.INTEREST, 
                interest, 
                "Monthly interest payment"
            );
            transactions.add(interestTransaction);
            
            return interest;
        }
        return 0.0;
    }
    
    /**
     * Checks if the account is active.
     * 
     * @return true if the account is active
     */
    public boolean isActive() {
        return status == AccountStatus.ACTIVE;
    }
    
    /**
     * Checks if the account is frozen.
     * 
     * @return true if the account is frozen
     */
    public boolean isFrozen() {
        return status == AccountStatus.FROZEN;
    }
    
    /**
     * Checks if the account is closed.
     * 
     * @return true if the account is closed
     */
    public boolean isClosed() {
        return status == AccountStatus.CLOSED;
    }
    
    /**
     * Gets the account age in days.
     * 
     * @return the account age in days
     */
    public long getAccountAgeInDays() {
        return java.time.Duration.between(dateCreated, LocalDateTime.now()).toDays();
    }
    
    /**
     * Generates a unique account number.
     * 
     * @return the generated account number
     */
    private String generateAccountNumber() {
        return "ACC" + System.currentTimeMillis() + String.format("%04d", (int)(Math.random() * 10000));
    }
    
    /**
     * Initializes account settings based on account type.
     */
    private void initializeAccountSettings() {
        switch (accountType) {
            case SAVINGS:
                this.minimumBalance = 100.0;
                this.dailyTransactionLimit = 5000.0;
                this.monthlyTransactionLimit = 50000.0;
                this.interestRate = 2.5;
                break;
            case CHECKING:
                this.minimumBalance = 0.0;
                this.dailyTransactionLimit = 10000.0;
                this.monthlyTransactionLimit = 100000.0;
                this.interestRate = 0.5;
                break;
            case FIXED_DEPOSIT:
                this.minimumBalance = 1000.0;
                this.dailyTransactionLimit = 0.0; // No daily transactions for fixed deposits
                this.monthlyTransactionLimit = 0.0;
                this.interestRate = 5.0;
                break;
            case CURRENT:
                this.minimumBalance = 500.0;
                this.dailyTransactionLimit = 50000.0;
                this.monthlyTransactionLimit = 500000.0;
                this.interestRate = 0.0;
                break;
            case BUSINESS:
                this.minimumBalance = 1000.0;
                this.dailyTransactionLimit = 100000.0;
                this.monthlyTransactionLimit = 1000000.0;
                this.interestRate = 1.0;
                break;
        }
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        BankAccount that = (BankAccount) obj;
        return Objects.equals(accountNumber, that.accountNumber) && 
               Objects.equals(accountId, that.accountId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(accountNumber, accountId);
    }
    
    @Override
    public String toString() {
        return String.format("BankAccount{accountNumber='%s', type=%s, balance=%.2f %s, status=%s, transactions=%d}",
                           accountNumber, accountType, balance, currency, status, transactions.size());
    }
}
