package com.releasemanager;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ServicesHandler implements HttpHandler {

    private final ReleaseService service;
    private final Gson gson = new Gson();

    public ServicesHandler(ReleaseService service) {
        this.service = service;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
            return;
        }

        try {
            String query = exchange.getRequestURI().getQuery();
            if (query == null || !query.startsWith("systemVersion=")) {
                sendResponse(exchange, 400, "{\"error\": \"Missing systemVersion parameter\"}");
                return;
            }

            int systemVersion = Integer.parseInt(query.split("=")[1]);

            List<ReleaseService.ServiceEntry> entries = service.getServicesForVersion(systemVersion);

            if (entries.isEmpty()) {
                sendResponse(exchange, 404, "{\"error\": \"System version " + systemVersion + " not found\"}");
                return;
            }

            sendResponse(exchange, 200, gson.toJson(entries));
        } catch (NumberFormatException e) {
            sendResponse(exchange, 400, "{\"error\": \"Invalid systemVersion\"}");
        } catch (IOException e) {
            sendResponse(exchange, 500, "{\"error\": \"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            sendResponse(exchange, 500, "{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    private void sendResponse(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
