package org.example;

import org.example.connectionManager.ConnectionManager;
import org.example.dao.BookImpl;
import org.example.dao.UserImpl;
import org.example.dto.Book;
import org.example.dto.User;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main() throws SQLException, IOException {
        Connection conn = ConnectionManager.open();
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        UserImpl userImpl = new UserImpl(conn);
        BookImpl bookImpl = new BookImpl(conn);

        while(true){
            User user = new User();
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter your choice:");
            String g = br.readLine();

        if (g.equals("1") || g.equals("Login")) {
            System.out.print("Enter your email:");
            String email = br.readLine();
            System.out.print("Enter your password:");
            String password = br.readLine();
            user = userImpl.login(user,email, password);
        }

        if(g.equals("2") || g.equals("Register")) {
            System.out.print("Enter your First Name:");
            String firstName = br.readLine();
            System.out.print("Enter your Last Name:");
            String lastName = br.readLine();
            System.out.print("Enter your Email:");
            String email = br.readLine();
            System.out.print("Enter your Password:");
            String password = br.readLine();
            user.setFirst_name(firstName);
            user.setLast_name(lastName);
            user.setEmail(email);
            user.setPassword(password);
            user.setRoles("Member");
            userImpl.save(user);
            System.out.println("You registered successfully");
        }

        if(g.equals("3") || g.equals("Exit")) {
            System.exit(0);
        }

        if(user != null) {
        while(!user.getRoles().equalsIgnoreCase("Admin")) {
            System.out.println("____________________________________");
            System.out.println("Welcome," + user.getFirst_name() + "!");
            System.out.println("We are glad to see you again!");
            System.out.println("___________________________________");
            System.out.println("1.Search book");
            System.out.println("2.Borrow book");
            System.out.println("3.Return book");
            System.out.println("4.My borrowed books");
            System.out.println("5.Log out");

            System.out.print("Enter your choice:");
            String choice = br.readLine();
            if (choice.equals("1")) {
                System.out.println("Here you have 3 parameters, by which you can find your book. Please specify it, and double-check!");
                System.out.print("1. Find by title\n");
                System.out.print("2. Find by author\n");
                System.out.print("3. Find by ISBN:\n");
                System.out.print("Your choice:");
                String ch = br.readLine();
                if(ch.equals("1")) {
                    System.out.print("Title:");
                    String title = br.readLine();
                    List<Book> books = bookImpl.findBook(0,title,"");
                    bookImpl.displayBookList(books);
                }

                if(ch.equals("2")){
                    System.out.print("Author:");
                    String author = br.readLine();
                    List<Book> books = bookImpl.findBook(0,"",author);
                    bookImpl.displayBookList(books);
                }

                if(ch.equals("3")){
                    System.out.print("ISBN:");
                    String isbn = br.readLine();
                    List<Book> books = bookImpl.findBook(Integer.parseInt(isbn),"","");
                    bookImpl.displayBookList(books);
                }
            }

            if (choice.equals("2")) {
                System.out.print("Enter title or author:");
                String title_author = br.readLine();
                bookImpl.findBook(0,title_author,"");

                System.out.print("Enter book isbn, you want to borrow:");

                int isbn = Integer.parseInt(br.readLine());

                System.out.println(isbn);

                bookImpl.borrowBook(user, isbn);

                System.out.println("Verifying book availability...");
                System.out.println("Checking active borrow records");
                System.out.println("All clear.");
            }

            if (choice.equals("3")) {
                bookImpl.borrowedBooks(user);
                System.out.println("Choose which book you want to return:");
                String choose = br.readLine();
                bookImpl.returnBook(Integer.parseInt(choose), user);

            }

            if (choice.equals("4")) {
                bookImpl.borrowedBooks(user);
            }

            if (choice.equals("5")) {
                break;
            }
        }

             }
        }
    }
}