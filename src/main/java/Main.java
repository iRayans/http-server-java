import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class Main {
  public static void main(String[] args) {
    // You can use print statements as follows for debugging, they'll be visible when running tests.
    System.out.println("Logs from your program will appear here!");

    try {
      ServerSocket serverSocket = new ServerSocket(4221);
    
      // Since the tester restarts your program quite often, setting SO_REUSEADDR
      // ensures that we don't run into 'Address already in use' errors
    
      serverSocket.accept(); // Wait for connection from client.
      Socket clientSocket = serverSocket.accept();
      InputStream inputStream =                  
      clientSocket.getInputStream();                                       
      byte[] buffer = new byte[1024];                         
      inputStream.read(buffer);                               
                                                                      
      // Send the HTTP response                               
      OutputStream outputStream =                             
      clientSocket.getOutputStream();                                      
      outputStream.write("HTTP/1.1 200 OK\r\n\r\n".getBytes());                                             
      outputStream.flush();                                   
      clientSocket.close();
    } catch (IOException e) {
      System.out.println("IOException: " + e.getMessage());
    }
  }
}
