package sr1.commands;
import java.io.IOException;
import sr1.Client;

/**
 * Command to send PASS (password) to FTP server
 */
public class PassCommand extends Commands {
    private String password;
    
    public PassCommand(Client client, String password) {
        super(client);
        this.password = password;
    }
    
    @Override
    public boolean execute() throws IOException {
        client.sendCommand("PASS " + password );
        String response = client.readResponse();
        return isSuccessResponse(response);
    }
}