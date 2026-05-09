package com.cinema.controller;

import com.cinema.model.Customer;
import com.cinema.model.MovieShow;
import com.cinema.model.Show;
import com.cinema.network.ClientConnection;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public class CustomerDashboardController {
    @FXML private Label welcomeLabel;
    @FXML private Label walletLabel;
    @FXML private TableView<Show> showsTable;
    @FXML private TableColumn<Show, String> titleColumn;
    @FXML private TableColumn<Show, String> timeColumn;
    @FXML private TableColumn<Show, Double> priceColumn;
    @FXML private TextField seatNumberField;

    private Customer currentCustomer;
    private Timeline refreshTimer;
    private final ObservableList<Show> availableShowsList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        currentCustomer = new Customer("Zeyad", "zeyad@aast.edu", "VIP", 350.0);
        welcomeLabel.setText("Welcome, " + currentCustomer.getUsername());
        updateWalletUI();

        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        timeColumn.setCellValueFactory(new PropertyValueFactory<>("time"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("ticketPrice"));
        showsTable.setItems(availableShowsList);

        loadShowsFromServer(false);
        refreshTimer = new Timeline(new KeyFrame(Duration.seconds(3), event -> loadShowsFromServer(false)));
        refreshTimer.setCycleCount(Timeline.INDEFINITE);
        refreshTimer.play();
    }

    @FXML
    public void handleChargeWallet() {
        currentCustomer.addFunds(100.0);
        updateWalletUI();
        showAlert("Wallet charged", "100 EGP was added to your wallet.", Alert.AlertType.INFORMATION);
    }

    @FXML
    public void handleBookTicket() {
        Show selectedShow = showsTable.getSelectionModel().getSelectedItem();
        String seatNumber = seatNumberField.getText().trim();

        if (selectedShow == null) {
            showAlert("Missing selection", "Choose a movie first.", Alert.AlertType.WARNING);
            return;
        }
        if (seatNumber.isEmpty()) {
            showAlert("Missing seat", "Enter a seat number.", Alert.AlertType.WARNING);
            return;
        }
        if (currentCustomer.getWalletBalance() < selectedShow.getTicketPrice()) {
            showAlert("Booking failed", "Your wallet balance is not enough.", Alert.AlertType.ERROR);
            return;
        }

        Thread thread = new Thread(() -> {
            String response = ClientConnection.getInstance().sendRequest("BOOK;" + selectedShow.getTitle() + ";" + seatNumber + ";" + selectedShow.getTicketPrice());
            Platform.runLater(() -> {
                if (!response.startsWith("SUCCESS")) {
                    showAlert("Booking failed", response.replaceFirst("^FAILED;?", ""), Alert.AlertType.ERROR);
                    return;
                }

                currentCustomer.pay(selectedShow.getTicketPrice());
                updateWalletUI();
                showAlert("Booking confirmed", "Seat " + seatNumber + " was booked for " + selectedShow.getTitle() + ".", Alert.AlertType.INFORMATION);
                seatNumberField.clear();
            });
        });
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    public void handleLogout(ActionEvent event) {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/fxml/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Login");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleOpenSeatSelection(ActionEvent event) {
        Show selectedShow = showsTable.getSelectionModel().getSelectedItem();
        if (selectedShow == null) {
            showAlert("Missing selection", "Choose a movie first.", Alert.AlertType.WARNING);
            return;
        }
        SeatSelectionController.setSelectedShow(selectedShow);
        switchScene(event, "/com/fxml/seat_selection.fxml", "Seat Selection");
    }

    @FXML
    public void handleOpenBookingHistory(ActionEvent event) {
        switchScene(event, "/com/fxml/booking_history.fxml", "Booking History");
    }

    @FXML
    public void handleOpenProfile(ActionEvent event) {
        ProfileController.setWalletBalance(currentCustomer.getWalletBalance());
        switchScene(event, "/com/fxml/profile.fxml", "Profile");
    }

    private void loadShowsFromServer(boolean showErrors) {
        Thread thread = new Thread(() -> {
            String response = ClientConnection.getInstance().sendRequest("GET_SHOWS");
            Platform.runLater(() -> updateShowsFromResponse(response, showErrors));
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void updateShowsFromResponse(String response, boolean showErrors) {
        String[] tokens = response.split(";", -1);
        if (tokens.length > 0 && tokens[0].equalsIgnoreCase("SHOW_LIST")) {
            availableShowsList.clear();
            for (int i = 1; i < tokens.length; i++) {
                String[] showData = tokens[i].split(",", -1);
                if (showData.length == 3) {
                    try {
                        availableShowsList.add(new MovieShow(String.valueOf(i), showData[0], showData[1], Double.parseDouble(showData[2]), "General", 120));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        } else if (showErrors) {
            showAlert("Load failed", tokens.length > 1 ? tokens[1] : "Could not load shows.", Alert.AlertType.ERROR);
        }
    }

    private void updateWalletUI() {
        walletLabel.setText("Wallet: " + currentCustomer.getWalletBalance() + " EGP");
    }

    private void switchScene(ActionEvent event, String fxmlPath, String title) {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }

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
