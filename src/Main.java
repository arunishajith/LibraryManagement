import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import db.DBConnection;

public class Main extends Application {

    private TableView<Book> tableView;
    private ObservableList<Book> bookList = FXCollections.observableArrayList();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        Label titleLabel = new Label(" Library Management");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // TableView setup
        tableView = new TableView<>();
        TableColumn<Book, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Book, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        TableColumn<Book, String> authorCol = new TableColumn<>("Author");
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));
        TableColumn<Book, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));

        tableView.getColumns().addAll(idCol, titleCol, authorCol, priceCol);
        tableView.setItems(bookList);
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Buttons
        Button addBtn = new Button("Add Book");
        Button viewBtn = new Button("View All Books");
        Button searchBtn = new Button("Search Book");
        Button deleteBtn = new Button("Delete Book");
        Button exitBtn = new Button("Exit");

        addBtn.setOnAction(e -> addBook());
        viewBtn.setOnAction(e -> loadBooks());
        searchBtn.setOnAction(e -> searchBook());
        deleteBtn.setOnAction(e -> deleteBook());
        exitBtn.setOnAction(e -> primaryStage.close());

        HBox buttonRow1 = new HBox(10, addBtn, viewBtn, searchBtn);
        HBox buttonRow2 = new HBox(10, deleteBtn, exitBtn);
        buttonRow1.setStyle("-fx-alignment: center;");
        buttonRow2.setStyle("-fx-alignment: center;");

        VBox root = new VBox(20, titleLabel, tableView, buttonRow1, buttonRow2);
        root.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: #f0f0f0;");

        Scene scene = new Scene(root, 600, 400);
        primaryStage.setTitle("Library Management");
        primaryStage.setScene(scene);
        primaryStage.show();

        loadBooks(); // load books initially
    }

    private void addBook() {
        TextInputDialog titleDialog = new TextInputDialog();
        titleDialog.setHeaderText("Enter Book Title:");
        String title = titleDialog.showAndWait().orElse("");
        if (title.isEmpty()) return;

        TextInputDialog authorDialog = new TextInputDialog();
        authorDialog.setHeaderText("Enter Author Name:");
        String author = authorDialog.showAndWait().orElse("");
        if (author.isEmpty()) return;

        TextInputDialog priceDialog = new TextInputDialog();
        priceDialog.setHeaderText("Enter Book Price:");
        String priceStr = priceDialog.showAndWait().orElse("");
        if (priceStr.isEmpty()) return;

        double price = Double.parseDouble(priceStr);

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO books(title, author, price) VALUES (?, ?, ?)"
            );
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setDouble(3, price);
            ps.executeUpdate();

            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Book Added Successfully!");
            alert.showAndWait();
            loadBooks(); // refresh table
        } catch (Exception e) {
            showError(e);
        }
    }

    private void loadBooks() {
        bookList.clear();
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM books ORDER BY id");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                bookList.add(new Book(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getDouble("price")
                ));
            }
        } catch (Exception e) {
            showError(e);
        }
    }

    private void searchBook() {
        TextInputDialog searchDialog = new TextInputDialog();
        searchDialog.setHeaderText("Enter Book ID to Search:");
        String input = searchDialog.showAndWait().orElse("");
        if (input.isEmpty()) return;

        int id = Integer.parseInt(input);
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM books WHERE id = ?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION,
                        "Book Found:\nTitle: " + rs.getString("title") +
                                "\nAuthor: " + rs.getString("author") +
                                "\nPrice: " + rs.getDouble("price"));
                alert.showAndWait();
            } else {
                Alert alert = new Alert(Alert.AlertType.WARNING, "Book not found!");
                alert.showAndWait();
            }
        } catch (Exception e) {
            showError(e);
        }
    }

    private void deleteBook() {
        TextInputDialog deleteDialog = new TextInputDialog();
        deleteDialog.setHeaderText("Enter Book ID to Delete:");
        String input = deleteDialog.showAndWait().orElse("");
        if (input.isEmpty()) return;

        int id = Integer.parseInt(input);
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("DELETE FROM books WHERE id = ?");
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Book Deleted Successfully!");
                alert.showAndWait();
                loadBooks();
            } else {
                Alert alert = new Alert(Alert.AlertType.WARNING, "Book not found!");
                alert.showAndWait();
            }
        } catch (Exception e) {
            showError(e);
        }
    }

    private void showError(Exception e) {
        Alert alert = new Alert(Alert.AlertType.ERROR, e.getMessage());
        alert.showAndWait();
        e.printStackTrace();
    }

    // Book class for TableView
    public static class Book {
        private final int id;
        private final String title;
        private final String author;
        private final double price;

        public Book(int id, String title, String author, double price) {
            this.id = id;
            this.title = title;
            this.author = author;
            this.price = price;
        }

        public int getId() { return id; }
        public String getTitle() { return title; }
        public String getAuthor() { return author; }
        public double getPrice() { return price; }
    }
}
