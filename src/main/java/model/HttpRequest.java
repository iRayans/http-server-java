package model;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class HttpRequest {

    private String method;
    private String path;
    private String protocol;
    private Map<String, String> headers;
    private String body;

    public HttpRequest(String request) {
        this.headers = new HashMap<>();
        parse(request);
    }

    private void parse(String request) {
        String[] lines = request.split("\\r?\\n");
        // 1. Parse REQUEST LINE (line 0)
        if (lines.length > 0) {
            String[] requestLine = lines[0].split(" ");
            if (requestLine.length >= 3) {
                this.method = requestLine[0]; // GET
                this.path = requestLine[1]; // /user-agent
                this.protocol = requestLine[2]; // HTTP/1.1
            }
        }

        // 2. Parse HEADERS (lines 1 until blank line)
        int i = 1;
        while (i < lines.length && !lines[i].isEmpty()) {
            String line = lines[i];
            String[] parts = line.split(":", 2);

            if (parts.length == 2) {
                String headerName = parts[0].trim();
                String headerValue = parts[1].trim();
                headers.put(headerName, headerValue);
            }
            i++;
        }

        // 3. BLANK LINE is at lines[i] (skip it)
        i++;

        // 4. Parse BODY (everything after blank line)
        if (i < lines.length) {
            StringBuilder bodyBuilder = new StringBuilder();
            for (int j = i; j < lines.length; j++) {
                bodyBuilder.append(lines[j]);
                if (j < lines.length - 1) {
                    bodyBuilder.append("\r\n");
                }
            }
            this.body = bodyBuilder.toString();
        }
    }

    // Getters
    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public String getProtocol() {
        return protocol;
    }

    public String getHeader(String name) {
        return headers.get(name);
    }

    public String getBody() {
        return body;
    }

    // Pretty print
    public void print() {
        System.out.println("=== REQUEST LINE ===");
        System.out.println(method + " " + path + " " + protocol);

        System.out.println("\n=== HEADERS ===");
        for (Map.Entry<String, String> header : headers.entrySet()) {
            System.out.println(header.getKey() + ": " + header.getValue());
        }

        System.out.println("\n=== BODY ===");
        System.out.println(body != null ? body : "(empty)");
    }
}
