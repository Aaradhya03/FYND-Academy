# BankEase UML Diagrams and Design Documentation

## Overview

This document provides comprehensive UML diagrams and design documentation for the BankEase Banking Management System. The system follows Object-Oriented Programming principles and implements several design patterns for maintainability and scalability.

## Class Diagram

### Core Domain Models

```mermaid
classDiagram
    class User {
        <<abstract>>
        -String userId
        -String username
        -String email
        -String hashedPassword
        -String firstName
        -String lastName
        -String phoneNumber
        -LocalDateTime dateCreated
        -LocalDateTime lastLogin
        -boolean isActive
        -UserRole role
        -List~BankAccount~ accounts
        +getUserId() String
        +setUserId(String)
        +getUsername() String
        +setUsername(String)
        +getEmail() String
        +setEmail(String)
        +getFullName() String
        +getTotalBalance() double
        +getAccountCount() int
        +isAdmin() boolean
        +updateLastLogin()
        +addAccount(BankAccount)
        +removeAccount(BankAccount)
        +getUserType() String*
        +getCapabilities() String*
    }

    class Customer {
        -String customerId
        -CustomerType customerType
        -LocalDateTime dateOfBirth
        -String address
        -String city
        -String state
        -String zipCode
        -String country
        -boolean isVerified
        -int failedLoginAttempts
        -LocalDateTime lastFailedLogin
        +getCustomerId() String
        +setCustomerId(String)
        +getCustomerType() CustomerType
        +setCustomerType(CustomerType)
        +getAge() int
        +isEligibleForPremium() boolean
        +getMaxAccountsAllowed() int
        +canOpenNewAccount() boolean
        +incrementFailedLoginAttempts()
        +resetFailedLoginAttempts()
        +isAccountLocked() boolean
        +getUserType() String
        +getCapabilities() String
    }

    class Admin {
        -String adminId
        -AdminLevel adminLevel
        -String department
        -LocalDateTime hireDate
        -String supervisorId
        -List~String~ permissions
        -int totalActionsPerformed
        -LocalDateTime lastActionTime
        +getAdminId() String
        +setAdminId(String)
        +getAdminLevel() AdminLevel
        +setAdminLevel(AdminLevel)
        +getDepartment() String
        +setDepartment(String)
        +getTenureYears() int
        +isSeniorAdmin() boolean
        +isSuperAdmin() boolean
        +hasPermission(String) boolean
        +addPermission(String)
        +removePermission(String)
        +recordAction()
        +getMaxDailyTransactionLimit() double
        +getUserType() String
        +getCapabilities() String
    }

    class BankAccount {
        -String accountNumber
        -String accountId
        -String userId
        -AccountType accountType
        -double balance
        -double minimumBalance
        -double dailyTransactionLimit
        -double monthlyTransactionLimit
        -LocalDateTime dateCreated
        -LocalDateTime lastTransactionDate
        -AccountStatus status
        -String currency
        -double interestRate
        -List~Transaction~ transactions
        +getAccountNumber() String
        +setAccountNumber(String)
        +getBalance() double
        +setBalance(double)
        +getAccountType() AccountType
        +setAccountType(AccountType)
        +deposit(double, String) String
        +withdraw(double, String) String
        +transfer(BankAccount, double, String) String
        +addInterest() double
        +isActive() boolean
        +isFrozen() boolean
        +isClosed() boolean
        +getTodayTransactionTotal() double
        +getMonthlyTransactionTotal() double
        +getAccountAgeInDays() long
    }

    class Transaction {
        -String transactionId
        -String accountNumber
        -TransactionType transactionType
        -double amount
        -String description
        -LocalDateTime timestamp
        -TransactionStatus status
        -String referenceNumber
        -String currency
        -double balanceAfterTransaction
        +getTransactionId() String
        +setTransactionId(String)
        +getAmount() double
        +setAmount(double)
        +getTransactionType() TransactionType
        +setTransactionType(TransactionType)
        +isCredit() boolean
        +isDebit() boolean
        +markAsCompleted()
        +markAsFailed()
        +markAsCancelled()
        +markAsReversed()
        +isCompleted() boolean
        +isPending() boolean
        +isFailed() boolean
        +getFormattedAmount() String
        +getFormattedDate() String
        +getAgeInMinutes() long
        +getAgeInHours() long
        +getAgeInDays() long
        +isRecent() boolean
        +isFromToday() boolean
        +isFromThisMonth() boolean
        +getSummary() String
        +getDetailedSummary() String
    }

    User <|-- Customer
    User <|-- Admin
    User ||--o{ BankAccount : owns
    BankAccount ||--o{ Transaction : contains
```

### Service Layer

```mermaid
classDiagram
    class UserService {
        -UserDAO userDAO
        -PasswordUtil passwordUtil
        -List~User~ users
        +registerUser(String, String, String, String, String, UserRole) User
        +authenticateUser(String, String) User
        +getUserById(String) Optional~User~
        +getUserByUsername(String) Optional~User~
        +getAllUsers() List~User~
        +updateUser(User) boolean
        +deleteUser(String) boolean
        +changePassword(String, String, String) boolean
        +resetPassword(String) String
        +lockUser(String) boolean
        +unlockUser(String) boolean
        +getUserStatistics() Map~String, Object~
    }

    class AccountService {
        -BankAccountDAO accountDAO
        -UserService userService
        +createAccount(String, AccountType, double) BankAccount
        +getAccountByNumber(String) Optional~BankAccount~
        +getAccountsByUserId(String) List~BankAccount~
        +updateAccount(BankAccount) boolean
        +deleteAccount(String) boolean
        +freezeAccount(String) boolean
        +unfreezeAccount(String) boolean
        +closeAccount(String) boolean
        +getAccountStatistics() Map~String, Object~
    }

    class TransactionService {
        -TransactionDAO transactionDAO
        -BankAccountDAO accountDAO
        -ExecutorService executorService
        +deposit(String, double, String) String
        +withdraw(String, double, String) String
        +transfer(String, String, double, String) String
        +getTransactionById(String) Optional~Transaction~
        +getTransactionsByAccount(String) List~Transaction~
        +getTransactionsByDateRange(String, LocalDateTime, LocalDateTime) List~Transaction~
        +reverseTransaction(String) boolean
        +getTransactionStatistics() Map~String, Object~
        +processConcurrentTransactions(List~TransactionRequest~) List~Future~TransactionResult~~
    }

    class AdminService {
        -AdminDAO adminDAO
        -UserService userService
        -AccountService accountService
        -TransactionService transactionService
        +createAdmin(String, String, String, String, AdminLevel, String) Admin
        +getAdminById(String) Optional~Admin~
        +getAllAdmins() List~Admin~
        +updateAdmin(Admin) boolean
        +deleteAdmin(String) boolean
        +getSystemStatistics() Map~String, Object~
        +generateReport(String, LocalDateTime, LocalDateTime) String
        +auditUserActivity(String) List~String~
        +manageAccountStatus(String, AccountStatus) boolean
    }

    UserService --> UserDAO
    AccountService --> BankAccountDAO
    TransactionService --> TransactionDAO
    AdminService --> AdminDAO
```

### Data Access Layer

```mermaid
classDiagram
    class UserDAO {
        -DatabaseConnection dbConnection
        +createUser(User) boolean
        +getUserById(String) Optional~User~
        +getUserByUsername(String) Optional~User~
        +getUserByEmail(String) Optional~User~
        +getAllUsers() List~User~
        +updateUser(User) boolean
        +deleteUser(String) boolean
        +updateLastLogin(String) boolean
        +updatePassword(String, String) boolean
        +getUserCount() int
        +getActiveUserCount() int
        +mapResultSetToUser(ResultSet) User
    }

    class BankAccountDAO {
        -DatabaseConnection dbConnection
        +createAccount(BankAccount) boolean
        +getAccountByNumber(String) Optional~BankAccount~
        +getAccountById(String) Optional~BankAccount~
        +getAccountsByUserId(String) List~BankAccount~
        +updateAccount(BankAccount) boolean
        +updateBalance(String, double) boolean
        +updateAccountStatus(String, AccountStatus) boolean
        +deleteAccount(String) boolean
        +getAllAccounts() List~BankAccount~
        +getAccountsByStatus(AccountStatus) List~BankAccount~
        +getAccountsByType(AccountType) List~BankAccount~
        +accountNumberExists(String) boolean
        +getTotalAccountCount() int
        +getTotalSystemBalance() double
        +mapResultSetToBankAccount(ResultSet) BankAccount
    }

    class TransactionDAO {
        -DatabaseConnection dbConnection
        +createTransaction(Transaction) boolean
        +getTransactionById(String) Optional~Transaction~
        +getTransactionsByAccount(String) List~Transaction~
        +getTransactionsByAccountAndDateRange(String, LocalDateTime, LocalDateTime) List~Transaction~
        +getAllTransactions() List~Transaction~
        +getTransactionsByType(TransactionType) List~Transaction~
        +getTransactionsByStatus(TransactionStatus) List~Transaction~
        +updateTransaction(Transaction) boolean
        +updateTransactionStatus(String, TransactionStatus) boolean
        +getTotalTransactionCount() int
        +getTotalTransactionAmount(String) double
        +getTotalTransactionAmountByDateRange(String, LocalDateTime, LocalDateTime) double
        +getTotalSystemTransactionVolume() double
        +getRecentTransactions() List~Transaction~
        +getTodayTransactions() List~Transaction~
        +getThisMonthTransactions() List~Transaction~
        +mapResultSetToTransaction(ResultSet) Transaction
    }

    class AdminDAO {
        -DatabaseConnection dbConnection
        +createAdmin(Admin) boolean
        +getAdminById(String) Optional~Admin~
        +getAdminByUserId(String) Optional~Admin~
        +getAdminByUsername(String) Optional~Admin~
        +getAllAdmins() List~Admin~
        +getAdminsByDepartment(String) List~Admin~
        +getAdminsByLevel(AdminLevel) List~Admin~
        +updateAdmin(Admin) boolean
        +updateAdminLevel(String, AdminLevel) boolean
        +updateAdminDepartment(String, String) boolean
        +incrementActionCounter(String) boolean
        +deleteAdmin(String) boolean
        +getTotalAdminCount() int
        +getAdminCountByDepartment(String) int
        +getAdminCountByLevel(AdminLevel) int
        +getMostActiveAdmin() Optional~Admin~
        +mapResultSetToAdmin(ResultSet) Admin
    }

    UserDAO --> DatabaseConnection
    BankAccountDAO --> DatabaseConnection
    TransactionDAO --> DatabaseConnection
    AdminDAO --> DatabaseConnection
```

### Utility Classes

```mermaid
classDiagram
    class DatabaseConnection {
        -String dbUrl
        -String dbUsername
        -String dbPassword
        -String dbDriver
        -BlockingQueue~Connection~ connectionPool
        -BlockingQueue~Connection~ usedConnections
        -DatabaseConnection instance
        +getInstance() DatabaseConnection
        +getConnection() Connection
        +releaseConnection(Connection)
        +testConnection() boolean
        +shutdown()
        -initializeDatabaseConfig()
        -initializeConnectionPool()
        -createConnection() Connection
        -validateConnection(Connection) boolean
    }

    class PasswordUtil {
        +hashPassword(String) String
        +verifyPassword(String, String) boolean
        +generateSecurePassword() String
        +isPasswordStrong(String) boolean
        +getPasswordStrength(String) PasswordStrength
        +validatePasswordRequirements(String) List~String~
        +generateTemporaryPassword() String
        +hashPasswordWithSalt(String, String) String
        +generateSalt() String
    }

    DatabaseConnection --> Connection
    PasswordUtil --> BCrypt
```

## Design Patterns Implemented

### 1. Singleton Pattern
- **Class**: `DatabaseConnection`
- **Purpose**: Ensures only one instance of database connection pool exists
- **Implementation**: Private constructor, static instance, synchronized getInstance() method

### 2. DAO Pattern (Data Access Object)
- **Classes**: `UserDAO`, `BankAccountDAO`, `TransactionDAO`, `AdminDAO`
- **Purpose**: Separates data persistence logic from business logic
- **Benefits**: 
  - Encapsulates database operations
  - Provides consistent interface for data access
  - Enables easy testing and mocking

### 3. Service Layer Pattern
- **Classes**: `UserService`, `AccountService`, `TransactionService`, `AdminService`
- **Purpose**: Encapsulates business logic and orchestrates operations
- **Benefits**:
  - Centralizes business rules
  - Provides transaction management
  - Enables reuse across different interfaces

### 4. Template Method Pattern
- **Class**: `User` (abstract class)
- **Purpose**: Defines skeleton of operations, letting subclasses override specific steps
- **Implementation**: Abstract methods `getUserType()` and `getCapabilities()`

### 5. Strategy Pattern
- **Classes**: Different account types with varying interest rates and limits
- **Purpose**: Allows different algorithms for account behavior
- **Implementation**: Account type-specific initialization in `BankAccount`

## Relationships and Dependencies

### Inheritance Hierarchy
```
User (abstract)
├── Customer
└── Admin
```

### Composition Relationships
- `User` has many `BankAccount` objects
- `BankAccount` has many `Transaction` objects
- `Admin` has a list of permissions

### Association Relationships
- `UserService` uses `UserDAO`
- `AccountService` uses `BankAccountDAO`
- `TransactionService` uses `TransactionDAO`
- `AdminService` uses `AdminDAO`
- All DAOs use `DatabaseConnection`

## Enums and Constants

### UserRole Enum
```java
public enum UserRole {
    CUSTOMER,
    ADMIN,
    MANAGER
}
```

### CustomerType Enum
```java
public enum CustomerType {
    INDIVIDUAL,
    BUSINESS,
    PREMIUM,
    STUDENT
}
```

### AdminLevel Enum
```java
public enum AdminLevel {
    JUNIOR_ADMIN,
    SENIOR_ADMIN,
    SYSTEM_ADMIN,
    SUPER_ADMIN
}
```

### AccountType Enum
```java
public enum AccountType {
    SAVINGS,
    CHECKING,
    FIXED_DEPOSIT,
    CURRENT,
    BUSINESS
}
```

### AccountStatus Enum
```java
public enum AccountStatus {
    ACTIVE,
    FROZEN,
    CLOSED,
    SUSPENDED,
    PENDING_VERIFICATION
}
```

### TransactionType Enum
```java
public enum TransactionType {
    DEPOSIT,
    WITHDRAWAL,
    TRANSFER_IN,
    TRANSFER_OUT,
    INTEREST,
    FEE,
    REFUND,
    PAYMENT
}
```

### TransactionStatus Enum
```java
public enum TransactionStatus {
    PENDING,
    COMPLETED,
    FAILED,
    CANCELLED,
    REVERSED
}
```

## Exception Hierarchy

```mermaid
classDiagram
    class Exception {
        <<Java Exception>>
    }
    
    class InsufficientFundsException {
        -double requestedAmount
        -double availableBalance
        +getRequestedAmount() double
        +getAvailableBalance() double
        +getDetailedMessage() String
    }
    
    class InvalidAccountException {
        -String accountNumber
        +getAccountNumber() String
        +getDetailedMessage() String
    }
    
    class AuthenticationException {
        -String username
        -AuthenticationErrorType errorType
        +getUsername() String
        +getErrorType() AuthenticationErrorType
        +getDetailedMessage() String
        +isAccountBlocked() boolean
    }
    
    class TransactionException {
        -String transactionId
        -TransactionErrorType errorType
        -LocalDateTime timestamp
        +getTransactionId() String
        +getErrorType() TransactionErrorType
        +getTimestamp() LocalDateTime
        +getDetailedMessage() String
        +isRecoverable() boolean
        +isValidationError() boolean
    }
    
    Exception <|-- InsufficientFundsException
    Exception <|-- InvalidAccountException
    Exception <|-- AuthenticationException
    Exception <|-- TransactionException
```

## Database Schema Relationships

### Entity Relationship Diagram

```mermaid
erDiagram
    USERS {
        string user_id PK
        string username UK
        string email UK
        string hashed_password
        string first_name
        string last_name
        string phone_number
        datetime date_created
        datetime last_login
        boolean is_active
        enum role
    }
    
    CUSTOMERS {
        string customer_id PK
        string user_id FK
        enum customer_type
        datetime date_of_birth
        string address
        string city
        string state
        string zip_code
        string country
        boolean is_verified
        int failed_login_attempts
        datetime last_failed_login
    }
    
    ADMINS {
        string admin_id PK
        string user_id FK
        enum admin_level
        string department
        datetime hire_date
        string supervisor_id FK
        int total_actions_performed
        datetime last_action_time
    }
    
    BANK_ACCOUNTS {
        string account_id PK
        string account_number UK
        string user_id FK
        enum account_type
        decimal balance
        decimal minimum_balance
        decimal daily_transaction_limit
        decimal monthly_transaction_limit
        datetime date_created
        datetime last_transaction_date
        enum status
        string currency
        decimal interest_rate
    }
    
    TRANSACTIONS {
        string transaction_id PK
        string account_number FK
        enum transaction_type
        decimal amount
        string description
        datetime timestamp
        enum status
        string reference_number
        string currency
        decimal balance_after_transaction
    }
    
    USERS ||--o{ CUSTOMERS : "extends"
    USERS ||--o{ ADMINS : "extends"
    USERS ||--o{ BANK_ACCOUNTS : "owns"
    BANK_ACCOUNTS ||--o{ TRANSACTIONS : "contains"
    ADMINS ||--o{ ADMINS : "supervises"
```

## Sequence Diagrams

### User Registration Flow

```mermaid
sequenceDiagram
    participant Client
    participant UserService
    participant UserDAO
    participant PasswordUtil
    participant DatabaseConnection
    
    Client->>UserService: registerUser(username, email, password, firstName, lastName, role)
    UserService->>UserService: validateInput()
    UserService->>PasswordUtil: hashPassword(password)
    PasswordUtil-->>UserService: hashedPassword
    UserService->>UserService: createUser()
    UserService->>UserDAO: createUser(user)
    UserDAO->>DatabaseConnection: getConnection()
    DatabaseConnection-->>UserDAO: connection
    UserDAO->>UserDAO: executeInsert()
    UserDAO->>DatabaseConnection: releaseConnection(connection)
    UserDAO-->>UserService: success
    UserService-->>Client: User object
```

### Transaction Processing Flow

```mermaid
sequenceDiagram
    participant Client
    participant TransactionService
    participant BankAccountDAO
    participant TransactionDAO
    participant DatabaseConnection
    
    Client->>TransactionService: deposit(accountNumber, amount, description)
    TransactionService->>BankAccountDAO: getAccountByNumber(accountNumber)
    BankAccountDAO->>DatabaseConnection: getConnection()
    DatabaseConnection-->>BankAccountDAO: connection
    BankAccountDAO-->>TransactionService: account
    TransactionService->>TransactionService: validateTransaction()
    TransactionService->>TransactionService: createTransaction()
    TransactionService->>TransactionDAO: createTransaction(transaction)
    TransactionService->>BankAccountDAO: updateBalance(accountId, newBalance)
    TransactionService-->>Client: transactionId
```

## Design Principles Applied

### 1. SOLID Principles
- **Single Responsibility**: Each class has one reason to change
- **Open/Closed**: Open for extension, closed for modification
- **Liskov Substitution**: Subtypes are substitutable for base types
- **Interface Segregation**: Clients depend only on methods they use
- **Dependency Inversion**: High-level modules don't depend on low-level modules

### 2. DRY (Don't Repeat Yourself)
- Common functionality extracted to utility classes
- Reusable DAO patterns
- Shared exception handling

### 3. Encapsulation
- Private fields with public getters/setters
- Immutable collections returned from getters
- Protected access to internal methods

### 4. Polymorphism
- Abstract User class with concrete Customer and Admin implementations
- Different account types with varying behaviors
- Transaction types with different processing logic

## Performance Considerations

### 1. Connection Pooling
- Database connections are pooled for efficiency
- Configurable pool size and timeout settings
- Automatic connection validation

### 2. Caching Strategy
- In-memory collections for frequently accessed data
- Lazy loading of related entities
- Transaction-level caching

### 3. Multithreading
- Thread-safe connection pool
- Concurrent transaction processing
- Synchronized access to shared resources

### 4. Database Optimization
- Prepared statements for query optimization
- Indexed foreign keys and unique constraints
- Efficient query patterns with proper joins

## Security Considerations

### 1. Password Security
- BCrypt hashing with configurable rounds
- Salt generation for additional security
- Password strength validation

### 2. Input Validation
- Comprehensive validation at service layer
- SQL injection prevention through prepared statements
- XSS protection through proper encoding

### 3. Access Control
- Role-based permissions
- Admin level hierarchy
- Session management

### 4. Audit Trail
- Comprehensive transaction logging
- Admin action tracking
- Failed login attempt monitoring

## Testing Strategy

### 1. Unit Testing
- JUnit 5 for test framework
- Mock objects for dependencies
- Comprehensive coverage of business logic

### 2. Integration Testing
- Database integration tests
- Service layer integration
- End-to-end transaction flows

### 3. Performance Testing
- Connection pool performance
- Concurrent transaction processing
- Database query optimization

## Future Enhancements

### 1. Web Interface
- RESTful API endpoints
- Web-based user interface
- Mobile application support

### 2. Advanced Features
- Investment account types
- Loan management system
- Credit card integration
- International transfers

### 3. Analytics and Reporting
- Advanced reporting engine
- Business intelligence dashboard
- Predictive analytics

### 4. Microservices Architecture
- Service decomposition
- API gateway implementation
- Event-driven architecture
