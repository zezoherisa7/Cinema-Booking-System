package com.cinema.controller;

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
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public class AdminDashboardController {
    @FXML private TableView<Show> adminShowsTable;
    @FXML private TableColumn<Show, String> adminTitleCol;
    @FXML private TableColumn<Show, String> adminTimeCol;
    @FXML private TableColumn<Show, Double> adminPriceCol;
    @FXML private TextField movieTitleInput;
    @FXML private TextField movieTimeInput;
    @FXML private TextField moviePriceInput;
    @FXML private TextField updatePriceInput;
    @FXML private ListView<String> bookingsListView;

    private Timeline refreshTimer;
    private final ObservableList<Show> adminShowsList = FXCollections.observableArrayList();
    private final ObservableList<String> bookingsList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        adminTitleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        adminTimeCol.setCellValueFactory(new PropertyValueFactory<>("time"));
        adminPriceCol.setCellValueFactory(new PropertyValueFactory<>("ticketPrice"));
        adminShowsTable.setItems(adminShowsList);
        bookingsListView.setItems(bookingsList);

        refreshFromServer(false);
        refreshTimer = new Timeline(new KeyFrame(Duration.seconds(3), event -> refreshFromServer(false)));
        refreshTimer.setCycleCount(Timeline.INDEFINITE);
        refreshTimer.play();
    }

    @FXML
    public void handleAddNewShow() {
        String title = movieTitleInput.getText().trim();
        String time = movieTimeInput.getText().trim();
        Double price = parsePrice(moviePriceInput.getText().trim());

        if (title.isEmpty() || time.isEmpty() || price == null) {
            showAlert("Invalid input", "Enter a title, time, and valid price.", Alert.AlertType.WARNING);
            return;
        }

        runServerCommand("ADD_SHOW;" + title + ";" + time + ";" + price, "Show added.", () -> {
            movieTitleInput.clear();
            movieTimeInput.clear();
            moviePriceInput.clear();
            refreshFromServer(false);
        });
    }

    @FXML
    public void handleUpdatePrice() {
        Show selectedShow = adminShowsTable.getSelectionModel().getSelectedItem();
        Double newPrice = parsePrice(updatePriceInput.getText().trim());

        if (selectedShow == null) {
            showAlert("Missing selection", "Choose a show to update.", Alert.AlertType.WARNING);
            return;
        }
        if (newPrice == null) {
            showAlert("Invalid input", "Enter a valid new price.", Alert.AlertType.WARNING);
            return;
        }

        runServerCommand("UPDATE_PRICE;" + selectedShow.getTitle() + ";" + newPrice, "Price updated.", () -> {
            updatePriceInput.clear();
            refreshFromServer(false);
        });
    }

    @FXML
    public void handleDeleteShow() {
        Show selectedShow = adminShowsTable.getSelectionModel().getSelectedItem();
        if (selectedShow == null) {
            showAlert("Missing selection", "Choose a show to delete.", Alert.AlertType.WARNING);
            return;
        }

        runServerCommand("DELETE_SHOW;" + selectedShow.getTitle(), "Show deleted.", () -> refreshFromServer(false));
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
            showAlert("Error", "Could not load login.", Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    private void refreshFromServer(boolean showErrors) {
        loadShowsFromServer(showErrors);
        loadBookingsFromServer(showErrors);
    }

    private void loadShowsFromServer(boolean showErrors) {
        Thread thread = new Thread(() -> {
            String response = ClientConnection.getInstance().sendRequest("GET_SHOWS");
            Platform.runLater(() -> updateShowsFromResponse(response, showErrors));
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void loadBookingsFromServer(boolean showErrors) {
        Thread thread = new Thread(() -> {
            String response = ClientConnection.getInstance().sendRequest("GET_BOOKINGS");
            Platform.runLater(() -> updateBookingsFromResponse(response, showErrors));
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void updateShowsFromResponse(String response, boolean showErrors) {
        String[] tokens = response.split(";", -1);
        if (tokens.length > 0 && tokens[0].equalsIgnoreCase("SHOW_LIST")) {
            adminShowsList.clear();
            for (int i = 1; i < tokens.length; i++) {
                String[] showData = tokens[i].split(",", -1);
                if (showData.length == 3) {
                    try {
                        adminShowsList.add(new MovieShow(String.valueOf(i), showData[0], showData[1], Double.parseDouble(showData[2]), "General", 120));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        } else if (showErrors) {
            showAlert("Load failed", tokens.length > 1 ? tokens[1] : "Could not load shows.", Alert.AlertType.ERROR);
        }
    }

    private void updateBookingsFromResponse(String response, boolean showErrors) {
        String[] tokens = response.split(";", -1);
        if (tokens.length > 0 && tokens[0].equalsIgnoreCase("BOOKING_LIST")) {
            bookingsList.clear();
            for (int i = 1; i < tokens.length; i++) {
                if (!tokens[i].isEmpty()) {
                    bookingsList.add(tokens[i]);
                }
            }
        } else if (showErrors) {
            showAlert("Load failed", tokens.length > 1 ? tokens[1] : "Could not load bookings.", Alert.AlertType.ERROR);
        }
    }

    private void runServerCommand(String command, String successMessage, Runnable afterSuccess) {
        Thread thread = new Thread(() -> {
            String response = ClientConnection.getInstance().sendRequest(command);
            Platform.runLater(() -> {
                String[] tokens = response.split(";", -1);
                if (tokens.length > 0 && tokens[0].equalsIgnoreCase("SUCCESS")) {
                    showAlert("Success", successMessage, Alert.AlertType.INFORMATION);
                    afterSuccess.run();
                } else {
                    showAlert("Server error", tokens.length > 1 ? tokens[1] : "The operation failed.", Alert.AlertType.ERROR);
                }
            });
        });
        thread.setDaemon(true);
        thread.start();
    }

    private Double parsePrice(String text) {
        try {
            double price = Double.parseDouble(text);
            return price >= 0 ? price : null;
        } catch (NumberFormatException e) {
            return null;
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
