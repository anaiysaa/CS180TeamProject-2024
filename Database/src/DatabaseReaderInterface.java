import java.util.ArrayList;

public interface DatabaseReaderInterface {
    public ArrayList<User> readUsers();
    public ArrayList<Message>  readMessages(); // TODO: Implement Message readMessages;
}