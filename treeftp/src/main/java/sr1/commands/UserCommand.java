package sr1.commands;
import java.io.IOException;
import sr1.Client;

/**
 * Command to send USER (username) to FTP server
 */
public class UserCommand extends Commands {
    private String username;
    
    public UserCommand(Client client, String username) {
        super(client);
        this.username = username;
    }
    
    @Override
    public boolean execute() throws IOException {
        client.sendCommand("USER " + username);
        String response = client.readResponse();
        return isSuccessResponse(response);
    }
}