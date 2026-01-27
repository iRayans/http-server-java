import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class Main {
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
            // printRequest(reqString);
            getUserHeader(reqString);

            String OkResponse = "HTTP/1.1 200 OK\r\n";
            String NotFoundResponse = "HTTP/1.1 404 Not Found\r\n\r\n";
            String response = "";
            String echo = getPathAfterEcho(reqString);

            if (urlPath.equals("/")) {
                response = OkResponse + "\r\n";
            } else if (urlPath.contains("/echo")) {
                response = OkResponse +
                        "Content-Type: text/plain\r\n" +
                        "Content-Length: " + echo.length() + "\r\n" +
                        "\r\n" + // ← Blank line before body
                        echo;

            } else if (urlPath.equals("/user-agent")) {
                String agent = getUserHeader(reqString);
                response = OkResponse +
                        "Content-Type: text/plain\r\n" +
                        "Content-Length: " + agent.length() + "\r\n" +
                        "User-Agent: " + agent + "\r\n" +
                        "\r\n"; // ← Blank line before body
            } else {
                response = NotFoundResponse;
            }

            // Send the HTTP response
            OutputStream outputStream = clientSocket.getOutputStream();
            outputStream.write(response.getBytes());
            outputStream.flush();
            clientSocket.close();
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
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

    public static String getUserHeader(String request) {
        String[] lines = request.split("\\r?\\n");
        String requestLine = lines[3];
        String agent = requestLine.split(":")[1].trim();

        return agent;
    }

    public static void printRequest(String reqString) {
        System.out.println("############ Printing the request ############");
        System.out.println(reqString);
        System.out.println("############ End of the request ############");
    }

}
