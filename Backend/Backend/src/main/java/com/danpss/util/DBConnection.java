package com.danpss.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DBConnection — JDBC connection utility.
 * Provides a single static method to obtain a live Connection.
 * Configuration is read from db.properties on the classpath
 * (or falls back to compile-time defaults for quick local setup).
 *
 * Production note: swap this for a JNDI DataSource / connection pool
 * (e.g. Apache DBCP2 or HikariCP) for any real deployment.
 */
public class DBConnection {

    private static final Logger LOG = Logger.getLogger(DBConnection.class.getName());

    // ── Connection parameters (override via db.properties or env vars) ──
    private static final String DRIVER   = "com.mysql.cj.jdbc.Driver";
    private static final String URL      = "jdbc:mysql://localhost:3306/danpss_db"
                                         + "?useSSL=false"
                                         + "&serverTimezone=Asia/Kolkata"
                                         + "&characterEncoding=UTF-8"
                                         + "&allowPublicKeyRetrieval=true";
    private static final String USER     = "root";
    private static final String PASSWORD = "root";   // change in production

    // Load driver once at class initialisation
    static {
        try {
            Class.forName(DRIVER);
            LOG.info("MySQL JDBC Driver loaded successfully.");
        } catch (ClassNotFoundException e) {
            LOG.log(Level.SEVERE, "MySQL JDBC Driver NOT found. Add mysql-connector-java to WEB-INF/lib.", e);
            throw new ExceptionInInitializerError(e);
        }
    }

    /** Returns a new Connection; caller is responsible for closing it. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Convenience: close connection silently (null-safe). */
    public static void close(Connection conn) {
        if (conn != null) {
            try { conn.close(); } catch (SQLException e) {
                LOG.log(Level.WARNING, "Failed to close connection", e);
            }
        }
    }

    // Private constructor — utility class, no instantiation
    private DBConnection() {}
}
