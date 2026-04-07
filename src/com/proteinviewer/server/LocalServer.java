package com.proteinviewer.server;

import com.proteinviewer.api.PDBFetcher;
import com.proteinviewer.model.Protein;
import com.proteinviewer.parser.JSONParser;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LocalServer {
    private final int port;
    private final Path frontendDir;
    private final PDBFetcher fetcher;
    private final JSONParser parser;
    private HttpServer server;

    public LocalServer(int port, String frontendDir) {
        this.port = port;
        this.frontendDir = Paths.get(frontendDir).toAbsolutePath().normalize();
        this.fetcher = new PDBFetcher();
        this.parser = new JSONParser();
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/protein", new ProteinHandler());
        server.createContext("/health", new HealthHandler());
        server.createContext("/", new StaticFileHandler());
        server.setExecutor(null);
        server.start();
        System.out.println("========================================");
        System.out.println(" ProteinLens server running");
        System.out.println(" URL: http://localhost:" + port);
        System.out.println(" Frontend: " + frontendDir);
        System.out.println("========================================");
    }

    public void stop() {
        if (server != null) {
            server.stop(1);
            System.out.println("ProteinLens server stopped.");
        }
    }

    private class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String requestPath = exchange.getRequestURI().getPath();
            if (requestPath == null || requestPath.isEmpty() || "/".equals(requestPath)) {
                requestPath = "/index.html";
            }
            Path file = frontendDir.resolve(requestPath.substring(1)).normalize();
            if (!file.startsWith(frontendDir) || !Files.exists(file) || Files.isDirectory(file)) {
                sendText(exchange, 404, "Not Found", "text/plain; charset=utf-8");
                return;
            }
            byte[] bytes = Files.readAllBytes(file);
            sendResponse(exchange, 200, bytes, mimeType(file.getFileName().toString()));
        }
    }

    private class ProteinHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 204, new byte[0], "text/plain; charset=utf-8");
                return;
            }

            String id = extractParam(exchange.getRequestURI().getRawQuery(), "id").toUpperCase();
            if (id.isEmpty()) {
                sendJson(exchange, 400, "{\"error\":\"Missing required query parameter: id\"}");
                return;
            }

            try {
                String entryJson = fetcher.fetchEntry(id);
                Protein protein = parser.parseEntry(id, entryJson);
                int entityCount = Math.min(parser.extractEntityCount(entryJson), 5);
                List<Protein.Chain> chains = new ArrayList<Protein.Chain>();

                for (int i = 1; i <= entityCount; i++) {
                    String polyJson = fetcher.fetchPolymerEntity(id, i);
                    String chainId = extractAsymId(polyJson, i);
                    chains.add(parser.parseChain(polyJson, chainId));
                }

                protein.setChains(chains);
                sendJson(exchange, 200, protein.toJson());
            } catch (IOException ex) {
                String err = "{\"error\":\"" + escapeJson(ex.getMessage()) + "\"}";
                sendJson(exchange, 404, err);
            }
        }
    }

    private class HealthHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendText(exchange, 200, "OK", "text/plain; charset=utf-8");
        }
    }

    private String extractAsymId(String json, int index) {
        Matcher matcher = Pattern.compile("\"asym_id\"\\s*:\\s*\"([A-Za-z0-9]+)\"").matcher(json);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return String.valueOf((char) ('A' + (index - 1)));
    }

    private String mimeType(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".html")) {
            return "text/html; charset=utf-8";
        }
        if (lower.endsWith(".css")) {
            return "text/css; charset=utf-8";
        }
        if (lower.endsWith(".js")) {
            return "application/javascript; charset=utf-8";
        }
        if (lower.endsWith(".json")) {
            return "application/json; charset=utf-8";
        }
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".svg")) {
            return "image/svg+xml";
        }
        return "application/octet-stream";
    }

    private void addCorsHeaders(HttpExchange exchange) {
        Headers headers = exchange.getResponseHeaders();
        headers.set("Access-Control-Allow-Origin", "*");
        headers.set("Access-Control-Allow-Methods", "GET, OPTIONS");
        headers.set("Access-Control-Allow-Headers", "Content-Type");
    }

    private void sendJson(HttpExchange exchange, int code, String json) throws IOException {
        sendResponse(exchange, code, json.getBytes(StandardCharsets.UTF_8), "application/json; charset=utf-8");
    }

    private void sendText(HttpExchange exchange, int code, String text, String contentType) throws IOException {
        sendResponse(exchange, code, text.getBytes(StandardCharsets.UTF_8), contentType);
    }

    private void sendResponse(HttpExchange exchange, int code, byte[] data, String contentType) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(code, data.length);
        OutputStream os = exchange.getResponseBody();
        try {
            os.write(data);
        } finally {
            os.close();
        }
    }

    private String extractParam(String query, String key) {
        if (query == null || query.isEmpty()) {
            return "";
        }
        String[] pairs = query.split("&");
        for (int i = 0; i < pairs.length; i++) {
            String[] kv = pairs[i].split("=", 2);
            if (kv.length == 2 && key.equals(kv[0])) {
                return URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
            }
        }
        return "";
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
}
