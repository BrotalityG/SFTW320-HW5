//* *****************************************************************************
//* Class: HW05Server
//* Author: Branden Stahl
//* Created: November 30, 2026
//* Modified: November 30, 2026
//*
//* Purpose: Answer read-only inventory requests received over a TCP socket.
//*
//* Attributes:
//*   PORT - TCP port used by the server and client.
//*   PRODUCT_CODES - Inventory product codes, ordered by product number.
//*   QUANTITIES - Stock quantities corresponding to PRODUCT_CODES.
//*   PRICES - Dollar prices corresponding to PRODUCT_CODES.
//*
//* Methods:
//*   main - Listen for clients and serve each connection.
//*   serveClient - Read requests and send one response per line.
//*   processRequest - Validate a request and find the requested inventory value.
//*   getRestockList - List the product codes whose stock quantity is zero.
//* *****************************************************************************

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class HW05Server {
    private static final int PORT = 25565;
    private static final String[] PRODUCT_CODES = {
        "P0001", "P0002", "P0003", "P0004", "P0005", "P0006",
        "P0007", "P0008", "P0009", "P0010", "P0011"
    };
    private static final int[] QUANTITIES = {
        3, 0, 135, 4, 2, 15, 12, 5677, 432, 0, 0
    };
    private static final String[] PRICES = {
        "10.95", "24.99", "16.00", "28.00", "450.56", "21.50",
        "36.50", "0.50", "3.99", "16.01", "17.95"
    };

    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("Inventory server listening on port " + PORT + ".");
            while (true) {
                try (Socket client = server.accept()) {
                    System.out.println("Client connected: " + client.getInetAddress());
                    serveClient(client);
                } catch (IOException exception) {
                    System.err.println("Client connection error: " + exception.getMessage());
                }
            }
        } catch (IOException exception) {
            System.err.println("Server error: " + exception.getMessage());
        }
    }

    private static void serveClient(Socket client) throws IOException {
        BufferedReader input = new BufferedReader(new InputStreamReader(
                client.getInputStream(), StandardCharsets.UTF_8));
        PrintWriter output = new PrintWriter(new OutputStreamWriter(
                client.getOutputStream(), StandardCharsets.UTF_8), true);

        String request;
        while ((request = input.readLine()) != null) {
            output.println(processRequest(request));
            if (output.checkError()) {
                throw new IOException("Unable to send the response to the client.");
            }
        }
    }

    private static String processRequest(String request) {
        String[] parts = request.trim().toUpperCase(Locale.ROOT).split("\\s+");
        String command = parts[0];

        if (command.equals("RESTOCK") && parts.length == 1) {
            return getRestockList();
        }
        if ((!command.equals("PRICE") && !command.equals("QUANTITY"))
                || parts.length != 2) {
            return "Invalid request. Use PRICE <code>, QUANTITY <code>, or RESTOCK.";
        }

        String productCode = parts[1];
        for (int index = 0; index < PRODUCT_CODES.length; index++) {
            if (PRODUCT_CODES[index].equals(productCode)) {
                if (command.equals("PRICE")) {
                    return "Price of " + productCode + ": $" + PRICES[index];
                }
                return "Quantity of " + productCode + ": " + QUANTITIES[index];
            }
        }
        return "Invalid product code: " + productCode + ".";
    }

    private static String getRestockList() {
        StringBuilder codes = new StringBuilder();
        for (int index = 0; index < PRODUCT_CODES.length; index++) {
            if (QUANTITIES[index] == 0) {
                if (codes.length() > 0) {
                    codes.append(", ");
                }
                codes.append(PRODUCT_CODES[index]);
            }
        }
        return codes.length() == 0
                ? "No items require restocking."
                : "Items requiring restock: " + codes;
    }
}
