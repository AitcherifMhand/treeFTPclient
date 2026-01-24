package sr1.commands;
import java.io.IOException;
import sr1.Client;

/**
 * Command to disconnect from FTP server
 */
public class QuitCommand extends Commands {
    
    public QuitCommand(Client client) {
        super(client);
    }
    
    @Override
    public boolean execute() throws IOException {
        client.sendCommand("QUIT");
        String response = client.readResponse();
        return isSuccessResponse(response);
    }
}