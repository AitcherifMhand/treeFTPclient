package sr1.commands;
import java.io.IOException;
import sr1.Client;

/**
 * Command to change working directory
 */
public class CwdCommand extends Commands {
    private String directory;
    
    public CwdCommand(Client client, String directory) {
        super(client);
        this.directory = directory;
    }
    
    @Override
    public boolean execute() throws IOException {
        client.sendCommand("CWD " + directory);
        String response = client.readResponse();
        return isSuccessResponse(response);
    }
}