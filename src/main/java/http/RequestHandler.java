package http;

import model.HttpRequest;
import model.HttpResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;

public class RequestHandler implements Runnable {
    private final Socket clientSocket;

    public RequestHandler(Socket clientSocket) {
        this.clientSocket = clientSocket;
    }

    @Override
    public void run() {
        try {
            handle();
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void handle() throws IOException {
        // 1. Read request
        String rawRequest = readRequest();

        // 2. Parse request
        HttpRequest request = new HttpRequest(rawRequest);

        // 3. Build response
        HttpResponse response = buildResponse(request);

        // 4. Send response
        OutputStream out = clientSocket.getOutputStream();
        out.write(response.toBytes());
        out.flush();
    }

    private String readRequest() throws IOException {
        BufferedReader reader = new BufferedReader(
            new InputStreamReader(clientSocket.getInputStream())
        );

        StringBuilder request = new StringBuilder();
        String line;

        // Read until blank line
        while ((line = reader.readLine()) != null && !line.isEmpty()) {
            System.out.println("String### " + line);
            request.append(line).append("\r\n");
        }

        return request.toString();
    }

    private HttpResponse buildResponse(HttpRequest request) {
        String path = request.getPath();

        // Route: /
        if (path.equals("/")) {
            return HttpResponse.ok();
        }

        // Route: /echo/*
        if (path.startsWith("/echo/")) {
            String echoText = path.substring(6);  // Remove "/echo/"
            return HttpResponse.ok().setBody(echoText);
        }

        // Route: /user-agent
        if (path.equals("/user-agent")) {
            String userAgent = request.getHeader("User-Agent");
            return HttpResponse.ok().setBody(userAgent != null ? userAgent : "");
        }

        // Default: 404
        return HttpResponse.notFound();
    }
}