package com.releasemanager;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class DeployHandler implements HttpHandler {

    private final ReleaseService service;

    public DeployHandler(ReleaseService service) {
        this.service = service;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
            return;
        }

        try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            JsonObject json = JsonParser.parseString(body).getAsJsonObject();

            String serviceName = json.has("serviceName")
                    ? json.get("serviceName").getAsString()
                    : json.get("name").getAsString();
            int versionNumber = json.has("serviceVersionNumber")
                    ? json.get("serviceVersionNumber").getAsInt()
                    : json.get("version").getAsInt();

            int systemVersion = service.handleDeploy(serviceName, versionNumber);

            sendResponse(exchange, 200, String.valueOf(systemVersion));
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
