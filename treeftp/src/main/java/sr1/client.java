import java.io.*;
import java.net.Socket;
import java.util.List;
/**
 * Client class to connect to an FTP server, login, and enter passive mode.
 */
public class client {
    // Control connection socket and I/O streams
    private Socket controlSocket;
    // Reader and writer for the control connection
    private BufferedReader reader;
    private PrintWriter writer;
    private String host;
    private int port;
    // Constructor
    public client(String host, int port) {
        this.host = host;
        this.port = port;
    }
    
    /**
     * Connects to the FTP server and reads the initial welcome message.
     * @throws IOException if an I/O error occurs when creating the socket or reading from it.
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
        System.out.println("Server: " + response);
    }
    
    /**
     * Reads a response from the server, handling multi-line responses.
     * @return The server's response as a String.
     * @throws IOException if an I/O error occurs when reading from the socket.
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
     * Logs in to the FTP server using the provided username and password.
     * @param username The username to log in with.
     * @param password The password to log in with.
     * @throws IOException if an I/O error occurs during communication with the server.
     */
    public void login(String username, String password) throws IOException {
        sendCommand("USER " + username);
        String response = readResponse();
        System.out.println("Server: " + response);
    
        sendCommand("PASS " + password);
        response = readResponse();
        System.out.println("Server: " + response);
    }
    
    /**
     * Sends a command to the FTP server.
     * @param command The command to send.
     */
    private void sendCommand(String command) {
        writer.print(command + "\r\n");
        writer.flush();
    }
    
    /**
     * Enters passive mode and returns a new socket for data transfer.
     * @return A Socket connected to the server's passive mode data port.
     * @throws IOException if an I/O error occurs during communication with the server.
     */
    public Socket passiveMode() throws IOException {
        sendCommand("PASV");
        String response = readResponse();
        System.out.println("Server: " + response);
        // Parse PASV response format: 227 Entering Passive Mode (h1,h2,h3,h4,p1,p2).
        response = response.replaceAll("\\.$", "");
        String[] parts = response.split("[,()]");
        int p1 = Integer.parseInt(parts[parts.length - 2].trim());
        int p2 = Integer.parseInt(parts[parts.length - 1].trim());
        int passivePort = (p1 * 256) + p2;
        Socket passiveSocket = new Socket(host, passivePort);
        return passiveSocket;
    }
    
    /**
     * Lists files in the current directory.
     * @throws IOException if an I/O error occurs during communication with the server.
     */
    public void listFiles() throws IOException {
        Socket dataSocket = passiveMode();        
        sendCommand("LIST");
        String response = readResponse();
        System.out.println("Server: " + response);    
        BufferedReader dataReader = new BufferedReader(
            new InputStreamReader(dataSocket.getInputStream())
        );
        System.out.println("\nDirectory listing:");
        System.out.println("==================");
        String line;
        while ((line = dataReader.readLine()) != null) {
            System.out.println(line);
        }
        System.out.println("==================");
        dataReader.close();
        dataSocket.close();        
        response = readResponse();
        System.out.println("Server: " + response);
    }
    /**
     * Changes to the parent directory on the FTP server.
     * @throws IOException
     */
    public void changeParentDirectory() throws IOException {
        sendCommand("CDUP");
        String response = readResponse();
        System.out.println("Server: " + response);
    }
    /**
     * Changes the current working directory on the FTP server.
     * @param directory
     * @throws IOException
     */
    public void changetoDirectory(String directory) throws IOException {
        sendCommand("CWD " + directory);
        String response = readResponse();
        System.out.println("Server: " + response);
    }
    /**
     * @return String the current working directory on the FTP server
     * @throws IOException
     */
    public String printWorkingDirectory()throws IOException{
        sendCommand("PWD");
        String response = readResponse();
        return response;
    }
public void tree(String path, int indent) throws IOException {
    Socket dataSocket = passiveMode();
    sendCommand("LIST " + path);    
    String response = readResponse();
    List<String> subDirectories = new java.util.ArrayList<>();
    try (BufferedReader dataReader = new BufferedReader(
            new InputStreamReader(dataSocket.getInputStream()))) {
        String line;
        while ((line = dataReader.readLine()) != null) {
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
    } finally {
        dataSocket.close();
        readResponse(); 
    }
    for (String subDir : subDirectories) {
        tree(subDir, indent + 1);
    }
}
    /**
     * Disconnects from the FTP server.
     */
    public void disconnect() {
        try {
            if (writer != null) {
                sendCommand("QUIT");
                String response = readResponse();
                System.out.println("Server: " + response);
            }
            if (reader != null) {
                reader.close();
            }
            if (writer != null) {
                writer.close();
            }
            if (controlSocket != null && !controlSocket.isClosed()) {
                controlSocket.close();
            }
            System.out.println("Disconnected from server.");
        } catch (IOException e) {
            System.err.println("Error during disconnect: " + e.getMessage());
        }
    }
   
    // Main method to run the client
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java client <server> <port> [username] [password]");
            System.exit(1);
        }

        String server = args[0];
        int port = Integer.parseInt(args[1]);
        String username = args.length > 2 ? args[2] : "anonymous";
        String password = args.length > 3 ? args[3] : "anonymous@";
        boolean jsonMode = args.length > 4 && args[4].equalsIgnoreCase("-json");
        client client = new client(server, port);

        try {
            System.out.println("Connecting to " + server + "...");
            client.connect();
            
            System.out.println("\nLogging in as " + username + "...");
            client.login(username, password);
            
            System.out.println("\nConnection successful!");
            client.tree("",0);
            client.disconnect();
            
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}