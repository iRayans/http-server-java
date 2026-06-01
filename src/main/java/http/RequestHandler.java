package http;

import model.HttpRequest;
import model.HttpResponse;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.GZIPOutputStream;

public class RequestHandler implements Runnable {
    private final Socket clientSocket;
    private final String baseDirectory;
    private BufferedReader reader;

    public RequestHandler(Socket clientSocket, String baseDirectory) throws IOException {
        this.clientSocket = clientSocket;
        this.baseDirectory = baseDirectory;
        reader = new BufferedReader(
                new InputStreamReader(clientSocket.getInputStream()));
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

        while (true) {
            // 1. Read request
            String rawRequest = readRequest();
            if (rawRequest == null)
                break;
            // 2. Parse request
            HttpRequest request = new HttpRequest(rawRequest);

            // 3. Build response
            HttpResponse response = buildResponse(request);
            String connectionHeader = request.getHeader("Connection");
            if (connectionHeader != null && connectionHeader.equals("close")) {
                response.addHeader("Connection", "close");
                break;
            }

            // 4. Send response
            OutputStream out = clientSocket.getOutputStream();
            out.write(response.toBytes());
            out.flush();

            if (connectionHeader != null && connectionHeader.equals("close")) {
                response.addHeader("Connection", "close");
                break;
            }
        }

    }

    private String readRequest() throws IOException {

        StringBuilder request = new StringBuilder();
        String line;

        // Read until blank line
        while ((line = reader.readLine()) != null && !line.isEmpty()) {
            request.append(line).append("\r\n");
        }
        if (line == null)
            return null;
        request.append("\r\n");

        if (reader.ready()) { // Check if there's more data
            char[] buffer = new char[1024];
            int charsRead = reader.read(buffer);
            if (charsRead > 0) {
                request.append(new String(buffer, 0, charsRead));
            }
        }

        return request.toString();
    }

    private HttpResponse buildResponse(HttpRequest request) {
        String path = request.getPath();

        if (path == null) {
            return HttpResponse.notFound();
        }

        // Route: /
        if (path.equals("/")) {
            return HttpResponse.ok().addHeader("Content-Type", "text/plain").addHeader("Content-Length", "0");
        }

        // Route: /echo/*
        if (path.startsWith("/echo/")) {
            String echoText = path.substring(6); // Remove "/echo/"
            byte[] binaryForm = echoText.getBytes();
            String acceptEncoding = request.getHeader("Accept-Encoding");
            if (acceptEncoding != null && acceptEncoding.contains("gzip")) {
                try {
                    binaryForm = compress(echoText);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                return HttpResponse.ok().setBody(binaryForm).addHeader("Content-Type", "text/plain")
                        .addHeader("Content-Encoding", "gzip");

            }
            return HttpResponse.ok().setBody(echoText).addHeader("Content-Type", "text/plain");
        }

        // Route: /user-agent
        if (path.equals("/user-agent")) {
            String userAgent = request.getHeader("User-Agent");
            return HttpResponse.ok().setBody(userAgent != null ? userAgent : "").addHeader("Content-Type",
                    "text/plain");
        }

        // Route: /files
        if (path.startsWith("/files/")) {
            String filename = request.getPath().split("/")[2].trim();
            Path filePath = Path.of(baseDirectory, filename);

            if (request.getMethod().equalsIgnoreCase("post")) {
                saveFiles(filename, request.getBody());
                return HttpResponse.created();

            }

            if (Files.exists(filePath) && !request.getMethod().equalsIgnoreCase("post")) {
                try {
                    String fileContent = Files.readString(filePath);
                    return HttpResponse.ok().setBody(fileContent).addHeader("Content-Type", "application/octet-stream");

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        // Default: 404
        return HttpResponse.notFound();
    }

    private void saveFiles(String filename, String content) {

        Path file = Path.of(baseDirectory, filename);
        try {

            Files.write(file, content.getBytes(StandardCharsets.UTF_8));
            System.out.println("Data written to " + file.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Error writing to file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static byte[] compress(String sourceText) throws IOException {
        if (sourceText == null || sourceText.isEmpty()) {
            return new byte[0];
        }

        // Target stream to hold the compressed byte data
        try (ByteArrayOutputStream obj = new ByteArrayOutputStream();
                GZIPOutputStream gzip = new GZIPOutputStream(obj)) {

            // Write string bytes into the GZIP wrapper stream
            gzip.write(sourceText.getBytes(StandardCharsets.UTF_8));
            gzip.finish();

            return obj.toByteArray();
        }
    }

}
