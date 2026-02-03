package http;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class HttpServer {
    private final int port;
    private final String baseDirectory;

    public HttpServer(int port,String baseDirectory) {
        this.port = port;
                this.baseDirectory = baseDirectory;

    }

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            serverSocket.setReuseAddress(true);
            System.out.println("Server started on port " + port);

            while (true) {
                // Accept client
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected");

                // Handle in new thread
                RequestHandler handler = new RequestHandler(clientSocket,baseDirectory);
                new Thread(handler).start();
            }

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }
}