package com.bankease.main;

import com.bankease.models.*;
import com.bankease.services.*;
import com.bankease.utils.DatabaseConnection;
import com.bankease.utils.PasswordUtil;
import com.bankease.exceptions.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Main application class for BankEase Banking System.
 * Provides console-based interface for banking operations.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class BankEaseApplication {
    
    private static final Logger logger = LoggerFactory.getLogger(BankEaseApplication.class);
    
    // Services
    private static UserService userService;
    private static AccountService accountService;
    private static TransactionService transactionService;
    private static AdminService adminService;
    
    // Application state
    private static User currentUser;
    private static boolean isRunning = true;
    private static Scanner scanner;
    private static ExecutorService executorService;
    
    /**
     * Main method to start the BankEase application.
     * 
     * @param args command line arguments
     */
    public static void main(String[] args) {
        try {
            initializeApplication();
            displayWelcomeMessage();
            
            while (isRunning) {
                if (currentUser == null) {
                    showLoginMenu();
                } else {
                    showMainMenu();
                }
            }
            
        } catch (Exception e) {
            logger.error("Application error: {}", e.getMessage(), e);
            System.err.println("An error occurred: " + e.getMessage());
        } finally {
            shutdownApplication();
        }
    }
    
    /**
     * Initializes the application and its services.
     */
    private static void initializeApplication() {
        logger.info("Initializing BankEase application...");
        
        try {
            // Initialize database connection
            DatabaseConnection dbConnection = DatabaseConnection.getInstance();
            if (!dbConnection.testConnection()) {
                throw new RuntimeException("Database connection failed");
            }
            
            // Initialize services
            userService = new UserService();
            accountService = new AccountService();
            transactionService = new TransactionService();
            adminService = new AdminService();
            
            // Initialize scanner and thread pool
            scanner = new Scanner(System.in);
            executorService = Executors.newFixedThreadPool(5);
            
            logger.info("BankEase application initialized successfully");
            
        } catch (Exception e) {
            logger.error("Failed to initialize application: {}", e.getMessage(), e);
            throw new RuntimeException("Application initialization failed", e);
        }
    }
    
    /**
     * Displays the welcome message.
     */
    private static void displayWelcomeMessage() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("           🏦 Welcome to BankEase Banking System 🏦");
        System.out.println("=".repeat(60));
        System.out.println("A Console-Based Java Banking System with MySQL Integration");
        System.out.println("Author: Aaradhya");
        System.out.println("Version: 1.0");
        System.out.println("=".repeat(60));
        System.out.println();
    }
    
    /**
     * Shows the login menu.
     */
    private static void showLoginMenu() {
        System.out.println("\n" + "-".repeat(40));
        System.out.println("           LOGIN MENU");
        System.out.println("-".repeat(40));
        System.out.println("1. Customer Login");
        System.out.println("2. Admin Login");
        System.out.println("3. Register New Customer");
        System.out.println("4. Exit Application");
        System.out.println("-".repeat(40));
        System.out.print("Enter your choice (1-4): ");
        
        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());
            
            switch (choice) {
                case 1:
                    customerLogin();
                    break;
                case 2:
                    adminLogin();
                    break;
                case 3:
                    registerCustomer();
                    break;
                case 4:
                    exitApplication();
                    break;
                default:
                    System.out.println("❌ Invalid choice. Please try again.");
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Please enter a valid number.");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    /**
     * Shows the main menu for logged-in users.
     */
    private static void showMainMenu() {
        if (currentUser == null) return;
        
        while (currentUser != null && isRunning) {
            System.out.println("\n" + "-".repeat(50));
            System.out.println("           MAIN MENU - Welcome, " + currentUser.getFirstName() + "!");
            System.out.println("-".repeat(50));
            
            if (currentUser instanceof Customer) {
                showCustomerMenu();
            } else if (currentUser instanceof Admin) {
                showAdminMenu();
            }
        }
    }
    
    /**
     * Shows the customer menu.
     */
    private static void showCustomerMenu() {
        System.out.println("1. View Account Balance");
        System.out.println("2. Deposit Money");
        System.out.println("3. Withdraw Money");
        System.out.println("4. Transfer Money");
        System.out.println("5. View Transaction History");
        System.out.println("6. View Account Details");
        System.out.println("7. Create New Account");
        System.out.println("8. Logout");
        System.out.println("9. Exit Application");
        System.out.println("-".repeat(50));
        System.out.print("Enter your choice (1-9): ");
        
        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());
            
            switch (choice) {
                case 1:
                    viewAccountBalance();
                    break;
                case 2:
                    depositMoney();
                    break;
                case 3:
                    withdrawMoney();
                    break;
                case 4:
                    transferMoney();
                    break;
                case 5:
                    viewTransactionHistory();
                    break;
                case 6:
                    viewAccountDetails();
                    break;
                case 7:
                    createNewAccount();
                    break;
                case 8:
                    logout();
                    break;
                case 9:
                    exitApplication();
                    break;
                default:
                    System.out.println("❌ Invalid choice. Please try again.");
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Please enter a valid number.");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    /**
     * Shows the admin menu.
     */
    private static void showAdminMenu() {
        Admin admin = (Admin) currentUser;
        System.out.println("Admin Level: " + admin.getAdminLevel());
        System.out.println("Department: " + admin.getDepartment());
        System.out.println();
        System.out.println("1. View All Users");
        System.out.println("2. View All Accounts");
        System.out.println("3. View All Transactions");
        System.out.println("4. Freeze/Unfreeze Account");
        System.out.println("5. View System Statistics");
        System.out.println("6. Create New Customer");
        System.out.println("7. View Admin Logs");
        System.out.println("8. Logout");
        System.out.println("9. Exit Application");
        System.out.println("-".repeat(50));
        System.out.print("Enter your choice (1-9): ");
        
        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());
            
            switch (choice) {
                case 1:
                    viewAllUsers();
                    break;
                case 2:
                    viewAllAccounts();
                    break;
                case 3:
                    viewAllTransactions();
                    break;
                case 4:
                    freezeUnfreezeAccount();
                    break;
                case 5:
                    viewSystemStatistics();
                    break;
                case 6:
                    createNewCustomer();
                    break;
                case 7:
                    viewAdminLogs();
                    break;
                case 8:
                    logout();
                    break;
                case 9:
                    exitApplication();
                    break;
                default:
                    System.out.println("❌ Invalid choice. Please try again.");
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Please enter a valid number.");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    /**
     * Handles customer login.
     */
    private static void customerLogin() {
        System.out.println("\n--- Customer Login ---");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();
        
        try {
            currentUser = userService.authenticateCustomer(username, password);
            System.out.println("✅ Login successful! Welcome, " + currentUser.getFirstName() + "!");
            currentUser.updateLastLogin();
        } catch (AuthenticationException e) {
            System.out.println("❌ Login failed: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ Error during login: " + e.getMessage());
        }
    }
    
    /**
     * Handles admin login.
     */
    private static void adminLogin() {
        System.out.println("\n--- Admin Login ---");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();
        
        try {
            currentUser = userService.authenticateAdmin(username, password);
            System.out.println("✅ Login successful! Welcome, " + currentUser.getFirstName() + "!");
            currentUser.updateLastLogin();
        } catch (AuthenticationException e) {
            System.out.println("❌ Login failed: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ Error during login: " + e.getMessage());
        }
    }
    
    /**
     * Handles customer registration.
     */
    private static void registerCustomer() {
        System.out.println("\n--- Customer Registration ---");
        
        try {
            System.out.print("Username: ");
            String username = scanner.nextLine().trim();
            
            System.out.print("Email: ");
            String email = scanner.nextLine().trim();
            
            System.out.print("First Name: ");
            String firstName = scanner.nextLine().trim();
            
            System.out.print("Last Name: ");
            String lastName = scanner.nextLine().trim();
            
            System.out.print("Phone Number: ");
            String phoneNumber = scanner.nextLine().trim();
            
            System.out.println("Customer Type:");
            System.out.println("1. Individual");
            System.out.println("2. Business");
            System.out.println("3. Premium");
            System.out.println("4. Student");
            System.out.print("Enter choice (1-4): ");
            int typeChoice = Integer.parseInt(scanner.nextLine().trim());
            
            Customer.CustomerType customerType;
            switch (typeChoice) {
                case 1: customerType = Customer.CustomerType.INDIVIDUAL; break;
                case 2: customerType = Customer.CustomerType.BUSINESS; break;
                case 3: customerType = Customer.CustomerType.PREMIUM; break;
                case 4: customerType = Customer.CustomerType.STUDENT; break;
                default: throw new IllegalArgumentException("Invalid customer type");
            }
            
            System.out.print("Password (minimum 4 characters): ");
            String password = scanner.nextLine().trim();
            
            System.out.print("Confirm Password: ");
            String confirmPassword = scanner.nextLine().trim();
            
            if (!password.equals(confirmPassword)) {
                throw new IllegalArgumentException("Passwords do not match");
            }
            
            Customer customer = userService.registerCustomer(username, email, firstName, lastName, 
                                                          phoneNumber, customerType, password);
            
            System.out.println("✅ Registration successful! Customer ID: " + customer.getCustomerId());
            System.out.println("Please login with your credentials.");
            
        } catch (NumberFormatException e) {
            System.out.println("❌ Please enter a valid number for customer type (1-4).");
        } catch (IllegalArgumentException e) {
            System.out.println("❌ " + e.getMessage());
            System.out.println("💡 Tip: Make sure all fields are filled correctly.");
        } catch (Exception e) {
            System.out.println("❌ Registration failed: " + e.getMessage());
            System.out.println("💡 Please try again with different information.");
        }
    }
    
    /**
     * Views account balance.
     */
    private static void viewAccountBalance() {
        try {
            System.out.println("\n--- Account Balance ---");
            var accounts = accountService.getAccountsByUserId(currentUser.getUserId());
            
            if (accounts.isEmpty()) {
                System.out.println("No accounts found.");
                return;
            }
            
            System.out.printf("%-20s %-15s %-15s %-10s%n", "Account Number", "Type", "Balance", "Status");
            System.out.println("-".repeat(65));
            
            for (BankAccount account : accounts) {
                System.out.printf("%-20s %-15s $%-14.2f %-10s%n",
                    account.getAccountNumber(),
                    account.getAccountType(),
                    account.getBalance(),
                    account.getStatus());
            }
            
            double totalBalance = accounts.stream().mapToDouble(BankAccount::getBalance).sum();
            System.out.println("-".repeat(65));
            System.out.printf("Total Balance: $%.2f%n", totalBalance);
            
        } catch (Exception e) {
            System.out.println("❌ Error viewing balance: " + e.getMessage());
        }
    }
    
    /**
     * Handles money deposit.
     */
    private static void depositMoney() {
        try {
            System.out.println("\n--- Deposit Money ---");
            
            // Get account selection
            BankAccount account = selectAccount();
            if (account == null) return;
            
            System.out.print("Enter amount to deposit: $");
            double amount = Double.parseDouble(scanner.nextLine().trim());
            
            System.out.print("Description (optional): ");
            String description = scanner.nextLine().trim();
            if (description.isEmpty()) {
                description = "Cash deposit";
            }
            
            // Process deposit with multithreading
            final String accountNumber = account.getAccountNumber();
            final double finalAmount = amount;
            final String finalDescription = description;
            Future<String> future = executorService.submit(() -> {
                return transactionService.deposit(accountNumber, finalAmount, finalDescription);
            });
            
            String transactionId = future.get(30, TimeUnit.SECONDS);
            System.out.println("✅ Deposit successful! Transaction ID: " + transactionId);
            System.out.printf("New balance: $%.2f%n", account.getBalance() + amount);
            
        } catch (NumberFormatException e) {
            System.out.println("❌ Please enter a valid amount.");
        } catch (Exception e) {
            System.out.println("❌ Deposit failed: " + e.getMessage());
        }
    }
    
    /**
     * Handles money withdrawal.
     */
    private static void withdrawMoney() {
        try {
            System.out.println("\n--- Withdraw Money ---");
            
            // Get account selection
            BankAccount account = selectAccount();
            if (account == null) return;
            
            System.out.print("Enter amount to withdraw: $");
            double amount = Double.parseDouble(scanner.nextLine().trim());
            
            System.out.print("Description (optional): ");
            String description = scanner.nextLine().trim();
            if (description.isEmpty()) {
                description = "Cash withdrawal";
            }
            
            // Process withdrawal with multithreading
            final String accountNumber = account.getAccountNumber();
            final double finalAmount = amount;
            final String finalDescription = description;
            Future<String> future = executorService.submit(() -> {
                return transactionService.withdraw(accountNumber, finalAmount, finalDescription);
            });
            
            String transactionId = future.get(30, TimeUnit.SECONDS);
            System.out.println("✅ Withdrawal successful! Transaction ID: " + transactionId);
            System.out.printf("New balance: $%.2f%n", account.getBalance() - amount);
            
        } catch (NumberFormatException e) {
            System.out.println("❌ Please enter a valid amount.");
        } catch (Exception e) {
            System.out.println("❌ Withdrawal failed: " + e.getMessage());
        }
    }
    
    /**
     * Handles money transfer.
     */
    private static void transferMoney() {
        try {
            System.out.println("\n--- Transfer Money ---");
            
            // Get source account
            BankAccount sourceAccount = selectAccount();
            if (sourceAccount == null) return;
            
            System.out.print("Enter target account number: ");
            String targetAccountNumber = scanner.nextLine().trim();
            
            System.out.print("Enter amount to transfer: $");
            double amount = Double.parseDouble(scanner.nextLine().trim());
            
            System.out.print("Description (optional): ");
            String description = scanner.nextLine().trim();
            if (description.isEmpty()) {
                description = "Money transfer";
            }
            
            // Process transfer with multithreading
            final String sourceAccountNumber = sourceAccount.getAccountNumber();
            final String finalTargetAccountNumber = targetAccountNumber;
            final double finalAmount = amount;
            final String finalDescription = description;
            Future<String> future = executorService.submit(() -> {
                return transactionService.transfer(sourceAccountNumber, finalTargetAccountNumber, finalAmount, finalDescription);
            });
            
            String transactionId = future.get(30, TimeUnit.SECONDS);
            System.out.println("✅ Transfer successful! Transaction ID: " + transactionId);
            
        } catch (NumberFormatException e) {
            System.out.println("❌ Please enter a valid amount.");
        } catch (Exception e) {
            System.out.println("❌ Transfer failed: " + e.getMessage());
        }
    }
    
    /**
     * Views transaction history.
     */
    private static void viewTransactionHistory() {
        try {
            System.out.println("\n--- Transaction History ---");
            
            // Get account selection
            BankAccount account = selectAccount();
            if (account == null) return;
            
            var transactions = transactionService.getTransactionHistory(account.getAccountNumber());
            
            if (transactions.isEmpty()) {
                System.out.println("No transactions found.");
                return;
            }
            
            System.out.printf("%-20s %-15s %-12s %-20s %-10s%n", "Date", "Type", "Amount", "Description", "Status");
            System.out.println("-".repeat(85));
            
            transactions.stream()
                .limit(20) // Show last 20 transactions
                .forEach(t -> {
                    System.out.printf("%-20s %-15s $%-11.2f %-20s %-10s%n",
                        t.getFormattedDate(),
                        t.getTransactionType(),
                        t.getAmount(),
                        t.getDescription().substring(0, Math.min(18, t.getDescription().length())) + "..",
                        t.getStatus());
                });
            
        } catch (Exception e) {
            System.out.println("❌ Error viewing transaction history: " + e.getMessage());
        }
    }
    
    /**
     * Views account details.
     */
    private static void viewAccountDetails() {
        try {
            System.out.println("\n--- Account Details ---");
            
            // Get account selection
            BankAccount account = selectAccount();
            if (account == null) return;
            
            System.out.println("Account Number: " + account.getAccountNumber());
            System.out.println("Account Type: " + account.getAccountType());
            System.out.println("Balance: $" + account.getBalance());
            System.out.println("Currency: " + account.getCurrency());
            System.out.println("Status: " + account.getStatus());
            System.out.println("Interest Rate: " + account.getInterestRate() + "%");
            System.out.println("Minimum Balance: $" + account.getMinimumBalance());
            System.out.println("Daily Limit: $" + account.getDailyTransactionLimit());
            System.out.println("Monthly Limit: $" + account.getMonthlyTransactionLimit());
            System.out.println("Date Created: " + account.getDateCreated());
            System.out.println("Last Transaction: " + (account.getLastTransactionDate() != null ? account.getLastTransactionDate() : "None"));
            
        } catch (Exception e) {
            System.out.println("❌ Error viewing account details: " + e.getMessage());
        }
    }
    
    /**
     * Creates a new account.
     */
    private static void createNewAccount() {
        try {
            System.out.println("\n--- Create New Account ---");
            
            System.out.println("Account Types:");
            System.out.println("1. Savings");
            System.out.println("2. Checking");
            System.out.println("3. Fixed Deposit");
            System.out.println("4. Current");
            System.out.println("5. Business");
            System.out.print("Enter choice (1-5): ");
            
            int choice = Integer.parseInt(scanner.nextLine().trim());
            BankAccount.AccountType accountType;
            
            switch (choice) {
                case 1: accountType = BankAccount.AccountType.SAVINGS; break;
                case 2: accountType = BankAccount.AccountType.CHECKING; break;
                case 3: accountType = BankAccount.AccountType.FIXED_DEPOSIT; break;
                case 4: accountType = BankAccount.AccountType.CURRENT; break;
                case 5: accountType = BankAccount.AccountType.BUSINESS; break;
                default: throw new IllegalArgumentException("Invalid account type");
            }
            
            System.out.print("Initial deposit amount: $");
            double initialBalance = Double.parseDouble(scanner.nextLine().trim());
            
            BankAccount newAccount = accountService.createAccount(currentUser.getUserId(), accountType, initialBalance);
            
            System.out.println("✅ Account created successfully!");
            System.out.println("Account Number: " + newAccount.getAccountNumber());
            System.out.println("Account Type: " + newAccount.getAccountType());
            System.out.println("Initial Balance: $" + newAccount.getBalance());
            
        } catch (NumberFormatException e) {
            System.out.println("❌ Please enter a valid number.");
        } catch (Exception e) {
            System.out.println("❌ Account creation failed: " + e.getMessage());
        }
    }
    
    /**
     * Helper method to select an account.
     */
    private static BankAccount selectAccount() {
        try {
            var accounts = accountService.getAccountsByUserId(currentUser.getUserId());
            
            if (accounts.isEmpty()) {
                System.out.println("No accounts found.");
                return null;
            }
            
            if (accounts.size() == 1) {
                return accounts.get(0);
            }
            
            System.out.println("Select an account:");
            for (int i = 0; i < accounts.size(); i++) {
                BankAccount account = accounts.get(i);
                System.out.printf("%d. %s (%s) - $%.2f%n", 
                    i + 1, account.getAccountNumber(), account.getAccountType(), account.getBalance());
            }
            
            System.out.print("Enter choice: ");
            int choice = Integer.parseInt(scanner.nextLine().trim());
            
            if (choice < 1 || choice > accounts.size()) {
                System.out.println("❌ Invalid choice.");
                return null;
            }
            
            return accounts.get(choice - 1);
            
        } catch (Exception e) {
            System.out.println("❌ Error selecting account: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Admin method to view all users.
     */
    private static void viewAllUsers() {
        try {
            System.out.println("\n--- All Users ---");
            var users = adminService.getAllUsers();
            
            if (users.isEmpty()) {
                System.out.println("No users found.");
                return;
            }
            
            System.out.printf("%-20s %-15s %-20s %-10s %-8s%n", "Username", "Name", "Email", "Role", "Status");
            System.out.println("-".repeat(80));
            
            users.forEach(user -> {
                System.out.printf("%-20s %-15s %-20s %-10s %-8s%n",
                    user.getUsername(),
                    user.getFirstName() + " " + user.getLastName(),
                    user.getEmail(),
                    user.getRole(),
                    user.isActive() ? "Active" : "Inactive");
            });
            
        } catch (Exception e) {
            System.out.println("❌ Error viewing users: " + e.getMessage());
        }
    }
    
    /**
     * Admin method to view all accounts.
     */
    private static void viewAllAccounts() {
        try {
            System.out.println("\n--- All Accounts ---");
            var accounts = adminService.getAllAccounts();
            
            if (accounts.isEmpty()) {
                System.out.println("No accounts found.");
                return;
            }
            
            System.out.printf("%-20s %-15s %-15s %-12s %-10s%n", "Account Number", "Owner", "Type", "Balance", "Status");
            System.out.println("-".repeat(80));
            
            accounts.forEach(account -> {
                System.out.printf("%-20s %-15s %-15s $%-11.2f %-10s%n",
                    account.getAccountNumber(),
                    currentUser.getFirstName() + " " + currentUser.getLastName(),
                    account.getAccountType(),
                    account.getBalance(),
                    account.getStatus());
            });
            
        } catch (Exception e) {
            System.out.println("❌ Error viewing accounts: " + e.getMessage());
        }
    }
    
    /**
     * Admin method to view all transactions.
     */
    private static void viewAllTransactions() {
        try {
            System.out.println("\n--- All Transactions ---");
            var transactions = adminService.getAllTransactions();
            
            if (transactions.isEmpty()) {
                System.out.println("No transactions found.");
                return;
            }
            
            System.out.printf("%-20s %-20s %-15s %-12s %-10s%n", "Date", "Account", "Type", "Amount", "Status");
            System.out.println("-".repeat(85));
            
            transactions.stream()
                .limit(20) // Show last 20 transactions
                .forEach(t -> {
                    System.out.printf("%-20s %-20s %-15s $%-11.2f %-10s%n",
                        t.getFormattedDate(),
                        t.getAccountNumber(),
                        t.getTransactionType(),
                        t.getAmount(),
                        t.getStatus());
                });
            
        } catch (Exception e) {
            System.out.println("❌ Error viewing transactions: " + e.getMessage());
        }
    }
    
    /**
     * Admin method to freeze/unfreeze accounts.
     */
    private static void freezeUnfreezeAccount() {
        try {
            System.out.println("\n--- Freeze/Unfreeze Account ---");
            System.out.print("Enter account number: ");
            String accountNumber = scanner.nextLine().trim();
            
            System.out.println("1. Freeze Account");
            System.out.println("2. Unfreeze Account");
            System.out.print("Enter choice (1-2): ");
            int choice = Integer.parseInt(scanner.nextLine().trim());
            
            if (choice == 1) {
                adminService.freezeAccount(accountNumber);
                System.out.println("✅ Account frozen successfully.");
            } else if (choice == 2) {
                adminService.unfreezeAccount(accountNumber);
                System.out.println("✅ Account unfrozen successfully.");
            } else {
                System.out.println("❌ Invalid choice.");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("❌ Please enter a valid number.");
        } catch (Exception e) {
            System.out.println("❌ Operation failed: " + e.getMessage());
        }
    }
    
    /**
     * Admin method to view system statistics.
     */
    private static void viewSystemStatistics() {
        try {
            System.out.println("\n--- System Statistics ---");
            var stats = adminService.getSystemStatistics();
            
            System.out.println("Total Users: " + stats.get("totalUsers"));
            System.out.println("Total Accounts: " + stats.get("totalAccounts"));
            System.out.println("Total Transactions: " + stats.get("totalTransactions"));
            System.out.println("Total Balance: $" + stats.get("totalBalance"));
            System.out.println("Active Users: " + stats.get("activeUsers"));
            System.out.println("Frozen Accounts: " + stats.get("frozenAccounts"));
            
        } catch (Exception e) {
            System.out.println("❌ Error viewing statistics: " + e.getMessage());
        }
    }
    
    /**
     * Admin method to create new customer.
     */
    private static void createNewCustomer() {
        try {
            System.out.println("\n--- Create New Customer ---");
            
            System.out.print("Username: ");
            String username = scanner.nextLine().trim();
            
            System.out.print("Email: ");
            String email = scanner.nextLine().trim();
            
            System.out.print("First Name: ");
            String firstName = scanner.nextLine().trim();
            
            System.out.print("Last Name: ");
            String lastName = scanner.nextLine().trim();
            
            System.out.print("Phone Number: ");
            String phoneNumber = scanner.nextLine().trim();
            
            System.out.print("Password: ");
            String password = scanner.nextLine().trim();
            
            Customer customer = adminService.createCustomer(username, email, firstName, lastName, phoneNumber, password);
            
            System.out.println("✅ Customer created successfully!");
            System.out.println("Customer ID: " + customer.getCustomerId());
            
        } catch (Exception e) {
            System.out.println("❌ Customer creation failed: " + e.getMessage());
        }
    }
    
    /**
     * Admin method to view admin logs.
     */
    private static void viewAdminLogs() {
        try {
            System.out.println("\n--- Admin Logs ---");
            var logs = adminService.getAdminLogs();
            
            if (logs.isEmpty()) {
                System.out.println("No admin logs found.");
                return;
            }
            
            System.out.printf("%-20s %-15s %-20s %-15s%n", "Date", "Admin", "Action", "Target");
            System.out.println("-".repeat(75));
            
            logs.stream()
                .limit(20) // Show last 20 logs
                .forEach(log -> {
                    System.out.printf("%-20s %-15s %-20s %-15s%n",
                        log.getTimestamp(),
                        log.getAdminId(),
                        log.getActionType(),
                        log.getTargetUserId() != null ? log.getTargetUserId() : "N/A");
                });
            
        } catch (Exception e) {
            System.out.println("❌ Error viewing admin logs: " + e.getMessage());
        }
    }
    
    /**
     * Handles user logout.
     */
    private static void logout() {
        if (currentUser != null) {
            System.out.println("👋 Goodbye, " + currentUser.getFirstName() + "!");
            currentUser = null;
        }
    }
    
    /**
     * Exits the application.
     */
    private static void exitApplication() {
        System.out.println("👋 Thank you for using BankEase! Goodbye!");
        isRunning = false;
    }
    
    /**
     * Shuts down the application gracefully.
     */
    private static void shutdownApplication() {
        logger.info("Shutting down BankEase application...");
        
        try {
            if (scanner != null) {
                scanner.close();
            }
            
            if (executorService != null) {
                executorService.shutdown();
                if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            }
            
            if (DatabaseConnection.getInstance() != null) {
                DatabaseConnection.getInstance().shutdown();
            }
            
            logger.info("BankEase application shutdown complete");
            
        } catch (Exception e) {
            logger.error("Error during shutdown: {}", e.getMessage(), e);
        }
    }
}
