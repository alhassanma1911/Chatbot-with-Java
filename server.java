package com.example.demo1;

import javax.swing.*;
import java.io.*;
import java.net.*;
import java.util.*;

public class server {
    private static Set<PrintWriter> clientWriters = new HashSet<>();
    private static Set<String> clientIdentifiers = new HashSet<>();
    private static final String ADMIN_CREDENTIALS_FILE = "admin_credentials.txt";
    private static Map<String, String> adminCredentials = new HashMap<>();

    public static void main(String[] args) {
        loadAdminCredentials();

        if (!showAdminLogin()) {
            System.out.println("Admin login failed. Server will not start.");
            return;
        }

        System.out.println("Server is listening on port 5000...");
        try (ServerSocket serverSocket = new ServerSocket(5000)) {
            while (true) {
                new ClientHandler(serverSocket.accept()).start();
            }
        } catch (IOException e) {
            System.out.println("Server exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void loadAdminCredentials() {
        File file = new File(ADMIN_CREDENTIALS_FILE);
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(":", 2);
                    if (parts.length == 2) {
                        adminCredentials.put(parts[0], parts[1]);
                    }
                }
            } catch (IOException e) {
                System.out.println("Error loading admin credentials: " + e.getMessage());
            }
        } else {
            adminCredentials.put("joe", "123456");
        }
    }

    private static void saveAdminCredentials() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ADMIN_CREDENTIALS_FILE))) {
            for (Map.Entry<String, String> entry : adminCredentials.entrySet()) {
                writer.println(entry.getKey() + ":" + entry.getValue());
            }
        } catch (IOException e) {
            System.out.println("Error saving admin credentials: " + e.getMessage());
        }
    }

    private static boolean showAdminLogin() {
        String[] options = {"Login", "Sign Up", "Cancel"};
        int choice = JOptionPane.showOptionDialog(null, "Admin Options", "Admin Login",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);

        if (choice == 0) {
            return loginAdmin();
        } else if (choice == 1) {
            return signUpAdmin();
        } else {
            return false;
        }
    }

    private static boolean loginAdmin() {
        JPanel panel = new JPanel();
        JLabel userLabel = new JLabel("Username:");
        JTextField userField = new JTextField(10);
        JLabel passLabel = new JLabel("Password:");
        JPasswordField passField = new JPasswordField(10);

        panel.add(userLabel);
        panel.add(userField);
        panel.add(passLabel);
        panel.add(passField);

        int option = JOptionPane.showConfirmDialog(null, panel, "Admin Login", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            String username = userField.getText();
            String password = new String(passField.getPassword());

            if (password.equals(adminCredentials.get(username))) {
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "Invalid credentials. Please try again.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                return loginAdmin();
            }
        } else {
            return false;
        }
    }

    private static boolean signUpAdmin() {
        JPanel panel = new JPanel();
        JLabel currentPassLabel = new JLabel("Enter current admin password:");
        JPasswordField currentPassField = new JPasswordField(10);
        JLabel newUserLabel = new JLabel("New Username:");
        JTextField newUserField = new JTextField(10);
        JLabel newPassLabel = new JLabel("New Password:");
        JPasswordField newPassField = new JPasswordField(10);

        panel.add(currentPassLabel);
        panel.add(currentPassField);
        panel.add(newUserLabel);
        panel.add(newUserField);
        panel.add(newPassLabel);
        panel.add(newPassField);

        int option = JOptionPane.showConfirmDialog(null, panel, "Admin Sign Up", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            String currentPassword = new String(currentPassField.getPassword());
            String newUsername = newUserField.getText();
            String newPassword = new String(newPassField.getPassword());

            if ("4321".equals(currentPassword)) {
                if (!adminCredentials.containsKey(newUsername)) {
                    adminCredentials.put(newUsername, newPassword);
                    saveAdminCredentials();
                    JOptionPane.showMessageDialog(null, "New admin signed up successfully!", "Sign Up Success", JOptionPane.INFORMATION_MESSAGE);
                    return true;
                } else {
                    JOptionPane.showMessageDialog(null, "Username already exists. Please choose another one.", "Sign Up Failed", JOptionPane.ERROR_MESSAGE);
                    return signUpAdmin();
                }
            } else {
                JOptionPane.showMessageDialog(null, "Incorrect current admin password.", "Sign Up Failed", JOptionPane.ERROR_MESSAGE);
                return signUpAdmin();
            }
        } else {
            return false;
        }
    }

    private static class ClientHandler extends Thread {
        private Socket socket;
        private PrintWriter out;
        private String clientIdentifier;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                clientIdentifier = input.readLine();
                synchronized (clientWriters) {
                    clientWriters.add(out);
                }
                synchronized (clientIdentifiers) {
                    clientIdentifiers.add(clientIdentifier);
                }

                broadcastMessage(clientIdentifier + " has joined the chat.");

                String message;
                while ((message = input.readLine()) != null) {
                    System.out.println("Received: " + message);
                    broadcastMessage(message);
                }
            } catch (IOException e) {
                System.out.println("ClientHandler exception: " + e.getMessage());
                e.printStackTrace();
            } finally {
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                synchronized (clientWriters) {
                    clientWriters.remove(out);
                }
                synchronized (clientIdentifiers) {
                    clientIdentifiers.remove(clientIdentifier);
                }
                broadcastMessage(clientIdentifier + " has left the chat.");
            }
        }

        private void broadcastMessage(String message) {
            synchronized (clientWriters) {
                for (PrintWriter writer : clientWriters) {
                    writer.println(message);
                }
            }
        }
    }
}
