import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Main {
    public static void main(String[] args) {
        boolean running = true;
        ServerSocket server = null;
        try {
            server = new ServerSocket(8888);
        } catch (IOException e) {
            System.out.println("Could not listen on port: 8888");
            running = false;
        }

        while (running) {
            try {
                Socket socket = server.accept();
                System.out.println("New connection");

                // Each time there is a new client connection, start a new handler
                Thread thread = new Thread(new Client(socket));
                thread.start();
            } catch (IOException e) {
                System.out.println("Could not connect to incoming client");
            }
        }
    }
}
