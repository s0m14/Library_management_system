package org.example.connectionManager;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionManager {
    private static final String url = "db.url";
    private static final String username = "db.username";
    private static final String password = "db.password";

    public static Connection open() throws SQLException{
        try {
            return DriverManager.getConnection(
            PropertiesUtil.getProperty(url),
                    PropertiesUtil.getProperty(username),
                    PropertiesUtil.getProperty(password));
        }
        catch (SQLException e){
            throw e;
        }
    }
}
