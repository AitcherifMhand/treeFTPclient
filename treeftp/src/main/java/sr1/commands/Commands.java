package sr1.commands;
import java.io.*;
import sr1.Client;
public abstract class Commands{
    protected Client client;
    
    public Commands(Client client) {
        this.client = client;
    }
    
    /**
     * Executes the command
     * @return true if command executed successfully, false otherwise
     * @throws IOException if an I/O error occurs
     */
    public abstract boolean execute() throws IOException;
    
    /**
     * Gets the response code from an FTP response string
     * @param response The full response from the server
     * @return The 3-digit response code
     */
    protected int getResponseCode(String response) {
        if (response == null || response.length() < 3) {
            return -1;
        }
        try {
            return Integer.parseInt(response.substring(0, 3));
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    
    /**
     * Checks if a response indicates success 
     * @param response The server response
     * @return true if successful, false otherwise
     */
    protected boolean isSuccessResponse(String response) {
        int code = getResponseCode(response);
        return code >= 100 && code < 400;
    }
}
