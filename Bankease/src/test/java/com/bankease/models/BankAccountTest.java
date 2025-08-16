package com.bankease.models;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for BankAccount model.
 * Tests all banking operations and validations.
 * 
 * @author Aaradhya
 * @version 1.0
 */
class BankAccountTest {
    
    private BankAccount savingsAccount;
    private BankAccount checkingAccount;
    private BankAccount businessAccount;
    
    @BeforeEach
    void setUp() {
        // Create test accounts
        savingsAccount = new BankAccount("USER001", BankAccount.AccountType.SAVINGS, 1000.0);
        checkingAccount = new BankAccount("USER002", BankAccount.AccountType.CHECKING, 500.0);
        businessAccount = new BankAccount("USER003", BankAccount.AccountType.BUSINESS, 5000.0);
    }
    
    @Test
    @DisplayName("Test account creation with initial balance")
    void testAccountCreation() {
        assertNotNull(savingsAccount.getAccountId());
        assertNotNull(savingsAccount.getAccountNumber());
        assertEquals("USER001", savingsAccount.getUserId());
        assertEquals(BankAccount.AccountType.SAVINGS, savingsAccount.getAccountType());
        assertEquals(1000.0, savingsAccount.getBalance(), 0.01);
        assertEquals(BankAccount.AccountStatus.PENDING_VERIFICATION, savingsAccount.getStatus());
    }
    
    @Test
    @DisplayName("Test account type initialization settings")
    void testAccountTypeInitialization() {
        // Test savings account settings
        assertEquals(100.0, savingsAccount.getMinimumBalance(), 0.01);
        assertEquals(5000.0, savingsAccount.getDailyTransactionLimit(), 0.01);
        assertEquals(50000.0, savingsAccount.getMonthlyTransactionLimit(), 0.01);
        assertEquals(2.5, savingsAccount.getInterestRate(), 0.01);
        
        // Test checking account settings
        assertEquals(0.0, checkingAccount.getMinimumBalance(), 0.01);
        assertEquals(10000.0, checkingAccount.getDailyTransactionLimit(), 0.01);
        assertEquals(100000.0, checkingAccount.getMonthlyTransactionLimit(), 0.01);
        assertEquals(0.5, checkingAccount.getInterestRate(), 0.01);
        
        // Test business account settings
        assertEquals(1000.0, businessAccount.getMinimumBalance(), 0.01);
        assertEquals(100000.0, businessAccount.getDailyTransactionLimit(), 0.01);
        assertEquals(1000000.0, businessAccount.getMonthlyTransactionLimit(), 0.01);
        assertEquals(1.0, businessAccount.getInterestRate(), 0.01);
    }
    
    @Test
    @DisplayName("Test successful deposit")
    void testSuccessfulDeposit() {
        double initialBalance = savingsAccount.getBalance();
        String transactionId = savingsAccount.deposit(500.0, "Test deposit");
        
        assertNotNull(transactionId);
        assertEquals(initialBalance + 500.0, savingsAccount.getBalance(), 0.01);
        assertEquals(1, savingsAccount.getTransactions().size());
        assertEquals(Transaction.TransactionType.DEPOSIT, 
                    savingsAccount.getTransactions().get(0).getTransactionType());
    }
    
    @Test
    @DisplayName("Test deposit with negative amount")
    void testDepositWithNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> {
            savingsAccount.deposit(-100.0, "Invalid deposit");
        });
    }
    
    @Test
    @DisplayName("Test deposit with zero amount")
    void testDepositWithZeroAmount() {
        assertThrows(IllegalArgumentException.class, () -> {
            savingsAccount.deposit(0.0, "Zero deposit");
        });
    }
    
    @Test
    @DisplayName("Test successful withdrawal")
    void testSuccessfulWithdrawal() {
        double initialBalance = savingsAccount.getBalance();
        String transactionId = savingsAccount.withdraw(200.0, "Test withdrawal");
        
        assertNotNull(transactionId);
        assertEquals(initialBalance - 200.0, savingsAccount.getBalance(), 0.01);
        assertEquals(1, savingsAccount.getTransactions().size());
        assertEquals(Transaction.TransactionType.WITHDRAWAL, 
                    savingsAccount.getTransactions().get(0).getTransactionType());
    }
    
    @Test
    @DisplayName("Test withdrawal with insufficient funds")
    void testWithdrawalWithInsufficientFunds() {
        assertThrows(IllegalStateException.class, () -> {
            savingsAccount.withdraw(2000.0, "Large withdrawal");
        });
    }
    
    @Test
    @DisplayName("Test withdrawal with negative amount")
    void testWithdrawalWithNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> {
            savingsAccount.withdraw(-100.0, "Invalid withdrawal");
        });
    }
    
    @Test
    @DisplayName("Test withdrawal exceeding daily limit")
    void testWithdrawalExceedingDailyLimit() {
        // First withdrawal should succeed
        savingsAccount.withdraw(1000.0, "First withdrawal");
        
        // Second withdrawal exceeding daily limit should fail
        assertThrows(IllegalStateException.class, () -> {
            savingsAccount.withdraw(5000.0, "Exceeding daily limit");
        });
    }
    
    @Test
    @DisplayName("Test successful transfer")
    void testSuccessfulTransfer() {
        double initialSourceBalance = savingsAccount.getBalance();
        double initialTargetBalance = checkingAccount.getBalance();
        
        String transactionId = savingsAccount.transfer(checkingAccount, 300.0, "Test transfer");
        
        assertNotNull(transactionId);
        assertEquals(initialSourceBalance - 300.0, savingsAccount.getBalance(), 0.01);
        assertEquals(initialTargetBalance + 300.0, checkingAccount.getBalance(), 0.01);
        
        // Check that both accounts have transaction records
        assertEquals(1, savingsAccount.getTransactions().size());
        assertEquals(1, checkingAccount.getTransactions().size());
        
        assertEquals(Transaction.TransactionType.TRANSFER_OUT, 
                    savingsAccount.getTransactions().get(0).getTransactionType());
        assertEquals(Transaction.TransactionType.TRANSFER_IN, 
                    checkingAccount.getTransactions().get(0).getTransactionType());
    }
    
    @Test
    @DisplayName("Test transfer with null target account")
    void testTransferWithNullTargetAccount() {
        assertThrows(IllegalArgumentException.class, () -> {
            savingsAccount.transfer(null, 100.0, "Null transfer");
        });
    }
    
    @Test
    @DisplayName("Test transfer with negative amount")
    void testTransferWithNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> {
            savingsAccount.transfer(checkingAccount, -100.0, "Negative transfer");
        });
    }
    
    @Test
    @DisplayName("Test transfer with insufficient funds")
    void testTransferWithInsufficientFunds() {
        assertThrows(IllegalStateException.class, () -> {
            savingsAccount.transfer(checkingAccount, 2000.0, "Large transfer");
        });
    }
    
    @Test
    @DisplayName("Test account status management")
    void testAccountStatusManagement() {
        // Test initial status
        assertEquals(BankAccount.AccountStatus.PENDING_VERIFICATION, savingsAccount.getStatus());
        
        // Test setting to active
        savingsAccount.setStatus(BankAccount.AccountStatus.ACTIVE);
        assertEquals(BankAccount.AccountStatus.ACTIVE, savingsAccount.getStatus());
        assertTrue(savingsAccount.isActive());
        
        // Test setting to frozen
        savingsAccount.setStatus(BankAccount.AccountStatus.FROZEN);
        assertEquals(BankAccount.AccountStatus.FROZEN, savingsAccount.getStatus());
        assertTrue(savingsAccount.isFrozen());
        assertFalse(savingsAccount.isActive());
        
        // Test setting to closed
        savingsAccount.setStatus(BankAccount.AccountStatus.CLOSED);
        assertEquals(BankAccount.AccountStatus.CLOSED, savingsAccount.getStatus());
        assertTrue(savingsAccount.isClosed());
    }
    
    @Test
    @DisplayName("Test transactions on inactive account")
    void testTransactionsOnInactiveAccount() {
        savingsAccount.setStatus(BankAccount.AccountStatus.FROZEN);
        
        // Test deposit on frozen account
        assertThrows(IllegalStateException.class, () -> {
            savingsAccount.deposit(100.0, "Deposit on frozen account");
        });
        
        // Test withdrawal on frozen account
        assertThrows(IllegalStateException.class, () -> {
            savingsAccount.withdraw(100.0, "Withdrawal on frozen account");
        });
        
        // Test transfer on frozen account
        assertThrows(IllegalStateException.class, () -> {
            savingsAccount.transfer(checkingAccount, 100.0, "Transfer on frozen account");
        });
    }
    
    @Test
    @DisplayName("Test interest calculation")
    void testInterestCalculation() {
        savingsAccount.setStatus(BankAccount.AccountStatus.ACTIVE);
        double initialBalance = savingsAccount.getBalance();
        
        double interest = savingsAccount.addInterest();
        
        // Interest should be calculated as: balance * (interest_rate / 100) / 12
        double expectedInterest = initialBalance * (2.5 / 100.0) / 12.0;
        assertEquals(expectedInterest, interest, 0.01);
        assertEquals(initialBalance + expectedInterest, savingsAccount.getBalance(), 0.01);
        
        // Check that interest transaction was recorded
        assertEquals(1, savingsAccount.getTransactions().size());
        assertEquals(Transaction.TransactionType.INTEREST, 
                    savingsAccount.getTransactions().get(0).getTransactionType());
    }
    
    @Test
    @DisplayName("Test interest calculation on zero balance")
    void testInterestCalculationOnZeroBalance() {
        BankAccount zeroAccount = new BankAccount("USER004", BankAccount.AccountType.SAVINGS, 0.0);
        zeroAccount.setStatus(BankAccount.AccountStatus.ACTIVE);
        
        double interest = zeroAccount.addInterest();
        assertEquals(0.0, interest, 0.01);
        assertEquals(0.0, zeroAccount.getBalance(), 0.01);
    }
    
    @Test
    @DisplayName("Test transaction history tracking")
    void testTransactionHistoryTracking() {
        savingsAccount.setStatus(BankAccount.AccountStatus.ACTIVE);
        
        // Perform multiple transactions
        savingsAccount.deposit(500.0, "Deposit 1");
        savingsAccount.withdraw(200.0, "Withdrawal 1");
        savingsAccount.deposit(300.0, "Deposit 2");
        
        assertEquals(3, savingsAccount.getTransactions().size());
        
        // Verify transaction types
        assertEquals(Transaction.TransactionType.DEPOSIT, 
                    savingsAccount.getTransactions().get(0).getTransactionType());
        assertEquals(Transaction.TransactionType.WITHDRAWAL, 
                    savingsAccount.getTransactions().get(1).getTransactionType());
        assertEquals(Transaction.TransactionType.DEPOSIT, 
                    savingsAccount.getTransactions().get(2).getTransactionType());
    }
    
    @Test
    @DisplayName("Test daily transaction total calculation")
    void testDailyTransactionTotalCalculation() {
        savingsAccount.setStatus(BankAccount.AccountStatus.ACTIVE);
        
        // Perform transactions
        savingsAccount.deposit(100.0, "Deposit 1");
        savingsAccount.withdraw(50.0, "Withdrawal 1");
        savingsAccount.deposit(200.0, "Deposit 2");
        
        double todayTotal = savingsAccount.getTodayTransactionTotal();
        assertEquals(350.0, todayTotal, 0.01); // 100 + 50 + 200
    }
    
    @Test
    @DisplayName("Test monthly transaction total calculation")
    void testMonthlyTransactionTotalCalculation() {
        savingsAccount.setStatus(BankAccount.AccountStatus.ACTIVE);
        
        // Perform transactions
        savingsAccount.deposit(100.0, "Deposit 1");
        savingsAccount.withdraw(50.0, "Withdrawal 1");
        savingsAccount.deposit(200.0, "Deposit 2");
        
        double monthlyTotal = savingsAccount.getMonthlyTransactionTotal();
        assertEquals(350.0, monthlyTotal, 0.01); // 100 + 50 + 200
    }
    
    @Test
    @DisplayName("Test account age calculation")
    void testAccountAgeCalculation() {
        long ageInDays = savingsAccount.getAccountAgeInDays();
        assertTrue(ageInDays >= 0); // Should be 0 or positive
    }
    
    @Test
    @DisplayName("Test account number generation")
    void testAccountNumberGeneration() {
        assertNotNull(savingsAccount.getAccountNumber());
        assertTrue(savingsAccount.getAccountNumber().startsWith("ACC"));
        assertTrue(savingsAccount.getAccountNumber().length() > 10);
    }
    
    @Test
    @DisplayName("Test account equality and hash code")
    void testAccountEqualityAndHashCode() {
        BankAccount account1 = new BankAccount("USER001", BankAccount.AccountType.SAVINGS, 1000.0);
        BankAccount account2 = new BankAccount("USER001", BankAccount.AccountType.SAVINGS, 1000.0);
        
        // Set the same account number and ID for equality test
        account1.setAccountNumber("ACC123456789");
        account1.setAccountId("ID123");
        account2.setAccountNumber("ACC123456789");
        account2.setAccountId("ID123");
        
        assertEquals(account1, account2);
        assertEquals(account1.hashCode(), account2.hashCode());
    }
    
    @Test
    @DisplayName("Test account toString method")
    void testAccountToString() {
        String accountString = savingsAccount.toString();
        assertNotNull(accountString);
        assertTrue(accountString.contains(savingsAccount.getAccountNumber()));
        assertTrue(accountString.contains(savingsAccount.getAccountType().toString()));
        assertTrue(accountString.contains(String.valueOf(savingsAccount.getBalance())));
    }
}
