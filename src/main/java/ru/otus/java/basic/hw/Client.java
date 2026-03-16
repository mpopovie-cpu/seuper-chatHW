package ru.otus.java.basic.hw;
import java.io.*;
import java.net.Socket;

public class Client {

    public static void main(String[] args) {

        try {

            Socket socket = new Socket("localhost", 1234);

            BufferedReader keyboard =
                    new BufferedReader(new InputStreamReader(System.in));

            BufferedReader reader =
                    new BufferedReader(new InputStreamReader(socket.getInputStream()));

            PrintWriter writer =
                    new PrintWriter(socket.getOutputStream(), true);

            new Thread(() -> {

                String message;

                try {

                    while ((message = reader.readLine()) != null) {
                        System.out.println(message);
                    }

                } catch (IOException e) {
                }

            }).start();

            String userInput;

            while ((userInput = keyboard.readLine()) != null) {
                writer.println(userInput);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

