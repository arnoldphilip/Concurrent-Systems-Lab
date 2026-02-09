package com.juspay.concurrency.monitor;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * A lightweight HTTP server to serve the dashboard and API.
 */
public class RestServer {
    private final int port;
    private HttpServer server;

    public RestServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);

        // API endpoint for real-time stats
        server.createContext("/api/stats", exchange -> {
            String response = Monitor.getInstance().toJSON();
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            byte[] bytes = response.getBytes();
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });

        // Static file serving for the frontend
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null); // Use default executor
        server.start();
        System.out.println("[SERVER] Dashboard available at http://localhost:" + port);
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/"))
                path = "/index.html";

            // Relative to project root
            Path filePath = Paths.get("src", "main", "resources", "web", path.substring(1));

            if (Files.exists(filePath)) {
                String contentType = Files.probeContentType(filePath);
                if (contentType == null) {
                    if (path.endsWith(".css"))
                        contentType = "text/css";
                    else if (path.endsWith(".js"))
                        contentType = "application/javascript";
                }

                exchange.getResponseHeaders().set("Content-Type", contentType);
                byte[] bytes = Files.readAllBytes(filePath);
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            } else {
                String response = "404 Not Found";
                exchange.sendResponseHeaders(404, response.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response.getBytes());
                }
            }
        }
    }
}
