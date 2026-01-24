package sr1.commands;
import java.io.IOException;
import java.net.Socket;
import sr1.Client;

/**
 * Command to enter passive mode and establish data connection
 */
public class PasvCommand extends Commands {
    private Socket dataSocket;
    
    public PasvCommand(Client client) {
        super(client);
    }
    
    @Override
    public boolean execute() throws IOException {
        client.sendCommand("PASV");
        String response = client.readResponse();
        
        if (!isSuccessResponse(response)) {
            return false;
        }
        
        // Parse PASV response: 227 Entering Passive Mode (h1,h2,h3,h4,p1,p2)
        response = response.replaceAll("\\.$", "");
        String[] parts = response.split("[,()]");
        int p1 = Integer.parseInt(parts[parts.length - 2].trim());
        int p2 = Integer.parseInt(parts[parts.length - 1].trim());
        int passivePort = (p1 * 256) + p2;
        
        try {
            dataSocket = new Socket(client.getHost(), passivePort);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
    
    /**
     * Gets the data socket created by this command
     * @return The passive mode data socket
     */
    public Socket getDataSocket() {
        return dataSocket;
    }
}