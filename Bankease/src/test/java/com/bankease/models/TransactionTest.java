package com.bankease.models;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

/**
 * Test class for Transaction model.
 * Tests all transaction operations and validations.
 * 
 * @author Aaradhya
 * @version 1.0
 */
class TransactionTest {
    
    private Transaction depositTransaction;
    private Transaction withdrawalTransaction;
    private Transaction transferTransaction;
    
    @BeforeEach
    void setUp() {
        // Create test transactions
        depositTransaction = new Transaction("ACC123", Transaction.TransactionType.DEPOSIT, 500.0, "Test deposit");
        withdrawalTransaction = new Transaction("ACC123", Transaction.TransactionType.WITHDRAWAL, 200.0, "Test withdrawal");
        transferTransaction = new Transaction("ACC123", Transaction.TransactionType.TRANSFER_OUT, 300.0, "Test transfer");
    }
    
    @Test
    @DisplayName("Test transaction creation")
    void testTransactionCreation() {
        assertNotNull(depositTransaction.getTransactionId());
        assertEquals("ACC123", depositTransaction.getAccountNumber());
        assertEquals(Transaction.TransactionType.DEPOSIT, depositTransaction.getTransactionType());
        assertEquals(500.0, depositTransaction.getAmount(), 0.01);
        assertEquals("Test deposit", depositTransaction.getDescription());
        assertEquals(Transaction.TransactionStatus.PENDING, depositTransaction.getStatus());
        assertNotNull(depositTransaction.getReferenceNumber());
        assertEquals("USD", depositTransaction.getCurrency());
    }
    
    @Test
    @DisplayName("Test transaction ID generation")
    void testTransactionIdGeneration() {
        assertNotNull(depositTransaction.getTransactionId());
        assertTrue(depositTransaction.getTransactionId().length() > 0);
        
        // Create another transaction and verify different IDs
        Transaction anotherTransaction = new Transaction("ACC456", Transaction.TransactionType.DEPOSIT, 100.0, "Another deposit");
        assertNotEquals(depositTransaction.getTransactionId(), anotherTransaction.getTransactionId());
    }
    
    @Test
    @DisplayName("Test reference number generation")
    void testReferenceNumberGeneration() {
        assertNotNull(depositTransaction.getReferenceNumber());
        assertTrue(depositTransaction.getReferenceNumber().startsWith("REF"));
        assertTrue(depositTransaction.getReferenceNumber().length() > 10);
    }
    
    @Test
    @DisplayName("Test transaction timestamp")
    void testTransactionTimestamp() {
        LocalDateTime beforeCreation = LocalDateTime.now().minusSeconds(1);
        Transaction transaction = new Transaction("ACC123", Transaction.TransactionType.DEPOSIT, 100.0, "Test");
        LocalDateTime afterCreation = LocalDateTime.now().plusSeconds(1);
        
        assertTrue(transaction.getTimestamp().isAfter(beforeCreation) || 
                  transaction.getTimestamp().isEqual(beforeCreation));
        assertTrue(transaction.getTimestamp().isBefore(afterCreation) || 
                  transaction.getTimestamp().isEqual(afterCreation));
    }
    
    @Test
    @DisplayName("Test credit transaction identification")
    void testCreditTransactionIdentification() {
        // Test deposit transaction
        assertTrue(depositTransaction.isCredit());
        
        // Test transfer in transaction
        Transaction transferIn = new Transaction("ACC123", Transaction.TransactionType.TRANSFER_IN, 100.0, "Transfer in");
        assertTrue(transferIn.isCredit());
        
        // Test interest transaction
        Transaction interest = new Transaction("ACC123", Transaction.TransactionType.INTEREST, 50.0, "Interest");
        assertTrue(interest.isCredit());
        
        // Test refund transaction
        Transaction refund = new Transaction("ACC123", Transaction.TransactionType.REFUND, 25.0, "Refund");
        assertTrue(refund.isCredit());
    }
    
    @Test
    @DisplayName("Test debit transaction identification")
    void testDebitTransactionIdentification() {
        // Test withdrawal transaction
        assertTrue(withdrawalTransaction.isDebit());
        
        // Test transfer out transaction
        assertTrue(transferTransaction.isDebit());
        
        // Test fee transaction
        Transaction fee = new Transaction("ACC123", Transaction.TransactionType.FEE, 10.0, "Service fee");
        assertTrue(fee.isDebit());
        
        // Test payment transaction
        Transaction payment = new Transaction("ACC123", Transaction.TransactionType.PAYMENT, 150.0, "Payment");
        assertTrue(payment.isDebit());
    }
    
    @Test
    @DisplayName("Test transaction status management")
    void testTransactionStatusManagement() {
        // Test initial status
        assertEquals(Transaction.TransactionStatus.PENDING, depositTransaction.getStatus());
        assertTrue(depositTransaction.isPending());
        assertFalse(depositTransaction.isCompleted());
        assertFalse(depositTransaction.isFailed());
        
        // Test marking as completed
        depositTransaction.markAsCompleted();
        assertEquals(Transaction.TransactionStatus.COMPLETED, depositTransaction.getStatus());
        assertTrue(depositTransaction.isCompleted());
        assertFalse(depositTransaction.isPending());
        
        // Test marking as failed
        withdrawalTransaction.markAsFailed();
        assertEquals(Transaction.TransactionStatus.FAILED, withdrawalTransaction.getStatus());
        assertTrue(withdrawalTransaction.isFailed());
        
        // Test marking as cancelled
        transferTransaction.markAsCancelled();
        assertEquals(Transaction.TransactionStatus.CANCELLED, transferTransaction.getStatus());
        
        // Test marking as reversed
        Transaction reverseTransaction = new Transaction("ACC123", Transaction.TransactionType.REFUND, 100.0, "Reverse");
        reverseTransaction.markAsReversed();
        assertEquals(Transaction.TransactionStatus.REVERSED, reverseTransaction.getStatus());
    }
    
    @Test
    @DisplayName("Test formatted amount")
    void testFormattedAmount() {
        assertEquals("500.00 USD", depositTransaction.getFormattedAmount());
        
        // Test with different currency
        depositTransaction.setCurrency("EUR");
        assertEquals("500.00 EUR", depositTransaction.getFormattedAmount());
        
        // Test with decimal amounts
        Transaction decimalTransaction = new Transaction("ACC123", Transaction.TransactionType.DEPOSIT, 123.45, "Decimal");
        assertEquals("123.45 USD", decimalTransaction.getFormattedAmount());
    }
    
    @Test
    @DisplayName("Test formatted balance after transaction")
    void testFormattedBalanceAfterTransaction() {
        depositTransaction.setBalanceAfterTransaction(1500.0);
        assertEquals("1500.00 USD", depositTransaction.getFormattedBalanceAfterTransaction());
    }
    
    @Test
    @DisplayName("Test formatted date")
    void testFormattedDate() {
        String formattedDate = depositTransaction.getFormattedDate();
        assertNotNull(formattedDate);
        assertTrue(formattedDate.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
    }
    
    @Test
    @DisplayName("Test transaction age calculation")
    void testTransactionAgeCalculation() {
        // Create a transaction with a known timestamp
        LocalDateTime pastTime = LocalDateTime.now().minusHours(2);
        Transaction oldTransaction = new Transaction("ACC123", Transaction.TransactionType.DEPOSIT, 100.0, "Old");
        oldTransaction.setTimestamp(pastTime);
        
        long ageInMinutes = oldTransaction.getAgeInMinutes();
        assertTrue(ageInMinutes >= 115); // Should be around 120 minutes (2 hours)
        assertTrue(ageInMinutes <= 125); // Allow some tolerance
        
        long ageInHours = oldTransaction.getAgeInHours();
        assertEquals(2, ageInHours);
        
        long ageInDays = oldTransaction.getAgeInDays();
        assertEquals(0, ageInDays); // Should be 0 for same day
    }
    
    @Test
    @DisplayName("Test recent transaction identification")
    void testRecentTransactionIdentification() {
        // Create a recent transaction (within 24 hours)
        Transaction recentTransaction = new Transaction("ACC123", Transaction.TransactionType.DEPOSIT, 100.0, "Recent");
        assertTrue(recentTransaction.isRecent());
        
        // Create an old transaction (more than 24 hours ago)
        LocalDateTime oldTime = LocalDateTime.now().minusHours(25);
        Transaction oldTransaction = new Transaction("ACC123", Transaction.TransactionType.DEPOSIT, 100.0, "Old");
        oldTransaction.setTimestamp(oldTime);
        assertFalse(oldTransaction.isRecent());
    }
    
    @Test
    @DisplayName("Test today transaction identification")
    void testTodayTransactionIdentification() {
        // Create a transaction from today
        Transaction todayTransaction = new Transaction("ACC123", Transaction.TransactionType.DEPOSIT, 100.0, "Today");
        assertTrue(todayTransaction.isFromToday());
        
        // Create a transaction from yesterday
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
        Transaction yesterdayTransaction = new Transaction("ACC123", Transaction.TransactionType.DEPOSIT, 100.0, "Yesterday");
        yesterdayTransaction.setTimestamp(yesterday);
        assertFalse(yesterdayTransaction.isFromToday());
    }
    
    @Test
    @DisplayName("Test this month transaction identification")
    void testThisMonthTransactionIdentification() {
        // Create a transaction from this month
        Transaction thisMonthTransaction = new Transaction("ACC123", Transaction.TransactionType.DEPOSIT, 100.0, "This month");
        assertTrue(thisMonthTransaction.isFromThisMonth());
        
        // Create a transaction from last month
        LocalDateTime lastMonth = LocalDateTime.now().minusMonths(1);
        Transaction lastMonthTransaction = new Transaction("ACC123", Transaction.TransactionType.DEPOSIT, 100.0, "Last month");
        lastMonthTransaction.setTimestamp(lastMonth);
        assertFalse(lastMonthTransaction.isFromThisMonth());
    }
    
    @Test
    @DisplayName("Test transaction summary")
    void testTransactionSummary() {
        String summary = depositTransaction.getSummary();
        assertNotNull(summary);
        assertTrue(summary.contains("DEPOSIT"));
        assertTrue(summary.contains("500.00 USD"));
        assertTrue(summary.contains(depositTransaction.getFormattedDate()));
    }
    
    @Test
    @DisplayName("Test detailed transaction summary")
    void testDetailedTransactionSummary() {
        depositTransaction.setBalanceAfterTransaction(1500.0);
        String detailedSummary = depositTransaction.getDetailedSummary();
        
        assertNotNull(detailedSummary);
        assertTrue(detailedSummary.contains("Transaction ID: " + depositTransaction.getTransactionId()));
        assertTrue(detailedSummary.contains("Account: " + depositTransaction.getAccountNumber()));
        assertTrue(detailedSummary.contains("Type: " + depositTransaction.getTransactionType()));
        assertTrue(detailedSummary.contains("Amount: " + depositTransaction.getFormattedAmount()));
        assertTrue(detailedSummary.contains("Description: " + depositTransaction.getDescription()));
        assertTrue(detailedSummary.contains("Status: " + depositTransaction.getStatus()));
        assertTrue(detailedSummary.contains("Reference: " + depositTransaction.getReferenceNumber()));
        assertTrue(detailedSummary.contains("Balance After: " + depositTransaction.getFormattedBalanceAfterTransaction()));
    }
    
    @Test
    @DisplayName("Test transaction equality and hash code")
    void testTransactionEqualityAndHashCode() {
        // Create two transactions with the same ID
        Transaction transaction1 = new Transaction("ACC123", Transaction.TransactionType.DEPOSIT, 100.0, "Test 1");
        Transaction transaction2 = new Transaction("ACC456", Transaction.TransactionType.WITHDRAWAL, 200.0, "Test 2");
        
        // Set the same transaction ID
        String sameId = "TXN123456789";
        transaction1.setTransactionId(sameId);
        transaction2.setTransactionId(sameId);
        
        assertEquals(transaction1, transaction2);
        assertEquals(transaction1.hashCode(), transaction2.hashCode());
        
        // Test with different IDs
        transaction2.setTransactionId("TXN987654321");
        assertNotEquals(transaction1, transaction2);
        assertNotEquals(transaction1.hashCode(), transaction2.hashCode());
    }
    
    @Test
    @DisplayName("Test transaction toString method")
    void testTransactionToString() {
        String transactionString = depositTransaction.toString();
        assertNotNull(transactionString);
        assertTrue(transactionString.contains(depositTransaction.getTransactionId()));
        assertTrue(transactionString.contains(depositTransaction.getAccountNumber()));
        assertTrue(transactionString.contains(depositTransaction.getTransactionType().toString()));
        assertTrue(transactionString.contains(String.valueOf(depositTransaction.getAmount())));
        assertTrue(transactionString.contains(depositTransaction.getStatus().toString()));
        assertTrue(transactionString.contains(depositTransaction.getFormattedDate()));
    }
    
    @Test
    @DisplayName("Test transaction with different currencies")
    void testTransactionWithDifferentCurrencies() {
        Transaction eurTransaction = new Transaction("ACC123", Transaction.TransactionType.DEPOSIT, 100.0, "EUR deposit");
        eurTransaction.setCurrency("EUR");
        
        assertEquals("EUR", eurTransaction.getCurrency());
        assertEquals("100.00 EUR", eurTransaction.getFormattedAmount());
        
        Transaction gbpTransaction = new Transaction("ACC123", Transaction.TransactionType.DEPOSIT, 75.50, "GBP deposit");
        gbpTransaction.setCurrency("GBP");
        
        assertEquals("GBP", gbpTransaction.getCurrency());
        assertEquals("75.50 GBP", gbpTransaction.getFormattedAmount());
    }
    
    @Test
    @DisplayName("Test transaction with zero amount")
    void testTransactionWithZeroAmount() {
        Transaction zeroTransaction = new Transaction("ACC123", Transaction.TransactionType.DEPOSIT, 0.0, "Zero amount");
        assertEquals(0.0, zeroTransaction.getAmount(), 0.01);
        assertEquals("0.00 USD", zeroTransaction.getFormattedAmount());
    }
    
    @Test
    @DisplayName("Test transaction with large amount")
    void testTransactionWithLargeAmount() {
        Transaction largeTransaction = new Transaction("ACC123", Transaction.TransactionType.DEPOSIT, 999999.99, "Large amount");
        assertEquals(999999.99, largeTransaction.getAmount(), 0.01);
        assertEquals("999999.99 USD", largeTransaction.getFormattedAmount());
    }
}
