# Java Chat Room & Chatbot Project

## Overview

This project is a real-time multi-client chat application developed using Java Socket Programming and Java Swing.
It allows multiple users to communicate simultaneously through a client-server architecture with authentication and admin management features.

---

# Technologies Used

* Java
* Java Swing (GUI)
* Socket Programming
* Multi-threading
* File Handling
* Object-Oriented Programming (OOP)

---

# Main Features

## Multi-Client Chat System

* Multiple users can connect to the server at the same time.
* Each client communicates in real-time.
* Messages are broadcasted to all connected users.

---

## Authentication System

### User Features

* Login functionality
* Signup functionality
* Username and password validation

### Admin Features

* Admin login system
* Admin signup system
* Credential storage using text files

---

# Client-Server Architecture

## Server Responsibilities

* Starts on port 5000
* Accepts incoming client connections
* Handles multiple users simultaneously
* Broadcasts messages to all connected clients
* Tracks active users

## Client Responsibilities

* Connects to the server
* Sends messages
* Receives messages instantly
* Displays chat using a GUI interface

---

# Multi-threading

Each client connection runs in a separate thread using the `ClientHandler` class.
This allows:

* Simultaneous communication
* Faster performance
* Independent client handling

---

# Core Concepts Applied

* Networking
* TCP/IP Communication
* Threads & Synchronization
* GUI Design
* File I/O
* OOP Principles

---

# Server Features Explained

## Admin Credential Management

* Loads admin credentials from a file
* Saves new admin accounts
* Prevents duplicate usernames

## Message Broadcasting

The server sends every received message to all connected clients.

## Client Tracking

The server stores:

* Connected users
* Active output streams

---

# GUI Features

Built using Java Swing:

* Chat window
* Message area
* Send button
* Login dialogs
* User-friendly interface

---

# Learning Outcomes

Through this project, I improved my understanding of:

* Real-world networking systems
* Chat application architecture
* Concurrent programming
* Client-server communication
* Java GUI development

---

# Future Improvements

* Database integration
* Message encryption
* Private messaging
* Online user list
* File sharing
* AI chatbot integration
