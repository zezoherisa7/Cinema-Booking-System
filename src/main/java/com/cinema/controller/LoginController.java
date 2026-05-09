package com.cinema.controller;

import com.cinema.network.ClientConnection;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;

    @FXML
    public void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter a username and password.");
            return;
        }

        statusLabel.setText("Checking credentials...");
        Thread networkThread = new Thread(() -> {
            String response = ClientConnection.getInstance().sendRequest("LOGIN;" + username + ";" + password);

            Platform.runLater(() -> {
                String[] responseTokens = response.split(";", -1);
                if (responseTokens[0].equalsIgnoreCase("SUCCESS") && responseTokens.length > 1) {
                    if (responseTokens[1].equalsIgnoreCase("ADMIN")) {
                        switchScene(event, "/com/fxml/admin_dash.fxml", "Admin Dashboard");
                    } else {
                        switchScene(event, "/com/fxml/customer_dash.fxml", "Customer Dashboard");
                    }
                } else {
                    String errorMessage = responseTokens.length > 1 ? responseTokens[1] : "Login failed.";
                    statusLabel.setText(errorMessage);
                }
            });
        });
        networkThread.setDaemon(true);
        networkThread.start();
    }

    @FXML
    public void handleGoToRegister(ActionEvent event) {
        switchScene(event, "/com/fxml/register.fxml", "Register");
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
            statusLabel.setText("Could not load the requested screen.");
            e.printStackTrace();
        }
    }
}
