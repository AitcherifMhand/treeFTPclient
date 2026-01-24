package sr1;
import java.io.*;
import sr1.exception.*;
import sr1.tree.*;

public class Main {
    // Main method to run the Client
    public static void main(String[] args) throws ConnectionException {
        if (args.length < 1) {
            System.out.println("Usage: java -jar TreeFtp.jar <server> [username] [password] [-json] [-depth N] [-bfs] [-dir] [-f] [-port N]");
            System.out.println("Options:");
            System.out.println("  -json       Output as JSON instead of text tree");
            System.out.println("  -depth N    Limit tree depth to N levels");
            System.out.println("  -bfs        Use breadth-first search instead of depth-first");
            System.out.println("  -dir        Print only directories");
            System.out.println("  -f          Show full information for every entry");
            System.out.println("  -port N     Specify port number (default: 21)");
            System.exit(1);
        }

        String server = args[0];
        int port = 21;
        String username = "anonymous";
        String password = "anonymous@";
        boolean jsonMode = false;
        boolean bfsMode = false;
        int maxDepth = -1;
        boolean dirMode = false;
        boolean fullInfo = false;
        int argIndex = 1;
        
        if (argIndex < args.length && !args[argIndex].startsWith("-")) {
            username = args[argIndex++];
        }
        
        if (argIndex < args.length && !args[argIndex].startsWith("-")) {
            password = args[argIndex++];
        }
        
        while (argIndex < args.length) {
            String arg = args[argIndex];
            
            if (arg.equalsIgnoreCase("-json")) {
                jsonMode = true;
                argIndex++;
            } else if (arg.equalsIgnoreCase("-bfs")) {
                bfsMode = true;
                argIndex++;
            } else if (arg.equalsIgnoreCase("-dir")) {
                dirMode = true;
                argIndex++;
            } else if (arg.equalsIgnoreCase("-f")) {
                fullInfo = true;
                argIndex++;
            } else if (arg.equalsIgnoreCase("-depth")) {
                if (argIndex + 1 < args.length) {
                    try {
                        maxDepth = Integer.parseInt(args[argIndex + 1]);
                        argIndex += 2;
                    } catch (NumberFormatException e) {
                        System.err.println("Error: Invalid depth value: " + args[argIndex + 1]);
                        System.exit(1);
                    }
                } else {
                    System.err.println("Error: -depth option requires a numeric value");
                    System.exit(1);
                }
            } else if (arg.equalsIgnoreCase("-port")) {
                if (argIndex + 1 < args.length) {
                    try {
                        port = Integer.parseInt(args[argIndex + 1]);
                        argIndex += 2;
                    } catch (NumberFormatException e) {
                        System.err.println("Error: Invalid port value: " + args[argIndex + 1]);
                        System.exit(1);
                    }
                } else {
                    System.err.println("Error: -port option requires a numeric value");
                    System.exit(1);
                }
            } else {
                System.err.println("Error: Unknown option: " + arg);
                System.exit(1);
            }
        }
        
        Client client = new Client(server, port);
        Client.setDirFlag(dirMode);
        Client.setInfoFlag(fullInfo);
        
        try {
            System.out.println("Connecting to " + server + ":" + port + "...");
            client.connect();
            
            System.out.println("\nLogging in as " + username + "...");
            client.login(username, password);
            
            System.out.println("\nConnection successful!");
            if (!jsonMode) {
                System.out.println("Traversal mode: " + (bfsMode ? "Breadth-First" : "Depth-First"));
                if (maxDepth >= 0) {
                    System.out.println("Max depth: " + maxDepth);
                }
                if (dirMode) {
                    System.out.println("Filter: Directories only");
                }
                if (fullInfo) {
                    System.out.println("Mode: Full information");
                }
                System.out.println();
            }
            
            if (jsonMode) {
                TreeNode root = client.buildTreeNodeStructure("", maxDepth, bfsMode);
                String json = JSONTreeBuilder.toJSON(root);
                System.out.println(json);
            } else {
                client.getTree("", maxDepth, bfsMode);
            }
            
            client.disconnect();
            if (!jsonMode) {
                System.out.println("\nConnection closed!");
            }
            
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}