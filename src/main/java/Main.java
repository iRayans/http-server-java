import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import model.HTTPRequest;

public class Main {

    private static final String OkResponse = "HTTP/1.1 200 OK\r\n";
    private static final String NotFoundResponse = "HTTP/1.1 404 Not Found\r\n\r\n";

    public static void main(String[] args) {
        // You can use print statements as follows for debugging, they'll be visible
        // when running tests.
        System.out.println("Logs from your program will appear here!");

        try {
            ServerSocket serverSocket = new ServerSocket(4221);

            Socket clientSocket = serverSocket.accept();
            InputStream inputStream = clientSocket.getInputStream();
            byte[] buffer = new byte[1024];
            inputStream.read(buffer);
            String reqString = new String(buffer, StandardCharsets.US_ASCII);
            String urlPath = reqString.split(" ")[1];

            String response = buildResponse(urlPath, reqString);

            // Send the HTTP response
            OutputStream outputStream = clientSocket.getOutputStream();
            outputStream.write(response.getBytes());
            outputStream.flush();
            clientSocket.close();
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }

    public static String buildResponse(String urlPath, String reqString) {
        String response = NotFoundResponse;
        if (urlPath.equals("/")) {
            response = OkResponse + "\r\n";
        } else if (urlPath.startsWith("/echo/")) {
            String echo = getPathAfterEcho(reqString);
            response = OkResponse +
                    "Content-Type: text/plain\r\n" +
                    "Content-Length: " + echo.length() + "\r\n" +
                    "\r\n" + // ← Blank line before body
                    echo;
        } else {
            response = NotFoundResponse;
        }

        return response;
    }

    public static String getPathAfterEcho(String request) {
        String[] lines = request.split("\\r?\\n");
        String requestLine = lines[0];

        String[] parts = requestLine.split(" ");
        if (parts.length < 2)
            return null;

        String path = parts[1];

        if (path.startsWith("/echo/")) {
            return path.substring(6);
        }

        return null;
    }

} 
