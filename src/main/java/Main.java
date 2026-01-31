import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import http.HttpServer;
import model.HttpRequest;

public class Main {
    public static void main(String[] args) {
        System.out.println("Logs from your program will appear here!");

        HttpServer server = new HttpServer(4221);
        server.start();
    }

}
