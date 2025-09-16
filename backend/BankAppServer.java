import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;

public class BankAppServer {
    private static final String DATA_FILE = "bankdata.txt";
    private static int balance;
    private static int pin;

    public static void main(String[] args) throws Exception {
        loadData();
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Serve index.html at /
        server.createContext("/", exchange -> {
            serveFile(exchange, "../frontend/index.html", "text/html");
        });
        server.createContext("/style.css", exchange -> {
            serveFile(exchange, "../frontend/style.css", "text/css");
        });
        server.createContext("/script.js", exchange -> {
            serveFile(exchange, "../frontend/script.js", "application/javascript");
        });

        // Balance
        server.createContext("/balance", exchange -> {
            int reqPin = getParam(exchange.getRequestURI().getQuery(), "pin");
            String response = (reqPin == pin) ? String.valueOf(balance) : "-1";
            send(exchange, response);
        });

        // Deposit
        server.createContext("/deposit", exchange -> {
            String query = exchange.getRequestURI().getQuery();
            int reqPin = getParam(query, "pin");
            int amount = getParam(query, "amount");
            String response = "-1";
            if (reqPin == pin && amount > 0) {
                balance += amount;
                saveData();
                response = String.valueOf(balance);
            }
            send(exchange, response);
        });

        // Withdraw
        server.createContext("/withdraw", exchange -> {
            String query = exchange.getRequestURI().getQuery();
            int reqPin = getParam(query, "pin");
            int amount = getParam(query, "amount");
            String response = "-1";
            if (reqPin == pin && amount > 0 && amount <= balance) {
                balance -= amount;
                saveData();
                response = String.valueOf(balance);
            }
            send(exchange, response);
        });

        // Change PIN
        server.createContext("/changepin", exchange -> {
            String query = exchange.getRequestURI().getQuery();
            int oldPin = getParam(query, "oldPin");
            int newPin = getParam(query, "newPin");
            String response = "Invalid PIN!";
            if (oldPin == pin && newPin >= 1000 && newPin <= 9999) {
                pin = newPin;
                saveData();
                response = "PIN changed successfully!";
            }
            send(exchange, response);
        });

        server.setExecutor(null);
        server.start();
        System.out.println("✅ Server started at http://localhost:8080");
    }

    // ---- Helpers ----
    private static void serveFile(HttpExchange ex, String path, String type) throws IOException {
        File file = new File(path);
        if (!file.exists()) {
            ex.sendResponseHeaders(404, 0);
            ex.close();
            return;
        }
        byte[] bytes = Files.readAllBytes(file.toPath());
        ex.getResponseHeaders().add("Content-Type", type);
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void send(HttpExchange ex, String resp) throws IOException {
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(200, resp.length());
        try (OutputStream os = ex.getResponseBody()) {
            os.write(resp.getBytes());
        }
    }

    private static int getParam(String query, String key) {
        if (query == null) return -1;
        for (String p : query.split("&")) {
            String[] kv = p.split("=");
            if (kv.length == 2 && kv[0].equals(key)) {
                try { return Integer.parseInt(kv[1]); } catch (Exception e) { return -1; }
            }
        }
        return -1;
    }

    private static void loadData() {
        File f = new File(DATA_FILE);
        if (!f.exists()) { balance = 1000; pin = 2390; saveData(); return; }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            balance = Integer.parseInt(br.readLine());
            pin = Integer.parseInt(br.readLine());
        } catch (Exception e) { balance = 1000; pin = 2390; }
    }

    private static void saveData() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_FILE))) {
            pw.println(balance);
            pw.println(pin);
        } catch (IOException e) { e.printStackTrace(); }
    }
}
