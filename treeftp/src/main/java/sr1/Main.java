package sr1;
import java.io.*;

public class Main {
    // Main method to run the Client
    public static void main(String[] args) throws ConnectionException {
        if (args.length < 2) {
            System.out.println("Usage: java Client <server> <port> [username] [password] [-json]");
            System.exit(1);
        }

        String server = args[0];
        int port = 21;
        String username = args.length > 1 ? args[1] : "anonymous";
        String password = args.length > 2 ? args[2] : "anonymous@";
        boolean jsonMode = args.length > 3 && args[3].equalsIgnoreCase("-json");
        
        Client client = new Client(server, port);

        try {
            System.out.println("Connecting to " + server + "...");
            client.connect();
            
            System.out.println("\nLogging in as " + username + "...");
            client.login(username, password);
            
            System.out.println("\nConnection successful!");
            
            if (jsonMode) {
                TreeNode root = client.buildTreeNode("", -1, 0);
                String json = JSONTreeBuilder.toJSON(root);
                System.out.println(json);
            } else {
                client.tree("", 0);
            }
            
            client.disconnect();
            System.out.println("\nConnection closed!");
            
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}