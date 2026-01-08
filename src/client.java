import java.io.*;
import java.net.Socket;

public class client {
    private Socket controlSocket;
    private BufferedReader reader;
    private PrintWriter writer;
    private String host;
    private int port;

    public client(String host, int port) {
        this.host = host;
        this.port = port;
    }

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
    public void login(String username, String password) throws IOException {
        sendCommand("USER " + username);
        String response = readResponse();
        System.out.println("Server: " + response);
    
        sendCommand("PASS " + password);
        response = readResponse();
        System.out.println("Server: " + response);
    }

    public void disconnect() {
        // TODO
        }
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("java client <server> [username] [password]");
            System.exit(1);
        }

        String server = args[0];
        String username = args.length > 1 ? args[1] : "anonymous";
        String password = args.length > 2 ? args[2] : "anonymous@";

        client client = new client(server, 21);

        try {
            System.out.println("Connecting to " + server + "...");
            client.connect();
            
            System.out.println("\nLogging in as " + username + "...");
            client.login(username, password);
            
            System.out.println("\nConnection successful!");
            
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}