package com.cinema.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class ProfileController {
    private static double walletBalance = 350.0;

    @FXML private Label usernameLabel;
    @FXML private Label emailLabel;
    @FXML private Label membershipLabel;
    @FXML private Label walletLabel;

    public static void setWalletBalance(double balance) {
        walletBalance = balance;
    }

    @FXML
    public void initialize() {
        usernameLabel.setText("Username: Zeyad");
        emailLabel.setText("Email: zezoherisa7@gmail.com");
        membershipLabel.setText("Membership: VIP");
        walletLabel.setText("Wallet: " + walletBalance + " EGP");
    }

    @FXML
    public void handleBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/fxml/customer_dash.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Customer Dashboard");
            stage.show();
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Navigation failed");
            alert.setHeaderText(null);
            alert.setContentText("Could not return to the dashboard.");
            alert.showAndWait();
            e.printStackTrace();
        }
    }
}
