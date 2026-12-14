import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class SocketHandler implements Runnable {
    private static final String CARTELLA_DOCUMENTI = "documenti";
    private static final String[][] TIPI = {
        {"txt", "text/plain; charset=utf-8"},
        {"md",  "text/markdown; charset=utf-8"},
        {"csv", "text/csv; charset=utf-8"}
    };

    private final Socket socket;

    public SocketHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (Socket s = this.socket) {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(
                    new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true);

            String richiesta = in.readLine();
            if (richiesta == null) {
                return;
            }

            String pulita = richiesta.trim();
            if (pulita.isEmpty()) {
                inviaRisposta(out, 400, "Bad Request", "text/plain; charset=utf-8", "Richiesta vuota.\n");
                return;
            }

            String[] parti = pulita.split("\\s+");

            if (!parti[0].equals("LEGGI")) {
                inviaRisposta(out, 501, "Not Implemented", "text/plain; charset=utf-8", "Comando non supportato.\n");
                return;
            }

            if (parti.length != 2 || !isNomeValido(parti[1])) {
                inviaRisposta(out, 400, "Bad Request", "text/plain; charset=utf-8", "Sintassi non valida o nome file non ammesso.\n");
                return;
            }

            String nomeBase = parti[1];
            File fileTrovato = null;
            String contentTypeTrovato = null;

            for (String[] rigaTipo : TIPI) {
                String ext = rigaTipo[0];
                File candidato = new File(CARTELLA_DOCUMENTI, nomeBase + "." + ext);
                if (candidato.isFile()) {
                    fileTrovato = candidato;
                    contentTypeTrovato = rigaTipo[1];
                    break;
                }
            }

            if (fileTrovato == null) {
                inviaRisposta(out, 404, "Not Found", "text/plain; charset=utf-8", "Il file \"" + nomeBase + "\" non esiste.\n");
                return;
            }

            try {
                byte[] dati = Files.readAllBytes(fileTrovato.toPath());
                String contenuto = new String(dati, StandardCharsets.UTF_8);
                inviaRisposta(out, 200, "OK", contentTypeTrovato, contenuto);
            } catch (IOException e) {
                System.err.println("Errore lettura file " + fileTrovato.getAbsolutePath() + ": " + e.getMessage());
                inviaRisposta(out, 500, "Internal Server Error", "text/plain; charset=utf-8", "Errore interno nella lettura del file.\n");
            }
        } catch (IOException e) {
            System.err.println("Errore durante la comunicazione col client: " + e.getMessage());
        }
    }

    private void inviaRisposta(PrintWriter out, int codice, String frase, String tipoMime, String contenuto) {
        byte[] dati = contenuto.getBytes(StandardCharsets.UTF_8);
        out.println(codice + " " + frase);
        out.println("Content-Type: " + tipoMime);
        out.println("Content-Length: " + dati.length);
        out.println();
        out.print(contenuto);
        out.flush();
    }

    private boolean isNomeValido(String nome) {
        return !nome.contains(".") && !nome.contains("/") && !nome.contains("\\");
    }
}
