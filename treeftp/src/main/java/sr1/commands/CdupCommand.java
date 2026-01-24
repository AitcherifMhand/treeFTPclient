package sr1.commands;
import java.io.IOException;
import sr1.Client;

/**
 * Command to change to parent directory
 */
public class CdupCommand extends Commands {
    
    public CdupCommand(Client client) {
        super(client);
    }
    
    @Override
    public boolean execute() throws IOException {
        client.sendCommand("CDUP");
        String response = client.readResponse();
        return isSuccessResponse(response);
    }
}