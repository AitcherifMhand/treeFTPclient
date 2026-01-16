package sr1;
import java.io.*;
import java.net.Socket;
import java.util.List;

public class Main {
     // Main method to run the Client
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java Client <server> <port> [username] [password]");
            System.exit(1);
        }

        String server = args[0];
        int port = Integer.parseInt(args[1]);
        String username = args.length > 2 ? args[2] : "anonymous";
        String password = args.length > 3 ? args[3] : "anonymous@";
        boolean jsonMode = args.length > 4 && args[4].equalsIgnoreCase("-json");
        Client Client = new Client(server, port);

        try {
            System.out.println("Connecting to " + server + "...");
            Client.connect();
            
            System.out.println("\nLogging in as " + username + "...");
            Client.login(username, password);
            
            System.out.println("\nConnection successful!");
            Client.tree("",0);
            Client.disconnect();
            System.out.println("\nConnection closed!");

            
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());        }
    }
}
