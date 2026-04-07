package com.proteinviewer;

import com.proteinviewer.server.LocalServer;

public class Main {
    public static void main(String[] args) throws Exception {
        int port;
        try {
            port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        } catch (NumberFormatException ex) {
            port = 8080;
        }
        String frontendDir = System.getProperty("frontend.dir", "frontend");

        LocalServer server = new LocalServer(port, frontendDir);
        server.start();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.stop();
        }));

        Thread.currentThread().join();
    }
}