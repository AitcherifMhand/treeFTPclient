package sr1.commands;
import java.io.IOException;
import sr1.Client;

/**
 * Command to print working directory
 */
public class PwdCommand extends Commands {
    private String currentDirectory;
    
    public PwdCommand(Client client) {
        super(client);
    }
    
    @Override
    public boolean execute() throws IOException {
        client.sendCommand("PWD");
        String response = client.readResponse();
        
        if (!isSuccessResponse(response)) {
            return false;
        }
        
        // Extract directory from response: 257 "/path" is current directory
        int start = response.indexOf('"');
        int end = response.indexOf('"', start + 1);
        if (start != -1 && end != -1) {
            currentDirectory = response.substring(start + 1, end);
        }
        
        return true;
    }
    
    /**
     * Gets the current working directory
     * @return The current directory path
     */
    public String getCurrentDirectory() {
        return currentDirectory;
    }
}