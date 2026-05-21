package com.example.demo1;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class Client {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 5000;

    private Socket socket;
    private PrintWriter out;
    private JTextArea textArea;
    private JTextField textField;
    private String clientName;

    public Client(String clientName) {
        this.clientName = clientName;

        JFrame frame = new JFrame(clientName);
        textArea = new JTextArea();
        textField = new JTextField(50);
        JButton sendButton = new JButton("Send");

        textArea.setEditable(false);
        textArea.setLineWrap(true);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(textField, BorderLayout.CENTER);
        panel.add(sendButton, BorderLayout.EAST);

        frame.setLayout(new BorderLayout());
        frame.add(new JScrollPane(textArea), BorderLayout.CENTER);
        frame.add(panel, BorderLayout.SOUTH);

        frame.setSize(400, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        connectToServer();

        sendButton.addActionListener(e -> sendMessage());
        textField.addActionListener(e -> sendMessage());
    }

    private void connectToServer() {
        try {
            socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            out.println(clientName);

            new Thread(() -> {
                try {
                    String response;
                    while ((response = in.readLine()) != null) {
                        textArea.append(response + "\n");
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }).start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void sendMessage() {
        String message = textField.getText();
        if (message != null && !message.trim().isEmpty()) {
            out.println(clientName + ": " + message);
            textField.setText("");
        }
    }

    public static void main(String[] args) {
        new Client("Mahmoud");
        new Client("karim");
        new Client("Samira");
    }
}
