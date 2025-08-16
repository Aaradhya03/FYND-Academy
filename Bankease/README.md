# BankEase – Console-Based Java Banking System

## 📋 Project Overview

BankEase is a fully functional console-based Banking Management System built in Java that demonstrates advanced programming concepts including:

- **Object-Oriented Programming** (Inheritance, Polymorphism, Encapsulation)
- **Collections Framework** (ArrayList, HashMap, Stream API)
- **File I/O Operations** (Transaction logging, data persistence)
- **Multithreading** (Concurrent transaction processing)
- **JDBC with MySQL** (Database integration and CRUD operations)
- **Exception Handling** (Custom exceptions, error management)
- **Java 8+ Features** (Lambdas, Stream API, java.time)

## 🏗️ Project Structure

```
Bankease/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── com/
│   │   │   │   └── bankease/
│   │   │   │       ├── models/
│   │   │   │       ├── services/
│   │   │   │       ├── dao/
│   │   │   │       ├── exceptions/
│   │   │   │       ├── utils/
│   │   │   │       └── main/
│   │   │   └── resources/
│   │   └── test/
│   │       └── java/
│   │           └── com/
│   │               └── bankease/
├── docs/
├── logs/
├── pom.xml
└── README.md
```

## 🚀 Features

### Account Management
- User registration and authentication
- Admin panel with elevated privileges
- Account creation with different types (Savings, Checking)
- Account status management (Active, Frozen, Closed)

### Transaction Operations
- **Deposit**: Add funds to account with validation
- **Withdraw**: Remove funds with overdraft protection
- **Transfer**: Move funds between accounts
- **Transaction History**: View detailed transaction logs
- **Real-time Balance**: Instant balance updates

### Data Persistence
- **MySQL Database**: Primary data storage
- **File I/O**: Transaction logging and backup
- **In-Memory Collections**: Fast data access

### Advanced Features
- **Multithreading**: Concurrent transaction processing
- **Exception Handling**: Custom exceptions for banking scenarios
- **Stream API**: Data filtering and analysis
- **Lambda Expressions**: Functional programming patterns

## 🛠️ Prerequisites

- **Java 11+** (JDK 11 or higher)
- **MySQL 8.0+** (Database server)
- **Maven 3.6+** (Build tool)
- **Git** (Version control)

## 📦 Installation & Setup

### 1. Clone the Repository
```bash
git clone <repository-url>
cd Bankease
```

### 2. Database Setup
```sql
-- Create database
CREATE DATABASE bankease;
USE bankease;

-- Create tables (see docs/database_schema.sql)
```

### 3. Environment Configuration
Create `.env` file in project root:
```env
DB_URL=jdbc:mysql://localhost:3306/bankease
DB_USERNAME=your_username
DB_PASSWORD=your_password
DB_DRIVER=com.mysql.cj.jdbc.Driver
```

### 4. Build and Run
```bash
# Compile the project
mvn clean compile

# Run tests
mvn test

# Run the application
mvn exec:java -Dexec.mainClass="com.bankease.main.BankEaseApplication"
```

## 🎯 Usage Guide

### Starting the Application
```bash
java -jar bankease.jar
```

### User Operations
1. **Register**: Create a new account
2. **Login**: Access your account
3. **Deposit**: Add money to your account
4. **Withdraw**: Remove money from your account
5. **Transfer**: Send money to another account
6. **View History**: Check transaction logs
7. **Check Balance**: View current balance

### Admin Operations
1. **View All Users**: List all registered users
2. **Account Management**: Freeze/unfreeze accounts
3. **Transaction Audit**: Review all transactions
4. **System Statistics**: View banking statistics

## 🧪 Testing

Run the test suite:
```bash
mvn test
```

Test coverage includes:
- Account creation and management
- Transaction operations
- Exception handling
- Database operations
- Multithreading scenarios

## 🐳 Docker Deployment

### Build Docker Image
```bash
docker build -t bankease .
```

### Run with Docker Compose
```bash
docker-compose up -d
```

## 📊 Database Schema

### Tables
- **users**: User account information
- **bank_accounts**: Bank account details
- **transactions**: Transaction history
- **admin_logs**: Administrative actions

### Relationships
- One-to-Many: User → Bank Accounts
- One-to-Many: Bank Account → Transactions
- One-to-Many: Admin → Admin Logs

## 🔒 Security Features

- **Password Encryption**: Secure password storage
- **Session Management**: Secure user sessions
- **Input Validation**: Prevent SQL injection and invalid data
- **Transaction Logging**: Audit trail for all operations
- **Account Freezing**: Admin can freeze suspicious accounts

## 🚨 Exception Handling

### Custom Exceptions
- `InsufficientFundsException`: Insufficient balance for withdrawal
- `InvalidAccountException`: Invalid account number
- `AuthenticationException`: Login failure
- `TransactionException`: Transaction processing errors

### Error Recovery
- Automatic rollback on failed transactions
- Graceful handling of database connection issues
- File-based backup for critical data

## 📈 Performance Features

- **Connection Pooling**: Efficient database connections
- **Caching**: In-memory data caching
- **Multithreading**: Concurrent transaction processing
- **Stream Processing**: Efficient data operations

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 👨‍💻 Author

**Aaradhya** - Console-based Banking System Developer

## 🆘 Support

For support and questions:
- Create an issue in the repository
- Check the documentation in `/docs`
- Review the test cases for usage examples

---

**BankEase** - Making Banking Simple and Secure! 🏦✨
