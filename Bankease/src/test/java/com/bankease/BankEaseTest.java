package com.bankease;

import com.bankease.models.*;
import com.bankease.utils.PasswordUtil;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Simple test class for BankEase functionality.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class BankEaseTest {
    
    @Test
    public void testPasswordHashing() {
        String password = "TestPassword123!";
        String hashedPassword = PasswordUtil.hashPassword(password);
        
        assertNotNull(hashedPassword);
        assertNotEquals(password, hashedPassword);
        assertTrue(PasswordUtil.verifyPassword(password, hashedPassword));
        assertFalse(PasswordUtil.verifyPassword("WrongPassword", hashedPassword));
    }
    
    @Test
    public void testPasswordValidation() {
        // Valid password
        assertTrue(PasswordUtil.isValidPassword("ValidPass123!"));
        
        // Invalid passwords
        assertFalse(PasswordUtil.isValidPassword("short"));
        assertFalse(PasswordUtil.isValidPassword("nouppercase123!"));
        assertFalse(PasswordUtil.isValidPassword("NOLOWERCASE123!"));
        assertFalse(PasswordUtil.isValidPassword("NoNumbers!"));
        assertFalse(PasswordUtil.isValidPassword("NoSpecial123"));
    }
    
    @Test
    public void testEmailValidation() {
        // Valid emails
        assertTrue(PasswordUtil.isValidEmail("test@example.com"));
        assertTrue(PasswordUtil.isValidEmail("user.name@domain.co.uk"));
        
        // Invalid emails
        assertFalse(PasswordUtil.isValidEmail("invalid-email"));
        assertFalse(PasswordUtil.isValidEmail("@domain.com"));
        assertFalse(PasswordUtil.isValidEmail("user@"));
    }
    
    @Test
    public void testCustomerCreation() {
        Customer customer = new Customer("testuser", "test@example.com", "John", "Doe", Customer.CustomerType.INDIVIDUAL);
        
        assertEquals("testuser", customer.getUsername());
        assertEquals("test@example.com", customer.getEmail());
        assertEquals("John Doe", customer.getFullName());
        assertEquals(Customer.CustomerType.INDIVIDUAL, customer.getCustomerType());
        assertEquals(User.UserRole.CUSTOMER, customer.getRole());
        assertTrue(customer.isActive());
    }
    
    @Test
    public void testBankAccountCreation() {
        BankAccount account = new BankAccount("user123", BankAccount.AccountType.SAVINGS, 1000.0);
        
        assertEquals("user123", account.getUserId());
        assertEquals(BankAccount.AccountType.SAVINGS, account.getAccountType());
        assertEquals(1000.0, account.getBalance(), 0.01);
        assertNotNull(account.getAccountNumber());
        assertEquals("USD", account.getCurrency());
    }
    
    @Test
    public void testTransactionCreation() {
        Transaction transaction = new Transaction("ACC123", Transaction.TransactionType.DEPOSIT, 500.0, "Test deposit");
        
        assertEquals("ACC123", transaction.getAccountNumber());
        assertEquals(Transaction.TransactionType.DEPOSIT, transaction.getTransactionType());
        assertEquals(500.0, transaction.getAmount(), 0.01);
        assertEquals("Test deposit", transaction.getDescription());
        assertTrue(transaction.isCredit());
        assertFalse(transaction.isDebit());
    }
    
    @Test
    public void testAdminCreation() {
        Admin admin = new Admin("adminuser", "admin@bank.com", "Admin", "User", 
                              Admin.AdminLevel.SENIOR_ADMIN, "IT Department");
        
        assertEquals("adminuser", admin.getUsername());
        assertEquals("admin@bank.com", admin.getEmail());
        assertEquals("Admin User", admin.getFullName());
        assertEquals(Admin.AdminLevel.SENIOR_ADMIN, admin.getAdminLevel());
        assertEquals("IT Department", admin.getDepartment());
        assertEquals(User.UserRole.ADMIN, admin.getRole());
        assertTrue(admin.isSeniorAdmin());
    }
    
    @Test
    public void testAccountOperations() {
        BankAccount account = new BankAccount("user123", BankAccount.AccountType.CHECKING, 1000.0);
        
        // Test deposit
        String depositId = account.deposit(500.0, "Test deposit");
        assertNotNull(depositId);
        assertEquals(1500.0, account.getBalance(), 0.01);
        
        // Test withdrawal
        String withdrawalId = account.withdraw(200.0, "Test withdrawal");
        assertNotNull(withdrawalId);
        assertEquals(1300.0, account.getBalance(), 0.01);
        
        // Test insufficient funds
        assertThrows(IllegalStateException.class, () -> {
            account.withdraw(2000.0, "Large withdrawal");
        });
    }
    
    @Test
    public void testCustomerCapabilities() {
        Customer customer = new Customer("testuser", "test@example.com", "John", "Doe", Customer.CustomerType.PREMIUM);
        
        assertEquals("Customer", customer.getUserType());
        assertTrue(customer.getCapabilities().contains("Premium services"));
        assertEquals(10, customer.getMaxAccountsAllowed());
        
        // Test account limits
        assertTrue(customer.canOpenNewAccount());
        
        // Add some accounts
        for (int i = 0; i < 10; i++) {
            BankAccount account = new BankAccount(customer.getUserId(), BankAccount.AccountType.SAVINGS, 100.0);
            customer.addAccount(account);
        }
        
        assertFalse(customer.canOpenNewAccount());
    }
}
