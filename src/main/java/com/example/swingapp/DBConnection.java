package com.example.swingapp;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * DBConnection — reads config.properties from classpath and provides connections.
 *
 * Ensure src/main/resources/config.properties exists with keys:
 * db.url, db.user, db.password
 */
public class DBConnection {
    private static String url;
    private static String user;
    private static String password;

    static {
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("config.properties")) {
            Properties props = new Properties();
            if (in == null) {
                throw new RuntimeException("config.properties not found in classpath. Put it in src/main/resources/");
            }
            props.load(in);
            url = props.getProperty("db.url");
            user = props.getProperty("db.user");
            password = props.getProperty("db.password");
        } catch (IOException e) {
            throw new RuntimeException("Failed to load DB configuration", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
