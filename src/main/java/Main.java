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
                        "\r\n"+ // ← Blank line before body
                        agent;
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
    
    // Start from line 1 (skip request line at index 0)
    for (int i = 1; i < lines.length; i++) {
        String line = lines[i];
        
        // Check if this line is the User-Agent header
        if (line.startsWith("User-Agent:")) {
            // Split by ":" and get the value part
            String[] parts = line.split(":", 2);  // Limit to 2 parts
            if (parts.length == 2) {
                return parts[1].trim();  // Return the value (trimmed)
            }
        }
        
        // Stop when we hit the empty line (end of headers)
        if (line.isEmpty()) {
            break;
        }
    }
    
    return "";  // Return empty string if User-Agent not found
}

    public static void printRequest(String reqString) {
        System.out.println("############ Printing the request ############");
        System.out.println(reqString);
        System.out.println("############ End of the request ############");
    }

}
