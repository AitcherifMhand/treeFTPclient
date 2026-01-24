package sr1.commands;
import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import sr1.Client;

/**
 * Command to list files/directories in current or specified directory
 */
public class ListCommand extends Commands {
    private String path;
    private List<String> listing;
    
    public ListCommand(Client client, String path) {
        super(client);
        this.path = path;
        this.listing = new ArrayList<>();
    }
    
    public ListCommand(Client client) {
        this(client, "");
    }
    
    @Override
    public boolean execute() throws IOException {
        // Enter passive mode first
        PasvCommand pasvCmd = new PasvCommand(client);
        if (!pasvCmd.execute()) {
            return false;
        }
        
        Socket dataSocket = pasvCmd.getDataSocket();
        
        // Send LIST command
        String command = path.isEmpty() ? "LIST" : "LIST " + path;
        client.sendCommand(command);
        String response = client.readResponse();
        
        if (!isSuccessResponse(response)) {
            dataSocket.close();
            return false;
        }
        
        // Read directory listing from data connection
        try (BufferedReader dataReader = new BufferedReader(
                new InputStreamReader(dataSocket.getInputStream()))) {
            String line;
            while ((line = dataReader.readLine()) != null) {
                listing.add(line);
            }
        } finally {
            dataSocket.close();
        }
        
        // Read transfer complete response
        response = client.readResponse();
        return isSuccessResponse(response);
    }
    
    /**
     * Gets the directory listing retrieved by this command
     * @return List of directory entries
     */
    public List<String> getListing() {
        return listing;
    }
}