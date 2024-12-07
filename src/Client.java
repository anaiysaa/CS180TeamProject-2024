import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Scanner;

/**
 * Client
 * Sets up client connection to server and creates
 * methods to send and get information from server based on
 * client input. Used by GUI to connect to server and display info.
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
 */

public class Client implements ClientInterface {
    private static final int SERVER_PORT = 9999;
    private DataInputStream dis;
    private ObjectOutputStream oos;
    private DataOutputStream dos;
    private Socket socket;

    public Client() {
        try {
            socket = new Socket("localhost", SERVER_PORT);
            dis = new DataInputStream(socket.getInputStream());
            dos = new DataOutputStream(socket.getOutputStream());

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error connecting to server");
        }
    }

    public static void main(String[] args) {
        Client client = new Client();
        boolean running = true;
        System.out.println("Connected to server");
        while (running) {
            Scanner scanner = new Scanner(System.in);
            //System.out.println("Select Command");
            //System.out.println("1. Exit");
            int command = scanner.nextInt();

            if (command == 1) {
                boolean output = client.exit();
                if (output) {
                    System.out.println("Exiting...");
                    running = false;
                } else {
                    System.out.println("Failed to exit");
                }
            }
            //implementation of methods below (to send/get info with server) to be done with GUI
        }
    }


    public boolean exit() {
        try {
            dos.writeUTF("exit");
            dos.flush();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    // Register with profile image
    public boolean register(String username, String password, byte[] image) {
        try {
            dos.writeUTF("register");
            dos.writeUTF(username);
            dos.writeUTF(password);
            dos.writeBoolean(true);
            dos.writeInt(image.length);
            dos.write(image);
            dos.flush();
            return dis.readBoolean();
        } catch (IOException e) {
            return false;
        }
    }

    public boolean setProfilePicture(byte[] image) {
        try {
            dos.writeUTF("setProfilePicture");
            dos.writeInt(image.length);
            dos.write(image);
            dos.flush();
            return dis.readBoolean();
        } catch (IOException e) {
            return false;
        }
    }

    // Register w/o profile image
    public boolean register(String username, String password) {
        try {
            dos.writeUTF("register");
            dos.writeUTF(username);
            dos.writeUTF(password);
            dos.writeBoolean(false);
            dos.flush();
            boolean result = dis.readBoolean();
            return result;
        } catch (IOException e) {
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
            return false;
        }
    }

    public ArrayList<Message>[] getMessages() { // Sent, Received
        try {
            dos.writeUTF("getMessages");
            dos.flush();
            String data = dis.readUTF();
            if (data.equals("false")) {
                return null;
            }
            ArrayList<Message> sentMessages = convertMessages(data);
            ArrayList<Message> receivedMessages = convertMessages(dis.readUTF());
            return new ArrayList[]{sentMessages, receivedMessages};
        } catch (IOException e) {
            return null;
        }
    }

    public boolean sendMessage(String sender, String receiver, String message, byte[] photo) {
        try {
            dos.writeUTF("sendMessage");
            String s = "%s;%s;%s".replace(";", Constant.SPLITTER);
            dos.writeUTF(String.format(s, sender, receiver, message));

            if (photo == null) {
                dos.writeInt(-1);
            } else {
                dos.writeInt(photo.length);
                dos.write(photo);
            }
            dos.flush();
            return dis.readBoolean();
        } catch (IOException e) {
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
            return false;
        }
    }

    public ArrayList<User> searchUser(String query) {
        try {
            dos.writeUTF("searchUser");
            dos.writeUTF(query);
            dos.flush();
            int len = dis.readInt();
            String finalString = "[";

            if (len == 0) {
                return convertUsers("[]");
            } else {
                for (int i = 0; i < len; i++) {
                    finalString += dis.readUTF();
                }
            }

            finalString = finalString.substring(0, finalString.length() - 1) + "]";
            return convertUsers(finalString);
        } catch (Exception e) {
            return null;
        }
    }

    public User getUser() {
        try {
            dos.writeUTF("getUser");
            dos.flush();
            return stringToUserHelper(dis.readUTF());
        } catch (IOException e) {
            return null;
        }
    }

    public ArrayList<User> convertUsers(String rawData) {
        rawData = rawData.substring(1, rawData.length() - 1);
        String[] splitData = rawData.split("␝");
        ArrayList<User> users = new ArrayList<>();

        for (String u : splitData) {
            users.add(stringToUserHelper(u));
        }
        return users;
    }

    public User stringToUserHelper(String rawUserData) {
        String[] data = rawUserData.split(Constant.SPLITTER);
        String username = data[0];
        String password = data[1];

        User user;
        if (data.length == 2) {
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

    public boolean logout() {
        try {
            dos.writeUTF("logout");
            dos.flush();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public boolean updateFriend(String friend, boolean add) {
        try {
            dos.writeUTF("updateFriend");
            dos.writeBoolean(add);
            dos.writeUTF(friend);
            dos.flush();
            return true;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean updateBlocked(String blocked, boolean add) {
        try {
            dos.writeUTF("updateBlocked");
            dos.writeBoolean(add);
            dos.writeUTF(blocked);
            dos.flush();
            return true;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public String[] toStringArray(String data) {
        String cleanedData = data.replace("[", "").replace("]", "").trim();
        if (cleanedData.isEmpty()) {
            return new String[0]; // return empty array if no data
        }
        return cleanedData.split(Constant.ARRAY_SPLITTER);
    }

    private ArrayList<Message> convertMessages(String data) {
        data = data.replace("[", "").replace("]", "");
        String[] splitData = data.split("␝");
        ArrayList<Message> messages = new ArrayList<>();
        for (String m : splitData) {
            if (m.isEmpty()) continue;
            String[] moreSplitData = m.split("␞");
            int id = Integer.parseInt(moreSplitData[0]);
            String sender = moreSplitData[1];
            String receiver = moreSplitData[2];
            String content = moreSplitData[3];
            String photo = moreSplitData[4];
            messages.add(new Message(id, sender, receiver, content, photo));
        }
        return messages;
    }

    public String encodeData(byte[] photoBytes) {
        return Base64.getEncoder().encodeToString(photoBytes);
    }

    public byte[] decodePhoto(String photo) {
        return photo != null ? Base64.getDecoder().decode(photo) : null;
    }
}