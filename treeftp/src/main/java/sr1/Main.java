public class Main {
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
