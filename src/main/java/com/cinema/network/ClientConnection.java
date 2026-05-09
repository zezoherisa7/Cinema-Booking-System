package com.cinema.network;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;

public class ClientConnection {
    private static ClientConnection instance;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    private static final String HOST = "localhost";
    private static final int PORT = 5000;
    private static final int TIMEOUT_MS = 3000;

    private ClientConnection() {
    }

    public static ClientConnection getInstance() {
        if (instance == null) {
            instance = new ClientConnection();
        }
        return instance;
    }

    public boolean connect() {
        try {
            if (socket == null || socket.isClosed()) {
                socket = new Socket();
                socket.connect(new InetSocketAddress(HOST, PORT), TIMEOUT_MS);
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                System.out.println("[Client] Connected to cinema server.");
            }
            return true;
        } catch (Exception e) {
            System.err.println("[Client] Could not connect to server: " + e.getMessage());
            close();
            return false;
        }
    }

    public synchronized String sendRequest(String request) {
        try {
            if (!connect()) {
                return "FAILED;Cannot connect to the cinema server.";
            }

            out.println(request);
            String response = in.readLine();
            if (response == null) {
                throw new Exception("Server closed the connection.");
            }
            return response;
        } catch (Exception e) {
            System.err.println("[Client] Request failed: " + e.getMessage());
            close();
            return "FAILED;Connection to the server was lost.";
        }
    }

    public void close() {
        try {
            if (in != null) {
                in.close();
            }
            if (out != null) {
                out.close();
            }
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            socket = null;
            in = null;
            out = null;
        }
    }
}
