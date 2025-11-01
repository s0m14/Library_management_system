package org.example.dao;

import at.favre.lib.crypto.bcrypt.BCrypt;
import org.example.connectionManager.ConnectionCloser;
import org.example.dto.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserImpl implements UserDao {

    Connection conn = null;

    public UserImpl(Connection conn) {
        this.conn = conn;
    }

    @Override
    public void save(User user) {

        String saveSql = """
                   INSERT INTO users(first_name, last_name, email,roles,password) values (?,?,?,?,?)
                """;

        ConnectionCloser connectionCloser = new ConnectionCloser();

        PreparedStatement pstmt = null;

        try {

            pstmt =  conn.prepareStatement(saveSql);

            String bcrypt = BCrypt.withDefaults().hashToString(12, user.getPassword().toCharArray());

            pstmt.setString(1, user.getFirst_name());
            pstmt.setString(2, user.getLast_name());
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getRoles());
            pstmt.setString(5, bcrypt);

            pstmt.executeUpdate();


        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        finally {
            connectionCloser.closeConnection(conn);
            connectionCloser.closeStatement(pstmt);
        }
    }

    @Override
    public void updateFirstName(String current, String newFirstName) {
        String updateFirstNameSql = """
                   UPDATE users SET first_name = ? WHERE first_name = ?;
        """;

        PreparedStatement pstmt = null;

        ConnectionCloser connectionCloser = new ConnectionCloser();


        try{
            pstmt =  conn.prepareStatement(updateFirstNameSql);
            pstmt.setString(1, newFirstName);
            pstmt.setString(2, current);

            pstmt.executeUpdate();
        }
        catch (SQLException e){
            throw new RuntimeException(e);
        }finally {
            connectionCloser.closeStatement(pstmt);
        }
    }

    @Override
    public void updateLastName(String current, String newLastName) {

    }

    @Override
    public void updateEmail(User user, String current, String newEmail) {

    }

    @Override
    public void delete(User user) {

    }

    @Override
    public void findById(int id) {

    }

    @Override
    public void getAllUser() {

    }

    @Override
    public User login(User user,String email, String password) {

        ConnectionCloser connectionCloser = new ConnectionCloser();

        String retrieveLogin = """
                    SELECT * FROM users WHERE email = ?;
                """;

        PreparedStatement pstmt = null;

        try {
            pstmt = conn.prepareStatement(retrieveLogin);
            pstmt.setString(1, email);

            ResultSet resultSet = pstmt.executeQuery();

            while(resultSet.next()){
               String hashedPasswordFromDb = resultSet.getString("password");

               BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), hashedPasswordFromDb);
                if(result.verified){
                    user.setId(resultSet.getInt("id"));
                    user.setFirst_name(resultSet.getString("first_name"));
                    user.setLast_name(resultSet.getString("last_name"));
                    user.setEmail(resultSet.getString("email"));
                    user.setRoles(resultSet.getString("roles"));
                    System.out.println("Login successful");
                }
            }
            return user;
        }
        catch (SQLException e) {
            throw new RuntimeException(e);
        }finally {
            connectionCloser.closeStatement(pstmt);
        }
    }
}
