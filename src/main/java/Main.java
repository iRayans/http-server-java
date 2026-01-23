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

            // Split by CRLF (\r\n) - HTTP line separator
            String[] lines = reqString.split("\r\n");

            String OkResponse = "HTTP/1.1 200 OK\r\n\r\n";
            String NotFoundResponse = "HTTP/1.1 404 Not Found\r\n\r\n";
            String response = (urlPath.equals("/") ? OkResponse : NotFoundResponse);
            // Send the HTTP response
            OutputStream outputStream = clientSocket.getOutputStream();
            outputStream.write(OkResponse.getBytes());
            outputStream.flush();
            clientSocket.close();
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }
}
