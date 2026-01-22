package tree;
import java.io.IOException;
import java.util.*;
import sr1.Client;
import commands.ListCommand;

/**
 * Tree structure representation
 */
public class Tree {

    private Client client;
    private List<String> listing;
    private List<String> subDirectories;
    
    public Tree(Client client, List<String> listCmd) {
        this.client = client;
        this.listing = listCmd;
        this.subDirectories = new ArrayList<>();
    }
    
    /**
     * Builds tree structure (text mode, depth-first)
     */
    public void buildDfsTree(String path, int maxDepth) throws IOException {
        tree(path, 0, maxDepth);
    }
    
    /**
     * Builds tree structure using breadth-first search (text mode)
     */
    public void buildBfsTree(String path, int maxDepth) throws IOException {
        treeBFS(path, maxDepth);
    }
    
    /**
     * Internal method for depth-first tree building
     */
    private void tree(String path, int indent, int maxDepth) throws IOException {
        if (maxDepth >= 0 && indent >= maxDepth) {
            return;
        }
        
        List<String> directories = new ArrayList<>();
        
        for (String line : listing) {
            String[] parts = line.split("\\s+");
            if (parts.length < 9) continue;
            
            StringBuilder nameBuilder = new StringBuilder();
            for (int i = 8; i < parts.length; i++) {
                nameBuilder.append(parts[i]);
                if (i < parts.length - 1) {
                    nameBuilder.append(" ");
                }
            }
            String name = nameBuilder.toString();
            if (name.equals(".") || name.equals("..")) continue;
            
            for (int i = 0; i < indent; i++) {
                System.out.print("│   ");
            }
            
            boolean isDirectory = line.startsWith("d");
            
            // Skip files if -dir flag is set
            if (Client.isDirFlag() && !isDirectory) {
                continue; 
            }
            
            if (isDirectory) {
                if (Client.isInfoFlag()) {
                    System.out.println("├── [" + name + "] " + line);
                } else {
                    System.out.println("├── [" + name + "]");
                }
                directories.add(path.isEmpty() ? name : path + "/" + name);
            } else {
                if (Client.isInfoFlag()) {
                    System.out.println("├── " + name + " " + line);
                } else {
                    System.out.println("├── " + name);
                }
            }
        }
        
        for (String subDir : directories) {
            try {
                ListCommand listCmd = new ListCommand(client, subDir);
                if (listCmd.execute()) {
                    Tree subTree = new Tree(client, listCmd.getListing());
                    subTree.tree(subDir, indent + 1, maxDepth);
                }
            } catch (IOException e) {
                if (e.getMessage().contains("Connection")) {
                    System.err.println("Connection lost while traversing: " + subDir);
                    throw e;
                }
            }
        }
    }
    
    /**
     * Builds tree structure using breadth-first search (text mode)
     */
    private void treeBFS(String path, int maxDepth) throws IOException {
        Queue<PathDepthPair> queue = new LinkedList<>();
        queue.add(new PathDepthPair(path, 0));
        
        Map<Integer, List<String>> levelMap = new LinkedHashMap<>();
        
        while (!queue.isEmpty()) {
            PathDepthPair current = queue.poll();
            String currentPath = current.path;
            int depth = current.depth;
            
            if (maxDepth >= 0 && depth >= maxDepth) {
                continue;
            }
            
            try {
                ListCommand listCmd = new ListCommand(client, currentPath);
                if (!listCmd.execute()) {
                    continue;
                }
                
                List<String> listing = listCmd.getListing();
                
                for (String line : listing) {
                    String[] parts = line.split("\\s+");
                    if (parts.length < 9) continue;
                    
                    StringBuilder nameBuilder = new StringBuilder();
                    for (int i = 8; i < parts.length; i++) {
                        nameBuilder.append(parts[i]);
                        if (i < parts.length - 1) {
                            nameBuilder.append(" ");
                        }
                    }
                    String name = nameBuilder.toString();
                    if (name.equals(".") || name.equals("..")) continue;
                    
                    boolean isDirectory = line.startsWith("d");
                    
                    /// Skip files if -dir flag is set
                    if (Client.isDirFlag() && !isDirectory) {
                        continue; 
                    }
                    
                    StringBuilder output = new StringBuilder();
                    for (int i = 0; i < depth; i++) {
                        output.append("│   ");
                    }
                    
                    if (isDirectory) {
                        if (Client.isInfoFlag()) {
                            output.append("├── [").append(name).append("] ").append(line);
                        } else {
                            output.append("├── [").append(name).append("]");
                        }
                        String childPath = currentPath.isEmpty() ? name : currentPath + "/" + name;
                        queue.add(new PathDepthPair(childPath, depth + 1));
                    } else {
                        if (Client.isInfoFlag()) {
                            output.append("├── ").append(name).append(" ").append(line);
                        } else {
                            output.append("├── ").append(name);
                        }
                    }
                    
                    levelMap.computeIfAbsent(depth, k -> new ArrayList<>()).add(output.toString());
                }
                
            } catch (IOException e) {
                if (e.getMessage().contains("Connection")) {
                    System.err.println("Connection lost while traversing: " + currentPath);
                    throw e;
                }
            }
        }
        
        for (List<String> levelItems : levelMap.values()) {
            for (String item : levelItems) {
                System.out.println(item);
            }
        }
    }
    
    /**
     * Builds tree structure and returns TreeNode (for JSON, depth-first)
     */
    public TreeNode buildTreeNode(String path, int maxDepth, int currentDepth) throws IOException {
        if (maxDepth >= 0 && currentDepth >= maxDepth) {
            return null;
        }
        
        String dirName = path.isEmpty() ? "/" : path.substring(path.lastIndexOf('/') + 1);
        TreeNode node = new TreeNode(dirName, "directory", path);
        
        try {
            ListCommand listCmd = new ListCommand(client, path);
            if (!listCmd.execute()) {
                return node;
            }
            
            List<String> listing = listCmd.getListing();
            
            for (String line : listing) {
                String[] parts = line.split("\\s+");
                if (parts.length < 9) continue;
                
                StringBuilder nameBuilder = new StringBuilder();
                for (int i = 8; i < parts.length; i++) {
                    nameBuilder.append(parts[i]);
                    if (i < parts.length - 1) {
                        nameBuilder.append(" ");
                    }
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
     * Builds tree structure using breadth-first search (for JSON)
     */
    public TreeNode buildTreeNodeBFS(String path, int maxDepth) throws IOException {
        String rootName = path.isEmpty() ? "/" : path.substring(path.lastIndexOf('/') + 1);
        TreeNode root = new TreeNode(rootName, "directory", path);
        
        Queue<TreeNodeDepthPair> queue = new LinkedList<>();
        queue.add(new TreeNodeDepthPair(root, path, 0));
        
        while (!queue.isEmpty()) {
            TreeNodeDepthPair current = queue.poll();
            TreeNode currentNode = current.node;
            String currentPath = current.path;
            int depth = current.depth;
            
            if (maxDepth >= 0 && depth >= maxDepth) {
                continue;
            }
            
            try {
                ListCommand listCmd = new ListCommand(client, currentPath);
                if (!listCmd.execute()) {
                    continue;
                }
                
                List<String> listing = listCmd.getListing();
                
                for (String line : listing) {
                    String[] parts = line.split("\\s+");
                    if (parts.length < 9) continue;
                    
                    StringBuilder nameBuilder = new StringBuilder();
                    for (int i = 8; i < parts.length; i++) {
                        nameBuilder.append(parts[i]);
                        if (i < parts.length - 1) {
                            nameBuilder.append(" ");
                        }
                    }
                    String name = nameBuilder.toString();
                    if (name.equals(".") || name.equals("..")) continue;
                    
                    String childPath = currentPath.isEmpty() ? name : currentPath + "/" + name;
                    
                    if (line.startsWith("d")) {
                        TreeNode childNode = new TreeNode(name, "directory", childPath);
                        currentNode.addChild(childNode);
                        queue.add(new TreeNodeDepthPair(childNode, childPath, depth + 1));
                    } else {
                        TreeNode fileNode = new TreeNode(name, "file", childPath);
                        currentNode.addChild(fileNode);
                    }
                }
                
            } catch (IOException e) {
                if (e.getMessage().contains("Connection")) {
                    System.err.println("Connection lost while building tree at: " + currentPath);
                    throw e;
                }
            }
        }
        
        return root;
    }
    
    private static class PathDepthPair {
        String path;
        int depth;
        
        PathDepthPair(String path, int depth) {
            this.path = path;
            this.depth = depth;
        }
    }
    
    private static class TreeNodeDepthPair {
        TreeNode node;
        String path;
        int depth;
        
        TreeNodeDepthPair(TreeNode node, String path, int depth) {
            this.node = node;
            this.path = path;
            this.depth = depth;
        }
    }
}