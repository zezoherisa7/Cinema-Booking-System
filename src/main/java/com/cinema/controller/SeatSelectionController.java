package com.cinema.controller;

import com.cinema.model.Show;
import com.cinema.network.ClientConnection;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class SeatSelectionController {
    private static Show selectedShow;

    @FXML private Label movieTitleLabel;
    @FXML private Label selectedSeatLabel;
    @FXML private GridPane seatsGrid;

    private final Set<String> bookedSeats = new HashSet<>();
    private String selectedSeat;

    public static void setSelectedShow(Show show) {
        selectedShow = show;
    }

    @FXML
    public void initialize() {
        if (selectedShow != null) {
            movieTitleLabel.setText(selectedShow.getTitle() + " - " + selectedShow.getTime());
        } else {
            movieTitleLabel.setText("No movie selected");
        }
        bookedSeats.add("A1");
        bookedSeats.add("B3");
        bookedSeats.add("C5");
        buildSeatGrid();
    }

    @FXML
    public void handleConfirmBooking() {
        if (selectedShow == null) {
            showAlert("Missing movie", "Go back and choose a movie first.", Alert.AlertType.WARNING);
            return;
        }
        if (selectedSeat == null) {
            showAlert("Missing seat", "Choose a seat first.", Alert.AlertType.WARNING);
            return;
        }

        String response = ClientConnection.getInstance().sendRequest("BOOK;" + selectedShow.getTitle() + ";" + selectedSeat + ";" + selectedShow.getTicketPrice());
        if (response.startsWith("SUCCESS")) {
            bookedSeats.add(selectedSeat);
            showAlert("Booking confirmed", "Seat " + selectedSeat + " was booked.", Alert.AlertType.INFORMATION);
            buildSeatGrid();
        } else {
            showAlert("Booking failed", response.replaceFirst("^FAILED;?", ""), Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void handleBack(ActionEvent event) {
        switchScene(event, "/com/fxml/customer_dash.fxml", "Customer Dashboard");
    }

    private void buildSeatGrid() {
        seatsGrid.getChildren().clear();
        String[] rows = {"A", "B", "C", "D", "E"};
        for (int row = 0; row < rows.length; row++) {
            for (int col = 1; col <= 8; col++) {
                String seat = rows[row] + col;
                Button button = new Button(seat);
                button.setPrefSize(54, 34);
                if (bookedSeats.contains(seat)) {
                    button.setDisable(true);
                    button.setStyle("-fx-background-color: #d9534f; -fx-text-fill: white;");
                } else if (seat.equals(selectedSeat)) {
                    button.setStyle("-fx-background-color: #ff9800; -fx-text-fill: white; -fx-font-weight: bold;");
                } else {
                    button.setStyle("-fx-background-color: #4caf50; -fx-text-fill: white;");
                }
                button.setOnAction(event -> selectSeat(seat));
                seatsGrid.add(button, col - 1, row);
            }
        }
    }

    private void selectSeat(String seat) {
        selectedSeat = seat;
        selectedSeatLabel.setText("Selected seat: " + seat);
        buildSeatGrid();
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
}
