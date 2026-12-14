package com.example;


import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ServerArchivio {

    public static void main(String[] args) {
        try {
            ServerSocket server = new ServerSocket(3000);
            System.out.println("Server avviato sulla porta 3000");

            while (true) {
                try {
                    Socket socket = server.accept();
                    gestisci(socket);
                } catch (IOException e) {
                    System.out.println("Errore nella connessione: " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.out.println("Errore del server: " + e.getMessage());
        }
    }

    public static void gestisci(Socket socket) {
        try (
            Socket s = socket;
            BufferedReader in = new BufferedReader(
                new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8)
            );
            PrintWriter out = new PrintWriter(
                new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true
            )
        ) {
            String richiesta = in.readLine();

            if (richiesta == null) {
                return;
            }

            System.out.println("Richiesta ricevuta: " + richiesta);

            if (richiesta.trim().isEmpty()) {
                errore(out, "ERR SYNTAX");
                return;
            }

            String[] parti = richiesta.trim().split("\\s+");

            if (!parti[0].equals("LEGGI")) {
                errore(out, "ERR UNKNOWNCMD");
                return;
            }

            if (parti.length != 2) {
                errore(out, "ERR SYNTAX");
                return;
            }

            String nomeFile = parti[1];

            if (nomeFile.contains(" ") ||
                nomeFile.contains("/") ||
                nomeFile.contains("\\") ||
                nomeFile.contains("..") ||
                !nomeFile.endsWith(".txt") ||
                nomeFile.length() <= 4) {

                errore(out, "ERR SYNTAX");
                return;
            }

            File file = new File("documenti", nomeFile);

            if (!file.isFile()) {
                errore(out, "ERR NOTFOUND");
                return;
            }

            BufferedReader lettoreFile;

            try {
                lettoreFile = new BufferedReader(
                    new InputStreamReader(
                        new FileInputStream(file),
                        StandardCharsets.UTF_8
                    )
                );
            } catch (IOException e) {
                errore(out, "ERR READ");
                return;
            }

            try (BufferedReader lettore = lettoreFile) {
                out.println("OK FILE");
                out.println();

                String riga;

                try {
                    while ((riga = lettore.readLine()) != null) {
                        out.println(riga);
                    }
                } catch (IOException e) {
                    System.out.println("Errore durante la lettura del file: " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.out.println("Errore nella gestione della connessione: " + e.getMessage());
        }
    }

    public static void errore(PrintWriter out, String messaggio) {
        out.println(messaggio);
        out.println();
    }
}


  