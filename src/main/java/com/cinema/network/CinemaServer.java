package com.cinema.network;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class CinemaServer {
    private static final int PORT = 5000;
    private static final List<ShowRecord> SHOWS = new ArrayList<>();
    private static final List<String> BOOKINGS = new ArrayList<>();

    static {
        SHOWS.add(new ShowRecord("Alita: Battle Angel", "06:00 PM", 120.0));
        SHOWS.add(new ShowRecord("Scarface", "09:00 PM", 100.0));
        SHOWS.add(new ShowRecord("Resident Evil", "11:30 PM", 150.0));
    }

    public static void main(String[] args) {
        System.out.println("[Server] Starting on port " + PORT);
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                new ClientHandler(serverSocket.accept()).start();
            }
        } catch (Exception e) {
            System.err.println("[Server] " + e.getMessage());
        }
    }

    private static String buildShowListResponse() {
        StringBuilder response = new StringBuilder("SHOW_LIST");
        synchronized (SHOWS) {
            for (ShowRecord show : SHOWS) {
                response.append(';')
                        .append(clean(show.title))
                        .append(',')
                        .append(clean(show.time))
                        .append(',')
                        .append(show.price);
            }
        }
        return response.toString();
    }

    private static String clean(String value) {
        return value.replace(";", " ").replace(",", " ");
    }

    private static class ShowRecord {
        private final String title;
        private final String time;
        private double price;

        private ShowRecord(String title, String time, double price) {
            this.title = title;
            this.time = time;
            this.price = price;
        }
    }

    private static class ClientHandler extends Thread {
        private final Socket socket;

        private ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
            ) {
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    out.println(handleRequest(inputLine));
                }
            } catch (Exception e) {
                System.out.println("[Server] Client disconnected: " + e.getMessage());
            } finally {
                try {
                    socket.close();
                } catch (Exception ignored) {
                }
            }
        }

        private String handleRequest(String inputLine) {
            String[] tokens = inputLine.split(";", -1);
            String command = tokens.length == 0 ? "" : tokens[0];

            if (command.equalsIgnoreCase("LOGIN")) {
                if (tokens.length < 3) {
                    return "FAILED;Missing username or password";
                }
                if (tokens[1].equalsIgnoreCase("admin") && tokens[2].equals("admin123")) {
                    return "SUCCESS;ADMIN";
                }
                if (tokens[1].equalsIgnoreCase("zeyad") && tokens[2].equals("123")) {
                    return "SUCCESS;CUSTOMER";
                }
                return "FAILED;Invalid username or password";
            }

            if (command.equalsIgnoreCase("GET_SHOWS")) {
                return buildShowListResponse();
            }

            if (command.equalsIgnoreCase("GET_BOOKINGS")) {
                return buildBookingsResponse();
            }

            if (command.equalsIgnoreCase("ADD_SHOW")) {
                if (tokens.length < 4) {
                    return "FAILED;Missing show data";
                }
                try {
                    double price = Double.parseDouble(tokens[3]);
                    synchronized (SHOWS) {
                        SHOWS.add(new ShowRecord(tokens[1], tokens[2], price));
                    }
                    return "SUCCESS";
                } catch (NumberFormatException e) {
                    return "FAILED;Invalid ticket price";
                }
            }

            if (command.equalsIgnoreCase("UPDATE_PRICE")) {
                if (tokens.length < 3) {
                    return "FAILED;Missing show title or price";
                }
                try {
                    double price = Double.parseDouble(tokens[2]);
                    synchronized (SHOWS) {
                        for (ShowRecord show : SHOWS) {
                            if (show.title.equalsIgnoreCase(tokens[1])) {
                                show.price = price;
                                return "SUCCESS";
                            }
                        }
                    }
                    return "FAILED;Show not found";
                } catch (NumberFormatException e) {
                    return "FAILED;Invalid ticket price";
                }
            }

            if (command.equalsIgnoreCase("DELETE_SHOW")) {
                if (tokens.length < 2) {
                    return "FAILED;Missing show title";
                }
                synchronized (SHOWS) {
                    Iterator<ShowRecord> iterator = SHOWS.iterator();
                    while (iterator.hasNext()) {
                        if (iterator.next().title.equalsIgnoreCase(tokens[1])) {
                            iterator.remove();
                            return "SUCCESS";
                        }
                    }
                }
                return "FAILED;Show not found";
            }

            if (command.equalsIgnoreCase("BOOK")) {
                if (tokens.length < 3) {
                    return "FAILED;Missing booking data";
                }
                String price = tokens.length >= 4 ? clean(tokens[3]) : "0.0";
                synchronized (BOOKINGS) {
                    BOOKINGS.add(clean(tokens[1]) + "," + clean(tokens[2]) + "," + price + ",ACTIVE");
                }
                return "SUCCESS";
            }

            return "FAILED;Unknown command";
        }
    }

    private static String buildBookingsResponse() {
        StringBuilder response = new StringBuilder("BOOKING_LIST");
        synchronized (BOOKINGS) {
            for (String booking : BOOKINGS) {
                response.append(';').append(clean(booking));
            }
        }
        return response.toString();
    }
}
