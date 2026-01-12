import java.io.*;
import java.net.Socket;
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
        String line;
        line = reader.readLine();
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
        writer.println(command);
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
        // Parse PASV response format: 227 Entering Passive Mode (h1,h2,h3,h4,p1,p2)
        String[] parts = response.split("[,()]");
        int p1 = Integer.parseInt(parts[parts.length - 2].trim());
        int p2 = Integer.parseInt(parts[parts.length - 1].trim());
        int passivePort = (p1 * 256) + p2;
        Socket passiveSocket = new Socket(host, passivePort);
        return passiveSocket;
    }
    public void disconnect() {
        // TODO
        }
   
    // Main method to run the client
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("java client <server> [username] [password]");
            System.exit(1);
        }

        String server = args[0];
        int port = Integer.parseInt(args[1]);
        String username = args.length > 2 ? args[2] : "anonymous";
        String password = args.length > 3 ? args[3] : "anonymous@";
        client client = new client(server, port);

        try {
            System.out.println("Connecting to " + server + "...");
            client.connect();
            
            System.out.println("\nLogging in as " + username + "...");
            client.login(username, password);
            
            System.out.println("\nConnection successful!");
            client.passiveMode();

            
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
 }