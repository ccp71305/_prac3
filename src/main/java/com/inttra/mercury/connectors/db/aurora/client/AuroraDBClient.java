package com.inttra.mercury.connectors.db.aurora.client;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 * Aurora DB Client & Connection Management
 */
public class AuroraDBClient {
    private static Connection conn = null;

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.jdbc.Driver").newInstance();
            conn = DriverManager.getConnection("jdbc:mysql://localhost/test?" + "user=minty&password=greatsqldb");
        } catch (Exception ex) {
            // handle the error
        }
    }
}
