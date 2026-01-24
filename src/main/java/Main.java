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
            System.out.println(reqString);
            String urlPath = reqString.split(" ")[1];


            String OkResponse = "HTTP/1.1 200 OK\r\n\r\n";
            String NotFoundResponse = "HTTP/1.1 404 Not Found\r\n\r\n";
            String response = (urlPath.equals("/") ? OkResponse : NotFoundResponse);
            String echo = getPathAfterEcho(reqString);

            if(urlPath.equals("/")){
                response = OkResponse;
            } else if(urlPath.contains("/echo")){
                response = OkResponse + "Content-Type: text/plain \r\nContent-Length: " + echo.length() + "\r\n" + echo;
            } else{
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
        String[] lines = request.split("\\r?\\n"); // Handle both \n and \r\n
        String requestLine = lines[0];
        
        String[] parts = requestLine.split(" ");
        if (parts.length < 2) return null;
        
        String path = parts[1];
        
        if (path.startsWith("/echo/")) {
            return path.substring(6); 
        }
        
        return null; // Not an echo path
    }

}
