import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class WebServer {
    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException {
        Bank bank = new Bank();
        Path webDir = resolveWebDirectory();

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            if ("/".equals(path) || "/index.html".equals(path)) {
                serveFile(exchange, webDir.resolve("index.html"), "text/html; charset=UTF-8");
            } else if ("/style.css".equals(path)) {
                serveFile(exchange, webDir.resolve("style.css"), "text/css; charset=UTF-8");
            } else {
                sendText(exchange, 404, "Not Found");
            }
        });

        server.createContext("/api/health", exchange -> {
            addCorsHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            sendText(exchange, 200, "OK");
        });

        server.createContext("/api/create", exchange -> handleApi(exchange, params -> {
            int num = Integer.parseInt(requireParam(params, "number"));
            String name = requireParam(params, "name").trim();
            if (name.isEmpty()) {
                throw new IllegalArgumentException("Account holder name is required.");
            }
            int pin = Integer.parseInt(requireParam(params, "pin"));
            double balance = Double.parseDouble(requireParam(params, "balance"));
            String type = requireParam(params, "type");

            Account account;
            if ("S".equalsIgnoreCase(type)) {
                account = new SavingAccount(num, name, pin, balance);
            } else {
                account = new CurrentAccount(num, name, pin, balance);
            }
            synchronized (bank) {
                return bank.createAccount(account);
            }
        }));

        server.createContext("/api/deposit", exchange -> handleApi(exchange, params -> {
            int num = Integer.parseInt(requireParam(params, "number"));
            int pin = Integer.parseInt(requireParam(params, "pin"));
            double amount = Double.parseDouble(requireParam(params, "amount"));
            synchronized (bank) {
                return bank.deposit(num, pin, amount);
            }
        }));

        server.createContext("/api/withdraw", exchange -> handleApi(exchange, params -> {
            int num = Integer.parseInt(requireParam(params, "number"));
            int pin = Integer.parseInt(requireParam(params, "pin"));
            double amount = Double.parseDouble(requireParam(params, "amount"));
            synchronized (bank) {
                return bank.withdraw(num, pin, amount);
            }
        }));

        server.createContext("/api/balance", exchange -> handleApi(exchange, params -> {
            int num = Integer.parseInt(requireParam(params, "number"));
            int pin = Integer.parseInt(requireParam(params, "pin"));
            synchronized (bank) {
                return bank.balance(num, pin);
            }
        }));

        server.createContext("/api/details", exchange -> handleApi(exchange, params -> {
            int num = Integer.parseInt(requireParam(params, "number"));
            int pin = Integer.parseInt(requireParam(params, "pin"));
            synchronized (bank) {
                return bank.details(num, pin);
            }
        }));

        server.setExecutor(null);
        server.start();

        System.out.println("====================================================================");
        System.out.println("============= BANK MANAGEMENT WEB SERVER STARTED ===================");
        System.out.println("====================================================================");
        System.out.println("Open in browser: http://localhost:" + PORT);
    }

    @FunctionalInterface
    private interface ApiAction {
        String execute(Map<String, String> params);
    }

    private static void handleApi(HttpExchange exchange, ApiAction action) throws IOException {
        addCorsHeaders(exchange);
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendText(exchange, 405, "Method Not Allowed");
            return;
        }
        try {
            String body = readBody(exchange.getRequestBody());
            Map<String, String> params = parseForm(body);
            String result = action.execute(params);
            sendText(exchange, 200, result);
        } catch (Exception e) {
            sendText(exchange, 400, "Invalid input! Please enter correct data.");
        }
    }

    private static Path resolveWebDirectory() {
        Path direct = Paths.get("web");
        if (Files.exists(direct.resolve("index.html"))) {
            return direct;
        }
        Path parent = Paths.get("..", "web");
        if (Files.exists(parent.resolve("index.html"))) {
            return parent;
        }
        return direct;
    }

    private static void serveFile(HttpExchange exchange, Path filePath, String contentType) throws IOException {
        if (!Files.exists(filePath)) {
            sendText(exchange, 404, "File not found: " + filePath.getFileName());
            return;
        }
        byte[] bytes = Files.readAllBytes(filePath);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    private static void sendText(HttpExchange exchange, int status, String message) throws IOException {
        byte[] bytes = message.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String readBody(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        int n;
        while ((n = is.read(chunk)) != -1) {
            buffer.write(chunk, 0, n);
        }
        return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
    }

    private static Map<String, String> parseForm(String body) throws IOException {
        Map<String, String> map = new HashMap<>();
        if (body == null || body.isEmpty()) {
            return map;
        }
        String[] pairs = body.split("&");
        for (String pair : pairs) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String key = URLDecoder.decode(pair.substring(0, idx), "UTF-8");
                String value = URLDecoder.decode(pair.substring(idx + 1), "UTF-8");
                map.put(key, value);
            }
        }
        return map;
    }

    private static String requireParam(Map<String, String> params, String key) {
        String value = params.get(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing parameter: " + key);
        }
        return value;
    }
}
