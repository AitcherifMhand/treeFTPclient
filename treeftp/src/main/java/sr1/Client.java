package sr1;

import java.io.*;
import java.net.Socket;
import java.net.SocketException;
import java.util.*;
import sr1.commands.*;
import sr1.exception.*;
import sr1.tree.*;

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
    private static boolean dir_flag = false;
    private static boolean info_flag = false;

    /**
     * Constructor
     * 
     * @param host
     * @param port
     */
    public Client(String host, int port) {
        this.host = host;
        this.port = port;
    }

    /**
     * Gets the host
     * 
     * @return The host address
     */
    public String getHost() {
        return host;
    }

    /**
     * Gets the port
     * 
     * @return The port number
     */
    public int getPort() {
        return port;
    }

    /**
     * Gets the dir flag
     * 
     * @return The dir flag
     */
    public static boolean isDirFlag() {
        return dir_flag;
    }

    /**
     * Sets the dir flag
     * 
     * @param flag The dir flag value
     */
    public static void setDirFlag(boolean flag) {
        dir_flag = flag;
    }

    /**
     * Sets the info flag
     * 
     * @param flag The info flag value
     */
    public static void setInfoFlag(boolean flag) {
        info_flag = flag;
    }

    /**
     * Gets the info flag
     * 
     * @return The info flag
     */
    public static boolean isInfoFlag() {
        return info_flag;
    }

    /**
     * Connects to the FTP server with retry logic
     * 
     * @throws ConnectionException if connection fails after retries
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
                        new InputStreamReader(controlSocket.getInputStream()));
                writer = new PrintWriter(
                        new OutputStreamWriter(controlSocket.getOutputStream()),
                        true);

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
                        System.out.println("Retrying in " + (RETRY_DELAY_MS / 1000) + " seconds...");
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new ConnectionException("Connection interrupted");
                    }
                }
            }
        }

        throw new ConnectionException(
                "Failed to connect after " + MAX_RETRIES + " attempts: " +
                        (lastException != null ? lastException.getMessage() : "Unknown error"));
    }

    /**
     * Checks if connection is still alive
     * 
     * @return true if connected, false otherwise
     */
    public boolean isConnected() {
        return controlSocket != null &&
                !controlSocket.isClosed() &&
                controlSocket.isConnected();
    }

    /**
     * Reconnects to the server
     * 
     * @throws ConnectionException if reconnection fails
     */
    public void reconnect() throws ConnectionException {
        disconnect();
        connect();
    }

    /**
     * Reads a response from the server with connection check
     * 
     * @return The server response
     * @throws IOException if reading fails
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
     * 
     * @param command FTP command to send
     * @throws IOException if sending fails
     */
    public void sendCommand(String command) throws IOException {
        if (!isConnected()) {
            throw new IOException("Not connected to server");
        }
        writer.print(command + "\r\n");
        writer.flush();
    }

    /**
     * Gets and displays the directory tree (text mode)
     * 
     * @param path     target directory
     * @param maxDepth maximum depth to traverse
     * @param bfsMode  whether to use BFS mode
     * @throws IOException if traversal fails
     * 
     */
    public void getTree(String path, int maxDepth, boolean bfsMode) throws IOException {
        try {
            ListCommand listCmd = new ListCommand(this, path);
            if (!listCmd.execute()) {
                System.err.println("Failed to list directory: " + path);
                return;
            }

            List<String> listing = listCmd.getListing();
            Tree tree = new Tree(this, listing);

            if (bfsMode) {
                tree.buildBfsTree(path, maxDepth);
            } else {
                tree.buildDfsTree(path, maxDepth);
            }
        } catch (IOException e) {
            if (e.getMessage().contains("Connection")) {
                System.err.println("Connection lost while traversing: " + path);
                throw e;
            }
            throw e;
        }
    }

    /**
     * Builds TreeNode structure for JSON output
     * 
     * @param path     target directory
     * @param maxDepth maximum depth to traverse
     * @param bfsMode  whether to use BFS mode
     * @return root TreeNode
     * @throws IOException if traversal fails
     * 
     */
    public TreeNode buildTreeNodeStructure(String path, int maxDepth, boolean bfsMode) throws IOException {
        try {
            ListCommand listCmd = new ListCommand(this, path);
            if (!listCmd.execute()) {
                System.err.println("Failed to list directory: " + path);
                return null;
            }

            List<String> listing = listCmd.getListing();
            Tree tree = new Tree(this, listing);

            if (bfsMode) {
                return tree.buildTreeNodeBFS(path, maxDepth);
            } else {
                return tree.buildTreeNode(path, maxDepth, 0);
            }
        } catch (IOException e) {
            if (e.getMessage().contains("Connection")) {
                System.err.println("Connection lost while building tree: " + path);
                throw e;
            }
            throw e;
        }
    }

    /**
     * Logs in using the Command pattern with retry
     * 
     * @param username FTP username
     * @param password FTP password
     * @throws IOException         if login fails after retries
     * @throws ConnectionException if connection issues occur
     * 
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
     * 
     * @param path target directory
     * @return list of file names
     * @throws IOException if LIST command fails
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
     * 
     * @param directory target directory
     * @return true if directory change was successful
     * @throws IOException if CWD command fails
     * 
     */
    public boolean changeDirectory(String directory) throws IOException {
        Commands cwdCmd = new CwdCommand(this, directory);
        return cwdCmd.execute();
    }

    /**
     * Changes to parent directory using the Command pattern
     * 
     * @return true if directory change was successful
     * @throws IOException if CDUP command fails
     */
    public boolean changeToParentDirectory() throws IOException {
        Commands cdupCmd = new CdupCommand(this);
        return cdupCmd.execute();
    }

    /**
     * Gets current working directory using the Command pattern
     * 
     * @return current directory path
     * @throws IOException if PWD command fails
     */
    public String getCurrentDirectory() throws IOException {
        PwdCommand pwdCmd = new PwdCommand(this);
        if (!pwdCmd.execute()) {
            throw new IOException("PWD command failed");
        }
        return pwdCmd.getCurrentDirectory();
    }

    /**
     * Disconnects using the Command pattern
     * 
     */
    public void disconnect() {
        try {
            if (writer != null && isConnected()) {
                Commands quitCmd = new QuitCommand(this);
                quitCmd.execute();
            }
        } catch (IOException e) {
            // Ignore exceptions during disconnect
        } finally {
            try {
                if (reader != null)
                    reader.close();
                if (writer != null)
                    writer.close();
                if (controlSocket != null && !controlSocket.isClosed()) {
                    controlSocket.close();
                }
            } catch (IOException e) {
                System.err.println("Error during disconnect: " + e.getMessage());
            }
        }
    }
}