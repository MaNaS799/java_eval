package com.example.examreview.jdbc;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * ============================================================================
 * [JDBC Architecture & Connectivity Utility]
 * ============================================================================
 * Demonstrates Core Java JDBC Architecture:
 * 1. Driver Loading & Registration: Loads MySQL (prod) or H2 (dev/test) driver.
 * 2. Connection Factory: Provides java.sql.Connection instances via DriverManager.
 * 3. Dynamic Property Binding: Synchronized with Spring Datasource configuration
 *    while operating independently via native java.sql API.
 * ============================================================================
 */
@Component
public class JdbcConnectionUtil {

    // Default connection parameters (matching default H2 in-memory dev profile)
    private static String url = "jdbc:h2:mem:examreviewdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE;MODE=MySQL";
    private static String username = "sa";
    private static String password = "";
    private static String driverClassName = "org.h2.Driver";

    @Value("${spring.datasource.url:jdbc:h2:mem:examreviewdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE;MODE=MySQL}")
    private String injectedUrl;
 // manas ki mummyy aand
    @Value("${spring.datasource.username:sa}")
    private String injectedUsername;

    @Value("${spring.datasource.password:}")
    private String injectedPassword;

    @Value("${spring.datasource.driver-class-name:org.h2.Driver}")
    private String injectedDriverClassName;

    @PostConstruct
    public void init() {
        // [JDBC Architecture] Dynamically wire datasource configuration from Spring environment
        url = this.injectedUrl;
        username = this.injectedUsername;
        password = this.injectedPassword != null ? this.injectedPassword : "";
        driverClassName = this.injectedDriverClassName;
    }

    /**
     * [JDBC Architecture: java.sql.DriverManager]
     * Obtains a physical database connection using DriverManager.getConnection(...).
     *
     * @return an active java.sql.Connection to the target database
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        try {
            if (driverClassName != null && !driverClassName.isBlank()) {
                Class.forName(driverClassName);
            }
        } catch (ClassNotFoundException e) {
            // Driver may already be registered via JDBC 4.0 ServiceLoader mechanism
        }
        return DriverManager.getConnection(url, username, password);
    }

    public static String getUrl() {
        return url;
    }

    public static String getUsername() {
        return username;
    }

    public static String getDriverClassName() {
        return driverClassName;
    }
}
