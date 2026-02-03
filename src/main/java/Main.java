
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
    private static String baseDirectory = "."; // Default to current directory

    public static void main(String[] args) {
        System.out.println("Logs from your program will appear here!");

        parseArguments(args);
        HttpServer server = new HttpServer(4221,baseDirectory);
        server.start();
    }

    private static void parseArguments(String[] args) {
        if (args.length == 2 && args[0].equals("--directory")) {
            baseDirectory = args[1];
        }
    }

        public static String getBaseDirectory() {
        return baseDirectory;
    }
}
