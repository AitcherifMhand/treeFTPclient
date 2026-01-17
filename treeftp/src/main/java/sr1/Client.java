package sr1;
import java.io.*;
import java.net.Socket;
import java.net.SocketException;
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
    private static final int MAX_RETRIES = 3;
    private static final int RETRY_DELAY_MS = 2000;
    
    public Client(String host, int port) {
        this.host = host;
        this.port = port;
    }
    
    public String getHost() {
        return host;
    }
    
    /**
     * Connects to the FTP server with retry logic
     */
    public void connect() throws ConnectionException {
        int attempts = 0;
        Exception lastException = null;
        
        while (attempts < MAX_RETRIES) {
            try {
                attempts++;
                System.out.println("Connection attempt " + attempts + " of " + MAX_RETRIES + "...");
                
                controlSocket = new Socket(host, port);
                controlSocket.setSoTimeout(30000); // 30 second timeout
                
                reader = new BufferedReader(
                    new InputStreamReader(controlSocket.getInputStream())
                );
                writer = new PrintWriter(
                    new OutputStreamWriter(controlSocket.getOutputStream()), 
                    true
                );
                
                String response = readResponse();
                if (response.startsWith("2")) {
                    System.out.println("Connected successfully!");
                    return;
                }
                
            } catch (IOException e) {
                lastException = e;
                System.err.println("Connection attempt " + attempts + " failed: " + e.getMessage());
                
                if (attempts < MAX_RETRIES) {
                    try {
                        System.out.println("Retrying in " + (RETRY_DELAY_MS/1000) + " seconds...");
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new ConnectionException("Connection interrupted");
                    }
                }
            }
        }
        
        throw new ConnectionException(
            "Failed to connect after "
        );
    }
    
    /**
     * Checks if connection is still alive
     */
    public boolean isConnected() {
        return controlSocket != null && 
               !controlSocket.isClosed() && 
               controlSocket.isConnected();
    }
    
    /**
     * Reconnects to the server
     */
    public void reconnect() throws ConnectionException {
        disconnect();
        connect();
    }
    
    /**
     * Reads a response from the server with connection check
     */
    public String readResponse() throws IOException {
        try {
            StringBuilder response = new StringBuilder();
            String line = reader.readLine();
            
            if (line == null) {
                throw new IOException("Connection closed by server");
            }
            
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
            
        } catch (SocketException e) {
            throw new IOException("Connection lost: " + e.getMessage(), e);
        }
    }
    
    /**
     * Sends a command to the FTP server
     */
    public void sendCommand(String command) throws IOException {
        if (!isConnected()) {
            throw new IOException("Not connected to server");
        }
        writer.print(command + "\r\n");
        writer.flush();
    }
    
    /**
     * Logs in using the Command pattern with retry
     */
    public void login(String username, String password) throws IOException, ConnectionException {
        int attempts = 0;
        
        while (attempts < MAX_RETRIES) {
            try {
                attempts++;
                
                Commands userCmd = new UserCommand(this, username);
                if (!userCmd.execute()) {
                    throw new IOException("USER command failed");
                }
                
                Commands passCmd = new PassCommand(this, password);
                if (!passCmd.execute()) {
                    throw new IOException("PASS command failed");
                }
                
                return;
                
            } catch (IOException e) {
                if (e.getMessage().contains("Connection") && attempts < MAX_RETRIES) {
                    System.err.println("Login failed, reconnecting... (attempt " + attempts + ")");
                    reconnect();
                } else {
                    throw e;
                }
            }
        }
        
        throw new IOException("Login failed after " + MAX_RETRIES + " attempts");
    }
    
    /**
     * Lists files using the Command pattern
     */
    public List<String> listFiles(String path) throws IOException {
        ListCommand listCmd = new ListCommand(this, path);
        if (!listCmd.execute()) {
            throw new IOException("LIST command failed");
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
            throw new IOException("PWD command failed");
        }
        return pwdCmd.getCurrentDirectory();
    }
    
    /**
     * Builds tree structure (text mode)
     */
    public void tree(String path, int indent) throws IOException {
        try {
            ListCommand listCmd = new ListCommand(this, path);
            if (!listCmd.execute()) {
                return;
            }
            
            List<String> listing = listCmd.getListing();
            List<String> subDirectories = new java.util.ArrayList<>();
            
            for (String line : listing) {
                String[] parts = line.split("\\s+");
                if (parts.length < 9) continue;
                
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
            
        } catch (IOException e) {
            if (e.getMessage().contains("Connection")) {
                System.err.println("Connection lost while traversing: " + path);
                throw e;
            }
            // Other errors, just skip this directory
        }
    }
    
    /**
     * Builds tree structure and returns TreeNode (for JSON)
     */
    public TreeNode buildTreeNode(String path, int maxDepth, int currentDepth) throws IOException {
        if (maxDepth > 0 && currentDepth >= maxDepth) {
            return null;
        }
        
        String dirName = path.isEmpty() ? "/" : path.substring(path.lastIndexOf('/') + 1);
        TreeNode node = new TreeNode(dirName, "directory", path);
        
        try {
            ListCommand listCmd = new ListCommand(this, path);
            if (!listCmd.execute()) {
                return node;
            }
            
            List<String> listing = listCmd.getListing();
            
            for (String line : listing) {
                String[] parts = line.split("\\s+");
                if (parts.length < 9) continue;
                
                StringBuilder nameBuilder = new StringBuilder();
                for (int i = 8; i < parts.length; i++) {
                    nameBuilder.append(parts[i]).append(i == parts.length - 1 ? "" : " ");
                }
                String name = nameBuilder.toString();
                if (name.equals(".") || name.equals("..")) continue;
                
                String childPath = path.isEmpty() ? name : path + "/" + name;
                
                if (line.startsWith("d")) {
                    TreeNode childNode = buildTreeNode(childPath, maxDepth, currentDepth + 1);
                    if (childNode != null) {
                        node.addChild(childNode);
                    }
                } else {
                    TreeNode fileNode = new TreeNode(name, "file", childPath);
                    node.addChild(fileNode);
                }
            }
            
        } catch (IOException e) {
            if (e.getMessage().contains("Connection")) {
                System.err.println("Connection lost while building tree at: " + path);
                throw e;
            }
        }
        
        return node;
    }
    
    /**
     * Disconnects using the Command pattern
     */
    public void disconnect() {
        try {
            if (writer != null && isConnected()) {
                Commands quitCmd = new QuitCommand(this);
                quitCmd.execute();
            }
        } catch (IOException e) {
            // Ignore errors during disconnect
        } finally {
            try {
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
}