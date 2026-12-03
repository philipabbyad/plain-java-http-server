package com.example.plainhttp;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

/**
 * Entry point. HttpServer ships inside the JDK (module jdk.httpserver),
 * so there are zero dependencies: no Spring, no Tomcat, no Maven.
 */
public class Main {

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // "Routes": each context handles a path prefix. Anything unmatched gets a 404.
        server.createContext("/hello", exchange -> {
            String name = Greeter.queryParam(exchange.getRequestURI().getRawQuery(), "name");
            send(exchange, 200, Greeter.greetingJson(name));
        });
        server.createContext("/health", exchange -> send(exchange, 200, "{\"status\": \"ok\"}"));

        
        server.createContext("/time", exchange -> {
            String now = java.time.Instant.now().toString();
            send(exchange, 200, "{\"now\": \"" + now + "\"}");
        });


        // One virtual thread per request (Java 21+). Cheap, and blocking I/O is fine.
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.start();

        System.out.println("Listening on http://localhost:" + port + "/hello?name=you  (Ctrl+C to stop)");
    }

    private static void send(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
        System.out.println(exchange.getRequestMethod() + " " + exchange.getRequestURI() + " -> " + status);
    }
}
