package com.example.demo1;

import javax.swing.*;
import java.io.*;
import java.net.*;
import java.util.HashMap;
import java.util.Map;

public class HelloController {
    private PrintWriter out;
    private JTextArea textArea;
    private JTextField textField;
    private JButton sendButton;
    private String clientId;
    private static Map<String, String> userCredentials = new HashMap<>(); // Simple in-memory user storage

    public HelloController() {
    }

    public void start(JTextArea textArea, JTextField textField, JButton sendButton) {
        this.textArea = textArea;
        this.textField = textField;
        this.sendButton = sendButton;

        this.textField.addActionListener(e -> sendMessage());
        this.sendButton.addActionListener(e -> sendMessage());

        try {
            Socket socket = new Socket("localhost", 5000);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            this.clientId = JOptionPane.showInputDialog(null, "Enter your display name:", "Client ID", JOptionPane.PLAIN_MESSAGE);
            out.println(clientId + " has joined the chat.");

            new Thread(() -> {
                try {
                    String response;
                    while ((response = in.readLine()) != null) {
                        this.textArea.append(response + "\n");
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }).start();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Unable to connect to the server. Please make sure the server is running.", "Connection Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    public boolean authenticateUser() {
        boolean authenticated = false;
        while (!authenticated) {
            String[] options = {"Login", "Signup"};
            int choice = JOptionPane.showOptionDialog(null, "Would you like to Login or Signup?", "Authentication",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, options, options[0]);

            String username = JOptionPane.showInputDialog(null, "Enter your username:", "Authentication", JOptionPane.PLAIN_MESSAGE);
            String password = JOptionPane.showInputDialog(null, "Enter your password:", "Authentication", JOptionPane.PLAIN_MESSAGE);

            if (choice == 0) {
                authenticated = login(username, password);
            } else if (choice == 1) {
                authenticated = signup(username, password);
            }
        }
        return authenticated;
    }

    private boolean login(String username, String password) {
        if (userCredentials.containsKey(username) && userCredentials.get(username).equals(password)) {
            JOptionPane.showMessageDialog(null, "Login successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
            return true;
        } else {
            JOptionPane.showMessageDialog(null, "Invalid username or password. Please try again.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private boolean signup(String username, String password) {
        if (userCredentials.containsKey(username)) {
            JOptionPane.showMessageDialog(null, "Username already exists. Please try again.", "Signup Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        } else {
            userCredentials.put(username, password);
            JOptionPane.showMessageDialog(null, "Signup successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
            return true;
        }
    }

    private void sendMessage() {
        if (out != null) {
            String message = textField.getText();
            if (message.trim().isEmpty()) {
                return;
            }
            out.println(clientId + ": " + message);
            textField.setText("");
        } else {
            JOptionPane.showMessageDialog(null, "Not connected to the server. Unable to send message.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
