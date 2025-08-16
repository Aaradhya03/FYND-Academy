package com.bankease.utils;

import io.github.cdimascio.dotenv.Dotenv;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * DatabaseConnection utility class for managing MySQL database connections.
 * Implements connection pooling and environment variable configuration.
 * 
 * @author Aaradhya
 * @version 1.0
 */
public class DatabaseConnection {
    
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);
    
    // Database configuration
    private static String dbUrl;
    private static String dbUsername;
    private static String dbPassword;
    private static String dbDriver;
    
    // Connection pool configuration - Simplified for better performance
    private static final int MAX_POOL_SIZE = 20;
    private static final int INITIAL_POOL_SIZE = 10;
    private static final int CONNECTION_TIMEOUT = 10; // seconds - reduced for faster response
    
    // Connection pool - Simplified structure
    private static final BlockingQueue<Connection> connectionPool = new ArrayBlockingQueue<>(MAX_POOL_SIZE);
    
    // Singleton instance
    private static DatabaseConnection instance;
    
    // Static initialization
    static {
        initializeDatabaseConfig();
        initializeConnectionPool();
    }
    
    /**
     * Private constructor for singleton pattern.
     */
    private DatabaseConnection() {
        // Private constructor to prevent instantiation
    }
    
    /**
     * Gets the singleton instance of DatabaseConnection.
     * 
     * @return the DatabaseConnection instance
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    /**
     * Initializes database configuration from environment variables.
     */
    private static void initializeDatabaseConfig() {
        try {
            // Try to load environment variables from .env file
            Dotenv dotenv = null;
            try {
                dotenv = Dotenv.load();
            } catch (Exception e) {
                // Silently fall back to defaults
            }
            
            // Get database configuration from environment variables or use defaults
            if (dotenv != null) {
                dbUrl = dotenv.get("DB_URL", "jdbc:mysql://localhost:3306/bankease");
                dbUsername = dotenv.get("DB_USERNAME", "root");
                dbPassword = dotenv.get("DB_PASSWORD", "");
                dbDriver = dotenv.get("DB_DRIVER", "com.mysql.cj.jdbc.Driver");
            } else {
                // Use system properties or defaults
                dbUrl = System.getProperty("DB_URL", "jdbc:mysql://localhost:3306/bankease");
                dbUsername = System.getProperty("DB_USERNAME", "root");
                dbPassword = System.getProperty("DB_PASSWORD", "");
                dbDriver = System.getProperty("DB_DRIVER", "com.mysql.cj.jdbc.Driver");
            }
            
            // Load the MySQL driver
            Class.forName(dbDriver);
            
        } catch (ClassNotFoundException e) {
            logger.error("MySQL driver not found: {}", e.getMessage());
            throw new RuntimeException("MySQL driver not found", e);
        } catch (Exception e) {
            logger.error("Failed to initialize database configuration: {}", e.getMessage());
            throw new RuntimeException("Database configuration failed", e);
        }
    }
    
    /**
     * Initializes the connection pool with initial connections.
     */
    private static void initializeConnectionPool() {
        try {
            for (int i = 0; i < INITIAL_POOL_SIZE; i++) {
                Connection connection = createConnection();
                if (connection != null) {
                    connectionPool.offer(connection);
                }
            }
        } catch (Exception e) {
            logger.error("Failed to initialize connection pool: {}", e.getMessage());
            throw new RuntimeException("Connection pool initialization failed", e);
        }
    }
    
    /**
     * Creates a new database connection.
     * 
     * @return the created connection
     * @throws SQLException if connection creation fails
     */
    private static Connection createConnection() throws SQLException {
        Properties props = new Properties();
        props.setProperty("user", dbUsername);
        props.setProperty("password", dbPassword);
        props.setProperty("useSSL", "false");
        props.setProperty("allowPublicKeyRetrieval", "true");
        props.setProperty("serverTimezone", "UTC");
        props.setProperty("autoReconnect", "true");
        props.setProperty("useUnicode", "true");
        props.setProperty("characterEncoding", "UTF-8");
        // Performance optimizations
        props.setProperty("cachePrepStmts", "true");
        props.setProperty("prepStmtCacheSize", "250");
        props.setProperty("prepStmtCacheSqlLimit", "2048");
        props.setProperty("useServerPrepStmts", "true");
        props.setProperty("useLocalSessionState", "true");
        props.setProperty("rewriteBatchedStatements", "true");
        props.setProperty("cacheResultSetMetadata", "true");
        props.setProperty("cacheServerConfiguration", "true");
        props.setProperty("elideSetAutoCommits", "true");
        props.setProperty("maintainTimeStats", "false");
        
        return DriverManager.getConnection(dbUrl, props);
    }
    
    /**
     * Gets a connection from the pool.
     * 
     * @return the database connection
     * @throws SQLException if connection acquisition fails
     */
    public Connection getConnection() throws SQLException {
        try {
            // Try to get a connection from the pool
            Connection connection = connectionPool.poll(CONNECTION_TIMEOUT, TimeUnit.SECONDS);
            
            if (connection == null) {
                // Pool is empty, create a new connection if under max size
                if (connectionPool.size() < MAX_POOL_SIZE) {
                    connection = createConnection();
                } else {
                    throw new SQLException("Connection pool exhausted. All connections are in use.");
                }
            } else {
                // Check if the connection is still valid
                if (!connection.isValid(5)) {
                    connection.close();
                    connection = createConnection();
                }
            }
            
            return connection;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("Connection acquisition interrupted", e);
        }
    }
    
    /**
     * Returns a connection to the pool.
     * 
     * @param connection the connection to return
     */
    public void releaseConnection(Connection connection) {
        if (connection != null) {
            try {
                // Reset connection state
                if (!connection.isClosed()) {
                    connection.setAutoCommit(true);
                    
                    // Return to pool if it's not full
                    if (connectionPool.size() < MAX_POOL_SIZE) {
                        connectionPool.offer(connection);
                    } else {
                        // Pool is full, close the connection
                        connection.close();
                    }
                }
            } catch (SQLException e) {
                try {
                    connection.close();
                } catch (SQLException ex) {
                    // Ignore close errors
                }
            }
        }
    }
    
    /**
     * Closes all connections in the pool.
     */
    public void closeAllConnections() {
        // Close all connections in the pool
        connectionPool.forEach(this::closeConnection);
        connectionPool.clear();
    }
    
    /**
     * Closes a single connection.
     * 
     * @param connection the connection to close
     */
    private void closeConnection(Connection connection) {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            // Ignore close errors
        }
    }
    
    /**
     * Tests the database connection.
     * 
     * @return true if connection is successful
     */
    public boolean testConnection() {
        try (Connection connection = getConnection()) {
            return connection.isValid(5);
        } catch (SQLException e) {
            return false;
        }
    }
    
    /**
     * Gets the database URL.
     * 
     * @return the database URL
     */
    public String getDbUrl() {
        return dbUrl;
    }
    
    /**
     * Gets the database username.
     * 
     * @return the database username
     */
    public String getDbUsername() {
        return dbUsername;
    }
    
    /**
     * Gets the database driver.
     * 
     * @return the database driver
     */
    public String getDbDriver() {
        return dbDriver;
    }
    
    /**
     * Gets the maximum pool size.
     * 
     * @return the maximum pool size
     */
    public int getMaxPoolSize() {
        return MAX_POOL_SIZE;
    }
    
    /**
     * Gets the current pool size.
     * 
     * @return the current pool size
     */
    public int getCurrentPoolSize() {
        return connectionPool.size();
    }
    
    /**
     * Shuts down the database connection manager.
     */
    public void shutdown() {
        closeAllConnections();
    }
}
