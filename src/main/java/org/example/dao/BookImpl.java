package org.example.dao;

import org.example.connectionManager.ConnectionCloser;
import org.example.dto.Book;
import org.example.dto.User;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookImpl implements BookDao {

    private Connection conn = null;

    public BookImpl(Connection conn) {
        this.conn = conn;
    }

    @Override
    public void getAllBooks() {

    }

    @Override
    public void addBook(Book book) {

    }

    @Override
    public void updateBook(Book book) {

    }

    @Override
    public void deleteBook(Book book) {

    }

    @Override
    public List<Book> findBook(int isbn,String title,String author) throws SQLException {

        ConnectionCloser connectionCloser = new ConnectionCloser();

        List<Book> bookList = new ArrayList<>();

        String findByIsbnSql = """
                    SELECT * FROM book WHERE isbn = ? or title = ? or author = ?;
                """;

        PreparedStatement pstmt = conn.prepareStatement(findByIsbnSql);

        try {
            pstmt.setInt(1, isbn);
            pstmt.setString(2, title);
            pstmt.setString(3, author);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Book book = new Book();
                book.setIsbn(rs.getInt("isbn"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setGenre(rs.getString("genre"));
                book.setAvailable_copies(rs.getInt("available_copies"));
                bookList.add(book);
            }
            return bookList;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }finally {
            connectionCloser.closeStatement(pstmt);
        }
    }

    @Override
    public void borrowBook(User user, int isbn) throws SQLException {

        ConnectionCloser connectionCloser = new ConnectionCloser();

        List<Book> books = findBook(isbn,"","");

        if(!books.isEmpty()) {
            for (Book book_list : books) {
                if(book_list.getIsbn() == isbn && book_list.getAvailable_copies() != 0){
                    int borrowed = book_list.getAvailable_copies() - 1;

                    LocalDate issued = LocalDate.now();

                    LocalDate due_date = issued.plusDays(14);

                    String updateBook = """
                                    UPDATE book SET available_copies = ? WHERE isbn = ?;
                                """;

                    String insertRecord = """
                                    INSERT INTO issued_books(book_id, user_id, issue_date, due_date, return_date) values(?,?,?,?,?)
                                """;


                    PreparedStatement pstmtUpdate = conn.prepareStatement(updateBook);

                    PreparedStatement pstmtInsertRecord = conn.prepareStatement(insertRecord);

                    try{
                        conn.setAutoCommit(false);

                        pstmtUpdate.setInt(1, borrowed);
                        pstmtUpdate.setInt(2, book_list.getIsbn());
                        pstmtUpdate.executeUpdate();

                        pstmtInsertRecord.setInt(1, book_list.getIsbn());
                        pstmtInsertRecord.setDate(3, Date.valueOf(issued));
                        pstmtInsertRecord.setDate(4, Date.valueOf(due_date));
                        pstmtInsertRecord.setInt(2, user.getId());
                        pstmtInsertRecord.setDate(5,null);

                        pstmtInsertRecord.executeUpdate();

                        conn.commit();

                    }catch(SQLException e){
                        conn.rollback();
                        throw new RuntimeException(e);
                    }
                    finally{
                        connectionCloser.closeStatement(pstmtUpdate);
                        connectionCloser.closeStatement(pstmtInsertRecord);
                    }
                }
            }
        }
    }

    @Override
    public void returnBook(int isbn, User user) throws SQLException {
        ConnectionCloser connectionCloser = new ConnectionCloser();

        String selectSql = """
                    SELECT ID FROM issued_books where book_id = ? and user_id = ? and return_date is null LIMIT 1;""";

        String copy = """
                    SELECT available_copies FROM book where isbn = ?;
                """;


        String updateReturn = """
                      UPDATE issued_books SET return_date = ? WHERE ID = ?;
                """;

        String updateCopy = """
                      UPDATE book SET available_copies = ? where isbn = ?;
                """;

        PreparedStatement pstmt = null;
        PreparedStatement pstmtUpdate = null;
        PreparedStatement pstmtUpdateCopy = null;
        PreparedStatement pstmtSelectCopy = null;

        try{
            conn.setAutoCommit(false);

            pstmt = conn.prepareStatement(selectSql);
            pstmtUpdate = conn.prepareStatement(updateReturn);
            pstmtSelectCopy =  conn.prepareStatement(copy);
            pstmtUpdateCopy = conn.prepareStatement(updateCopy);

            pstmt.setInt(1, isbn);
            pstmt.setInt(2,user.getId());

            pstmtSelectCopy.setInt(1, isbn);

            ResultSet rs = pstmt.executeQuery();

            ResultSet copySelect = pstmtSelectCopy.executeQuery();
            copySelect.next();
            int copies = copySelect.getInt("available_copies");
            copies++;
            rs.next();
            int id = rs.getInt("ID");
            pstmtUpdateCopy.setInt(1,copies);
            pstmtUpdateCopy.setInt(2,isbn);


            pstmtUpdate.setDate(1, Date.valueOf(LocalDate.now()));
            pstmtUpdate.setInt(2, id);

            conn.commit();

        }catch(SQLException e){
            conn.rollback();
            System.out.println(e.getMessage());
        }finally {
            connectionCloser.closeStatement(pstmtUpdate);
            connectionCloser.closeStatement(pstmt);
        }

    }

    @Override
    public void borrowedBooks(User user) {

        ConnectionCloser connectionCloser = new ConnectionCloser();

        String borrowedSql = """
                    select title,author,issued_books.due_date, count(*) as taken_copies from book
                    join issued_books on isbn = book_id
                    where issued_books.user_id = ? and issued_books.return_date  is null
                    group by title,author,issued_books.due_date
                """;

        PreparedStatement pstmt = null;

        try{
            pstmt = conn.prepareStatement(borrowedSql);

            pstmt.setInt(1, user.getId());

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                System.out.println(rs.getString("title") + " | " + rs.getString("author") + " | " + rs.getString("due_date") + " | " + rs.getInt("taken_copies"));
            }
        }
        catch(SQLException e){
            System.out.println(e.getMessage());
        }finally {
            connectionCloser.closeStatement(pstmt);
        }

    }

    public void displayBookList(List<Book> bookList){
        for(Book book:bookList){
            printRow(book.getTitle(),book.getAuthor(),book.getGenre(),book.getAvailable_copies());
        }
    }

    private static void printLine() {
        System.out.println("+----------+---------------+-----+");
    }

    private static void printRow(String title, String author, String genre, int available_copies) {
        System.out.printf("| %-15s | %-15s | %-10s | %-2s |%n",title, author, genre, available_copies);
        printLine();
    }
}
