package sr1;
import java.io.*;
import java.net.Socket;
import java.util.List;
import commands.*;

/**
 * Client class to connect to an FTP server
 */
public class Client {
    private Socket controlSocket;
    private BufferedReader reader;
    private PrintWriter writer;
    private String host;
    private int port;
    
    public Client(String host, int port) {
        this.host = host;
        this.port = port;
    }
    
    // Getter for host (needed by PasvCommand)
    public String getHost() {
        return host;
    }
    
    /**
     * Connects to the FTP server
     */
    public void connect() throws IOException {
        controlSocket = new Socket(host, port);
        reader = new BufferedReader(
            new InputStreamReader(controlSocket.getInputStream())
        );
        writer = new PrintWriter(
            new OutputStreamWriter(controlSocket.getOutputStream()), 
            true
        );
        String response = readResponse();
        // Welcome message - could log this
    }
    
    /**
     * Reads a response from the server (now public for Commands)
     */
    public String readResponse() throws IOException {
        StringBuilder response = new StringBuilder();
        String line = reader.readLine();
        if (line == null) throw new IOException("Connection closed by server");
        response.append(line).append("\n");        
        
        if (line.length() >= 4 && line.charAt(3) == '-') {
            String code = line.substring(0, 3);
            while ((line = reader.readLine()) != null) {
                response.append(line).append("\n");
                if (line.startsWith(code + " ")) {
                    break;
                }
            }
        }
        return response.toString().trim();
    }
    
    /**
     * Sends a Command to the FTP server (now public for Commands)
     */
    public void sendCommand(String Command) {
        writer.print(Command + "\r\n");
        writer.flush();
    }
    
    /**
     * Logs in using the Command pattern
     */
    public void login(String username, String password) throws IOException {
        Commands userCmd = new UserCommand(this, username);
        if (!userCmd.execute()) {
            throw new IOException("USER Command failed");
        }
        
        Commands passCmd = new PassCommand(this, password);
        if (!passCmd.execute()) {
            throw new IOException("PASS Command failed");
        }
    }
    
    /**
     * Lists files using the Command pattern
     */
    public List<String> listFiles(String path) throws IOException {
        ListCommand listCmd = new ListCommand(this, path);
        if (!listCmd.execute()) {
            throw new IOException("LIST Command failed");
        }
        return listCmd.getListing();
    }
    
    /**
     * Changes directory using the Command pattern
     */
    public boolean changeDirectory(String directory) throws IOException {
        Commands cwdCmd = new CwdCommand(this, directory);
        return cwdCmd.execute();
    }
    
    /**
     * Changes to parent directory using the Command pattern
     */
    public boolean changeToParentDirectory() throws IOException {
        Commands cdupCmd = new CdupCommand(this);
        return cdupCmd.execute();
    }
    
    /**
     * Gets current working directory using the Command pattern
     */
    public String getCurrentDirectory() throws IOException {
        PwdCommand pwdCmd = new PwdCommand(this);
        if (!pwdCmd.execute()) {
            throw new IOException("PWD Command failed");
        }
        return pwdCmd.getCurrentDirectory();
    }
    
    /**
     * Builds tree structure using Command pattern
     */
    public void tree(String path, int indent) throws IOException {
        ListCommand listCmd = new ListCommand(this, path);
        if (!listCmd.execute()) {
            return;
        }
        List<String> listing = listCmd.getListing();
        List<String> subDirectories = new java.util.ArrayList<>();
        for (String line : listing) {
            String[] parts = line.split("\\s+");
            if (parts.length < 9) {
                continue;
            }
            
            StringBuilder nameBuilder = new StringBuilder();
            for (int i = 8; i < parts.length; i++) {
                nameBuilder.append(parts[i]).append(i == parts.length - 1 ? "" : " ");
            }
            String name = nameBuilder.toString();
            if (name.equals(".") || name.equals("..")) continue;
            
            for (int i = 0; i < indent; i++) System.out.print("│   ");
            
            if (line.startsWith("d")) {
                System.out.println("├── [" + name + "]"); 
                subDirectories.add(path.isEmpty() ? name : path + "/" + name);
            } else {
                System.out.println("├── " + name);
            }
        }
        
        for (String subDir : subDirectories) {
            tree(subDir, indent + 1);
        }
    }

    
    /**
     * Disconnects using the Command pattern
     */
    public void disconnect() {
        try {
            if (writer != null) {
                Commands quitCmd = new QuitCommand(this);
                quitCmd.execute();
            }
            if (reader != null) reader.close();
            if (writer != null) writer.close();
            if (controlSocket != null && !controlSocket.isClosed()) {
                controlSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Error during disconnect: " + e.getMessage());
        }
    }
}