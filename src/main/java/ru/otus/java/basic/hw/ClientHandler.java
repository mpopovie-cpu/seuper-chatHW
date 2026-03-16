package ru.otus.java.basic.hw;

import java.io.*;
import java.net.Socket;
import java.util.Set;

public class ClientHandler implements Runnable {

    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;

    private String username;
    private Role role;

    private Set<ClientHandler> clients;

    public ClientHandler(Socket socket, Set<ClientHandler> clients) {
        this.socket = socket;
        this.clients = clients;
    }

    @Override
    public void run() {

        try {

            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);

            writer.println("Enter username:");
            username = reader.readLine();

            writer.println("Enter role (admin/user):");
            String roleInput = reader.readLine();

            role = getRole(roleInput);

            writer.println("Welcome " + username + " (" + role + ")");

            broadcast(username + " joined the chat");

            String message;

            while ((message = reader.readLine()) != null) {

                if (message.startsWith("/w ")) {
                    privateMessage(message);
                }

                else if (message.startsWith("/kick ")) {
                    kickUser(message);
                }

                else {
                    broadcast(username + ": " + message);
                }
            }

        } catch (IOException e) {
            disconnect();
        }
    }

    private Role getRole(String roleInput) {

        if (roleInput.equalsIgnoreCase("admin")) {
            return Role.ADMIN;
        }

        return Role.USER;
    }

    private void broadcast(String message) {

        for (ClientHandler client : clients) {
            client.writer.println(message);
        }
    }

    private void privateMessage(String message) {

        String[] parts = message.split(" ", 3);

        if (parts.length < 3) return;

        String targetUser = parts[1];
        String text = parts[2];

        for (ClientHandler client : clients) {

            if (client.username.equals(targetUser)) {

                client.writer.println("(Private) " + username + ": " + text);
                break;
            }
        }
    }

    private void kickUser(String message) {

        if (role != Role.ADMIN) {
            writer.println("You are not ADMIN!");
            return;
        }

        String[] parts = message.split(" ");

        if (parts.length < 2) return;

        String userToKick = parts[1];

        for (ClientHandler client : clients) {

            if (client.username.equals(userToKick)) {

                client.writer.println("You were kicked by ADMIN!");
                client.disconnect();

                broadcast(userToKick + " was kicked from chat");
                break;
            }
        }
    }

    public void disconnect() {

        try {

            clients.remove(this);

            socket.close();

            broadcast(username + " left the chat");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}