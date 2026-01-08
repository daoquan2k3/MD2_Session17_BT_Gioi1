package ss17;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ss17_gioi1 {
    public static class Book {
        private int id;
        private String title;
        private String author;
        private LocalDate publisherYear;
        private double price;

        public Book() {}
        public Book(int id, String title, String author, LocalDate publisherYear, double price) {
            this.id = id;
            this.title = title;
            this.author = author;
            this.publisherYear = publisherYear;
            this.price = price;
        }

        // Getters and Setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getAuthor() { return author; }
        public void setAuthor(String author) { this.author = author; }
        public LocalDate getPublisherYear() { return publisherYear; }
        public void setPublisherYear(LocalDate publisherYear) { this.publisherYear = publisherYear; }
        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }

        @Override
        public String toString() {
            return String.format("ID: %-3d | Title: %-20s | Author: %-15s | Year: %s | Price: %.2f",
                    id, title, author, publisherYear, price);
        }
    }

    public static class ConnectionDB {
        private static final String url = "jdbc:postgresql://localhost:5432/ss17_gioi1";
        private static final String username = "postgres";
        private static final String password = "kimquan1";

        public static Connection openConnection() {
            try {
                return DriverManager.getConnection(url, username, password);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        public static void closeConnection(Connection conn, CallableStatement callSt) {
            try {
                if (callSt != null) callSt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static class BookManager {

        public static void addBook(Book book) {
            Connection conn = ConnectionDB.openConnection();
            CallableStatement callSt = null;
            try {
                String checkSql = "SELECT count(*) FROM books WHERE book_title = ? AND book_author = ?";
                PreparedStatement ps = conn.prepareStatement(checkSql);
                ps.setString(1, book.getTitle());
                ps.setString(2, book.getAuthor());
                ResultSet rs = ps.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    System.out.println("Lỗi: Sách này đã tồn tại trong hệ thống!");
                    return;
                }

                callSt = conn.prepareCall("{call add_book(?, ?, ?, ?)}");
                callSt.setString(1, book.getTitle());
                callSt.setString(2, book.getAuthor());
                callSt.setDate(3, Date.valueOf(book.getPublisherYear()));
                callSt.setDouble(4, book.getPrice());
                callSt.execute();
                System.out.println("Thêm sách thành công!");
            } catch (Exception e) { e.printStackTrace(); }
            finally { ConnectionDB.closeConnection(conn, callSt); }
        }

        public static void updateBook(int id, Book book) {
            Connection conn = ConnectionDB.openConnection();
            CallableStatement callSt = null;
            try {
                callSt = conn.prepareCall("{call update_book(?, ?, ?, ?, ?)}");
                callSt.setInt(1, id);
                callSt.setString(2, book.getTitle());
                callSt.setString(3, book.getAuthor());
                callSt.setDate(4, Date.valueOf(book.getPublisherYear()));
                callSt.setDouble(5, book.getPrice());
                callSt.execute();
                System.out.println("Cập nhật hoàn tất!");
            } catch (Exception e) { e.printStackTrace(); }
            finally { ConnectionDB.closeConnection(conn, callSt); }
        }

        public static void deleteBook(int id) {
            Connection conn = ConnectionDB.openConnection();
            CallableStatement callSt = null;
            try {
                callSt = conn.prepareCall("{call delete_book(?)}");
                callSt.setInt(1, id);
                callSt.execute();
                System.out.println("Đã xóa sách ID: " + id);
            } catch (Exception e) { e.printStackTrace(); }
            finally { ConnectionDB.closeConnection(conn, callSt); }
        }

        public static List<Book> listAllBooks() {
            return fetchBooks("{call list_all_books(?)}", null);
        }

        public static List<Book> findBooksByAuthor(String author) {
            return fetchBooks("{call find_book_by_author(?, ?)}", author);
        }

        // Hàm helper dùng chung cho các procedure trả về Cursor
        private static List<Book> fetchBooks(String sql, String authorParam) {
            List<Book> list = new ArrayList<>();
            Connection conn = ConnectionDB.openConnection();
            CallableStatement callSt = null;
            try {
                conn.setAutoCommit(false);
                callSt = conn.prepareCall(sql);
                callSt.setObject(1, "book_cursor", Types.OTHER);
                if (authorParam != null) {
                    callSt.setString(2, authorParam);
                }
                callSt.execute();

                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery("FETCH ALL IN \"book_cursor\"");
                while (rs.next()) {
                    list.add(new Book(
                            rs.getInt("book_id"),
                            rs.getString("book_title"),
                            rs.getString("book_author"),
                            rs.getDate("published_year").toLocalDate(),
                            rs.getDouble("price")
                    ));
                }
                conn.commit();
            } catch (Exception e) { e.printStackTrace(); }
            finally { ConnectionDB.closeConnection(conn, callSt); }
            return list;
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n--- QUẢN LÝ THƯ VIỆN ---");
            System.out.println("1. Thêm sách");
            System.out.println("2. Hiển thị tất cả");
            System.out.println("3. Cập nhật sách");
            System.out.println("4. Xóa sách");
            System.out.println("5. Tìm theo tác giả");
            System.out.println("0. Thoát");
            System.out.print("Chọn: ");
            int choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1:
                    Book b = new Book();
                    System.out.print("Tiêu đề: "); b.setTitle(sc.nextLine());
                    System.out.print("Tác giả: "); b.setAuthor(sc.nextLine());
                    System.out.print("Ngày xuất bản (yyyy-mm-dd): "); b.setPublisherYear(LocalDate.parse(sc.nextLine()));
                    System.out.print("Giá: "); b.setPrice(Double.parseDouble(sc.nextLine()));
                    BookManager.addBook(b);
                    break;
                case 2:
                    BookManager.listAllBooks().forEach(System.out::println);
                    break;
                case 3:
                    System.out.print("Nhập ID cần sửa: ");
                    int idU = Integer.parseInt(sc.nextLine());
                    Book bu = new Book();
                    System.out.print("Tiêu đề mới: "); bu.setTitle(sc.nextLine());
                    System.out.print("Tác giả mới: "); bu.setAuthor(sc.nextLine());
                    System.out.print("Ngày mới: "); bu.setPublisherYear(LocalDate.parse(sc.nextLine()));
                    System.out.print("Giá mới: "); bu.setPrice(Double.parseDouble(sc.nextLine()));
                    BookManager.updateBook(idU, bu);
                    break;
                case 4:
                    System.out.print("Nhập ID cần xóa: ");
                    BookManager.deleteBook(Integer.parseInt(sc.nextLine()));
                    break;
                case 5:
                    System.out.print("Tên tác giả: ");
                    String au = sc.nextLine();
                    BookManager.findBooksByAuthor(au).forEach(System.out::println);
                    break;
                case 0:
                    return;
            }
        }
    }
}