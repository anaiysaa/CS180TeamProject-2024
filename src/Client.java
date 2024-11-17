import java.io.*;
import java.net.Socket;
import java.util.ArrayList;

public class Client implements ClientInterface{
    private static final int SERVER_PORT = 8888;
    private Socket socket;
    private DataInputStream dis;
    private DataOutputStream dos;

    public Client() {
        try {
            socket = new Socket("localhost", 9999);
            dis = new DataInputStream(socket.getInputStream());
            dos = new DataOutputStream(socket.getOutputStream());

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error connecting to server");
        }
    }

    public static void main(String[] args) {
        Client client = new Client();

        //implementation of methods below (to send/get info with server) to be done with GUI
    }


    public boolean exit() {
        try {
            dos.writeUTF("exit");
            dos.flush();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean register(String username, String password) {
        try {
            dos.writeUTF("register");
            dos.writeUTF(username);
            dos.writeUTF(password);
            dos.flush();
            return dis.readBoolean();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean login(String username, String password) {
        try {
            dos.writeUTF("login");
            dos.writeUTF(username);
            dos.writeUTF(password);
            dos.flush();
            return dis.readBoolean();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<Message>[] getMessages() { // Sent, Received
        try {
            dos.writeUTF("getMessages");
            dos.flush();
            String data = dis.readUTF();
            if (data.equals("false"))
                return null;
            System.out.println("Data is: " + data);
            ArrayList<Message> sentMessages = convertMessages(data);
            ArrayList<Message> receivedMessages = convertMessages(dis.readUTF());
            return new ArrayList[]{sentMessages, receivedMessages};
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean sendMessage(Message m) {
        try {
            dos.writeUTF("sendMessage");
            dos.writeUTF(m.toString());
            dos.flush();
            return dis.readBoolean();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteMessage(int id) {
        try {
            dos.writeUTF("deleteMessage");
            dos.writeInt(id);
            dos.flush();
            return dis.readBoolean();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<User> searchUser(String query) {
        try {
            dos.writeUTF("searchUser");
            dos.writeUTF(query);
            dos.flush();
            String data = dis.readUTF();
            return convertUsers(data);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public User getUser() {
        try {
            dos.writeUTF("getUser");
            dos.flush();
            return stringToUserHelper(dis.readUTF());
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private ArrayList<User> convertUsers(String rawData) {
        rawData = rawData.replace("[", "").replace("]", "");
        String[] splitData = rawData.split(", ");
        ArrayList<User> users = new ArrayList<>();

        for (String u : splitData) {
            users.add(stringToUserHelper(u));
        }
        return users;
    }

    private User stringToUserHelper(String rawUserData) {
        String[] data = rawUserData.split(";");
        String username = data[0];
        String password = data[1];

        User user;
        if (data.length == 3) {
            //in case user doesn't have any friends, blocked, or profile picture yet
            user = new User(username, password);
        } else {
            String image = data[2];
            String friends = data[3];
            String blockedUsers = data[4];
            user = new User(username, password, image, toStringArray(friends), toStringArray(blockedUsers));

        }
        return user;
    }


    private String[] toStringArray(String data) {
        return data.replace("[", "").replace("]", "").split(",");
    }

    private ArrayList<Message> convertMessages(String data) {
        data = data.replace("[", "").replace("]", "");
        String[] splitData = data.split(", ");
        ArrayList<Message> messages = new ArrayList<>();

        for (String m : splitData) {
            if (m.isEmpty())
                continue;

            String sender = m.split(";")[1];
            String receiver = m.split(";")[2];
            String content = m.split(";")[3];
            String photo = m.split(";")[4];
            messages.add(new Message(sender, receiver, content, photo));
        }
        return messages;
    }
}