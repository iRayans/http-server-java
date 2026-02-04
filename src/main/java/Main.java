
import http.HttpServer;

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
