import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Main {

    private static final int PORT = 8080;

    private static final Map<String, Double> prices = new HashMap<>();

    public static void main(String[] args) throws IOException {

        prices.put("Logos", 25.0);
        prices.put("Business Cards", 25.0);
        prices.put("Flyers", 50.0);
        prices.put("Banners", 35.0);
        prices.put("Brochures", 75.0);
        prices.put("Social Media Post", 40.0);
        prices.put("Marketing Videos", 35.0);

        HttpServer server = HttpServer.create(
            new InetSocketAddress(PORT), 0
        );

        server.createContext("/api/calculate", Main::calculatePrice);
        server.createContext("/", Main::serveWebsite);

        server.start();

        System.out.println("Atrium Designs is running!");
        System.out.println("Open http://localhost:" + PORT);
        System.out.println("Press Ctrl+C to stop the server.");
    }

    private static void calculatePrice(HttpExchange exchange)
            throws IOException {

        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            sendResponse(exchange, 405, "POST requests only.");
            return;
        }

        String requestBody = new String(
            exchange.getRequestBody().readAllBytes(),
            StandardCharsets.UTF_8
        );

        String[] fields = requestBody.split("&");
        double total = 0.0;
        boolean foundService = false;

        for (String field : fields) {

            String[] parts = field.split("=", 2);

            if (parts.length != 2 || !parts[0].equals("services")) {
                continue;
            }

            String serviceName = URLDecoder.decode(
                parts[1], StandardCharsets.UTF_8
            );

            Double price = prices.get(serviceName);

            // Only accept services listed in our price list.
            if (price != null) {
                total += price;
                foundService = true;
            }
        }

        if (!foundService) {
            sendResponse(exchange, 400, "No valid services selected.");
            return;
        }

        sendResponse(exchange, 200, String.format("%.2f", total));
    }

    private static void serveWebsite(HttpExchange exchange)
            throws IOException {

        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            sendResponse(exchange, 405, "GET requests only.");
            return;
        }

        String requestedPath = exchange.getRequestURI().getPath();

        if (requestedPath.equals("/")) {
            requestedPath = "/index.html";
        }

        Path root = Path.of(".").toAbsolutePath().normalize();
        Path file = root.resolve(requestedPath.substring(1)).normalize();

        if (!file.startsWith(root)) {
            sendResponse(exchange, 403, "Access denied.");
            return;
        }

        if (!Files.isRegularFile(file)) {
            sendResponse(exchange, 404, "File not found.");
            return;
        }

        String contentType = "application/octet-stream";
        String fileName = file.getFileName().toString();

        if (fileName.endsWith(".html")) {
            contentType = "text/html; charset=UTF-8";
        } else if (fileName.endsWith(".css")) {
            contentType = "text/css; charset=UTF-8";
        } else if (fileName.endsWith(".js")) {
            contentType = "text/javascript; charset=UTF-8";
        } else if (fileName.endsWith(".jpeg")
                || fileName.endsWith(".jpg")) {
            contentType = "image/jpeg";
        } else if (fileName.endsWith(".png")) {
            contentType = "image/png";
        }

        byte[] content = Files.readAllBytes(file);

        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set(
            "X-Content-Type-Options", "nosniff"
        );

        exchange.sendResponseHeaders(200, content.length);

        try (var output = exchange.getResponseBody()) {
            output.write(content);
        }
    }

    private static void sendResponse(
            HttpExchange exchange, int status, String message)
            throws IOException {

        byte[] response = message.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Content-Type", "text/plain; charset=UTF-8"
        );

        exchange.sendResponseHeaders(status, response.length);

        try (var output = exchange.getResponseBody()) {
            output.write(response);
        }
    }
}
