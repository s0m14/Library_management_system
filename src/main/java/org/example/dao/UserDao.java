package org.example.dao;

import org.example.dto.User;

public interface UserDao {

    //Inserting new user to database (registration)
    void save(User user);

    //Updating first name of the user
    void updateFirstName(String current, String newFirstName);

    //Updating last name of the user
    void updateLastName(String current, String newLastName);

    //Updating email of the user

    void updateEmail(User user, String current, String newEmail);

    //Deleting the user
    void delete(User user);

    //Retrieving a user with specified id
    void findById(int id);

    //Selecting all users
    void getAllUser();

    //Log in
    User login(User user,String email, String password);

}
