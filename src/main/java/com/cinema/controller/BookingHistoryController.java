package com.cinema.controller;

import com.cinema.network.ClientConnection;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.io.IOException;

public class BookingHistoryController {
    @FXML private TableView<BookingRow> historyTable;
    @FXML private TableColumn<BookingRow, String> bookingIdCol;
    @FXML private TableColumn<BookingRow, String> movieTitleCol;
    @FXML private TableColumn<BookingRow, String> seatCol;
    @FXML private TableColumn<BookingRow, String> priceCol;
    @FXML private TableColumn<BookingRow, String> statusCol;

    private final ObservableList<BookingRow> bookings = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        bookingIdCol.setCellValueFactory(data -> data.getValue().bookingIdProperty());
        movieTitleCol.setCellValueFactory(data -> data.getValue().movieProperty());
        seatCol.setCellValueFactory(data -> data.getValue().seatProperty());
        priceCol.setCellValueFactory(data -> data.getValue().priceProperty());
        statusCol.setCellValueFactory(data -> data.getValue().statusProperty());
        historyTable.setItems(bookings);
        loadBookings();
    }

    @FXML
    public void handleCancelTicket() {
        BookingRow selectedBooking = historyTable.getSelectionModel().getSelectedItem();
        if (selectedBooking == null) {
            showAlert("Missing selection", "Choose a booking first.", Alert.AlertType.WARNING);
            return;
        }
        selectedBooking.statusProperty().set("CANCELLED");
        historyTable.refresh();
    }

    @FXML
    public void handlePrintTicket() {
        BookingRow selectedBooking = historyTable.getSelectionModel().getSelectedItem();
        if (selectedBooking == null) {
            showAlert("Missing selection", "Choose a booking first.", Alert.AlertType.WARNING);
            return;
        }
        showAlert("Ticket", "Ticket ready for " + selectedBooking.movieProperty().get() + ", seat " + selectedBooking.seatProperty().get() + ".", Alert.AlertType.INFORMATION);
    }

    @FXML
    public void handleBackToDashboard(ActionEvent event) {
        switchScene(event, "/com/fxml/customer_dash.fxml", "Customer Dashboard");
    }

    private void loadBookings() {
        Thread thread = new Thread(() -> {
            String response = ClientConnection.getInstance().sendRequest("GET_BOOKINGS");
            Platform.runLater(() -> updateBookings(response));
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void updateBookings(String response) {
        bookings.clear();
        String[] tokens = response.split(";", -1);
        if (tokens.length == 0 || !tokens[0].equalsIgnoreCase("BOOKING_LIST")) {
            return;
        }
        for (int i = 1; i < tokens.length; i++) {
            String[] data = tokens[i].split(",", -1);
            if (data.length >= 4) {
                bookings.add(new BookingRow(String.valueOf(i), data[0], data[1], data[2], data[3]));
            }
        }
    }

    private void switchScene(ActionEvent event, String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(title);
            stage.show();
        } catch (IOException e) {
            showAlert("Navigation failed", "Could not open the requested page.", Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class BookingRow {
        private final SimpleStringProperty bookingId;
        private final SimpleStringProperty movie;
        private final SimpleStringProperty seat;
        private final SimpleStringProperty price;
        private final SimpleStringProperty status;

        public BookingRow(String bookingId, String movie, String seat, String price, String status) {
            this.bookingId = new SimpleStringProperty(bookingId);
            this.movie = new SimpleStringProperty(movie);
            this.seat = new SimpleStringProperty(seat);
            this.price = new SimpleStringProperty(price);
            this.status = new SimpleStringProperty(status);
        }

        public SimpleStringProperty bookingIdProperty() { return bookingId; }
        public SimpleStringProperty movieProperty() { return movie; }
        public SimpleStringProperty seatProperty() { return seat; }
        public SimpleStringProperty priceProperty() { return price; }
        public SimpleStringProperty statusProperty() { return status; }
    }
}
