package org.example.dao;


import org.example.dto.Book;
import org.example.dto.User;

import java.sql.SQLException;
import java.util.List;

public interface BookDao {

    void getAllBooks();

    void addBook(Book book);

    void updateBook(Book book);

    void deleteBook(Book book);


    List<Book> findBook(int isbn,String title, String author) throws SQLException;

    void borrowBook(User user, int isbn) throws SQLException;

    void borrowedBooks(User user);

    void returnBook(int isbn, User user) throws SQLException;

}
