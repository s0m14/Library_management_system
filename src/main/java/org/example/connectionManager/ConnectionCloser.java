package org.example.connectionManager;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class ConnectionCloser {

    public void closeConnection(Connection connection){
        if(connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public void closeStatement(Statement statement){
        if(statement != null) {
            try {
                statement.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
