package com.cinema;

import com.cinema.network.CinemaServer;
import com.cinema.network.ClientConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClientMain extends Application {
    @Override
    public void start(Stage primaryStage) {
        try {
            if (!ClientConnection.getInstance().connect()) {
                Thread serverThread = new Thread(() -> CinemaServer.main(new String[0]));
                serverThread.setDaemon(true);
                serverThread.start();

                Thread.sleep(500);
                ClientConnection.getInstance().connect();
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/fxml/login.fxml"));
            Parent root = loader.load();

            primaryStage.setTitle("Cinema Ticket System");
            primaryStage.setScene(new Scene(root, 650, 450));
            primaryStage.setResizable(false);
            primaryStage.show();
        } catch (Exception e) {
            System.err.println("Could not start application: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void stop() throws Exception {
        ClientConnection.getInstance().close();
        super.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
