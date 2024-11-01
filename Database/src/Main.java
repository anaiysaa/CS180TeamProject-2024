import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
/**
 *
 * The main method of our project. It contains a server and implementation for problems with connections
 *
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Dewswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 3 2024
 */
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
