//* *****************************************************************************
//* Class: HW05Client
//* Author: Branden Stahl
//* Created: November 30, 2026
//* Modified: November 30, 2026
//*
//* Purpose: Connect to the inventory server at startup, let the user request
//*          prices, quantities, or restock information, and print its responses.
//*
//* Attributes:
//*   PORT - TCP port used by the server and client.
//*
//* Methods:
//*   main - Connect to the server and manage console and network resources.
//*   runMenu - Collect requests, send them, and display server responses.
//* *****************************************************************************

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class HW05Client {
    private static final int PORT = 25565;

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        try (Socket socket = new Socket(host, PORT);
             BufferedReader serverInput = new BufferedReader(new InputStreamReader(
                     socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter serverOutput = new PrintWriter(new OutputStreamWriter(
                     socket.getOutputStream(), StandardCharsets.UTF_8), true);
             BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in))) {
            System.out.println("Connected to inventory server at " + host + ":" + PORT + ".");
            runMenu(keyboard, serverInput, serverOutput);
        } catch (IOException exception) {
            System.err.println("Connection error: " + exception.getMessage());
        }
    }

    private static void runMenu(BufferedReader keyboard, BufferedReader serverInput,
                                PrintWriter serverOutput) throws IOException {
        while (true) {
            System.out.println("\n1. Price\n2. Quantity\n3. Restock");
            System.out.print("Choose an option: ");
            System.out.flush();
            String choice = keyboard.readLine();

            String request;
            switch (choice.trim()) {
                case "1":
                case "2":
                    System.out.print("Enter product code (for example, P0001): ");
                    System.out.flush();
                    String code = keyboard.readLine();
                    if (code == null) {
                        return;
                    }
                    request = (choice.trim().equals("1") ? "PRICE " : "QUANTITY ")
                            + code.trim();
                    break;
                case "3":
                    request = "RESTOCK";
                    break;
                default:
                    System.out.println("Invalid selection. Enter 1, 2, or 3.");
                    continue;
            }

            serverOutput.println(request);
            if (serverOutput.checkError()) {
                throw new IOException("Unable to send the request to the server.");
            }
            String response = serverInput.readLine();
            if (response == null) {
                System.out.println("The server closed the connection.");
                return;
            }
            System.out.println(response);
        }
    }
}
