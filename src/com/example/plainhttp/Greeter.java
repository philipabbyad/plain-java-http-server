package com.example.plainhttp;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/**
 * Pure logic, no HTTP. Keeping this separate from Main is what makes it testable
 * without starting a server (like a @Service kept apart from a @Controller).
 */
public final class Greeter {

    private Greeter() {}

    /** Builds {"message": "Hello, <name>!"}, defaulting to "world". */
    public static String greetingJson(String name) {
        String who = (name == null || name.isBlank()) ? "world" : name.strip();
        return "{\"message\": \"Hello, " + escapeJson(who) + "!\"}";
    }

    /** Pulls one parameter out of a raw query string like "name=Ada&x=1". */
    public static String queryParam(String rawQuery, String key) {
        if (rawQuery == null) return null;
        for (String pair : rawQuery.split("&")) {
            int eq = pair.indexOf('=');
            String k = eq < 0 ? pair : pair.substring(0, eq);
            if (k.equals(key)) {
                String v = eq < 0 ? "" : pair.substring(eq + 1);
                return URLDecoder.decode(v, StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    static String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
