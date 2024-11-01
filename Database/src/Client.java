import java.io.*;
import java.net.Socket;

/**
 *
 *  This is our Client object this runs on multiple threads and tries to connect to the server. It
 *  contains edge cases in case a problem arises.
 *
 *
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Dewswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 3 2024
 */
public class Client extends Thread implements ClientInterface {
    private Socket socket;
    private DataInputStream dis;
    private DataOutputStream dos;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;

    public Client(Socket socket) {
        this.socket = socket;
        try {
            // Set DOS and DIS to send/receive text
            this.dis = new DataInputStream(socket.getInputStream());
            this.dos = new DataOutputStream(socket.getOutputStream());
            // Set OOS/OIS to send/receive objects (like User or Photo), if necessary later
            this.ois = new ObjectInputStream(dis);
            this.oos = new ObjectOutputStream(dos);
        } catch (IOException e) {
            System.out.println("Could not establish IO streams");
        }
    }

    public void run() {
        System.out.println("Thread taking over client");
        boolean running = true;
        while (running) {
            User user = null;
            try {
                String command = dis.readUTF();

                if (command.equals("exit")) {
                    running = false;
                } else if (command.equals("login")) {
                    String username = dis.readUTF();
                    String password = dis.readUTF();
                    boolean valid = false;
                    // TODO Validate username/password and set valid accordingly
                    if (valid) {
                        user = new User(username, password);
                        dos.writeBoolean(true);
                    } else {
                        dos.writeBoolean(false);
                    }


                } else if (command.equals("register")) {
                    // Collect all information needed to make a new user
                    String username = dis.readUTF();
                    String password = dis.readUTF();
                    String name = dis.readUTF();
                    Object photo = ois.readObject();
                    boolean userRegistered = false;

                    if (!userRegistered) {
                        // TODO Create new entry in file
                        dos.writeBoolean(true);
                    } else {
                        dos.writeBoolean(false);
                    }

                } else if (command.equals("getMessages")) {
                    // TODO Get messages array
                    oos.writeObject(messages);
                }

            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Could not read input");
            }
        }

        try {
            ois.close();
            oos.close();
            dis.close();
            dos.close();
        } catch (IOException e) {
            System.out.println("Could not close streams");
        }

    }
}
