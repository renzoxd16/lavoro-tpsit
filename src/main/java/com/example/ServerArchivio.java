package com.example;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerArchivio {
    private static final int PORTA = 3000;

    public static void main(String[] args) {
        System.out.println("Avvio server multithread Tappa 5 sulla porta " + PORTA + "...");

        try (ServerSocket serverSocket = new ServerSocket(PORTA)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                SocketHandler handler = new SocketHandler(clientSocket);
                Thread thread = new Thread(handler);
                thread.start();
            }
        } catch (IOException e) {
            System.err.println("Impossibile avviare il server sulla porta " + PORTA + ": " + e.getMessage());
        }
    }
}
