package tree;
import java.io.IOException;
import sr1.Client;
/**
 * Tree structure representation
 */
public class Tree {

    private List<String> listing;
    private List<String> subDirectories;
    public Tree(List<String> listCmd) {
        this.listing; = listCmd;
        this.subDirectories = new ArrayList<>();
    }
    /**
     * Builds tree structure (text mode, depth-first)
     */
    public void tree(String path, int indent, int maxDepth) throws IOException {
        if (maxDepth >= 0 && indent >= maxDepth) {
            return;
        }
        
        try {
            ListCommand listCmd = new ListCommand(this, path);
            if (!listCmd.execute()) {
                return;
            }
            
            List<String> listing = listCmd.getListing();
            List<String> subDirectories = new ArrayList<>();
            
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
                } else{
                    System.out.println("├── " + name);
                }
            }
            if(!dir_flag){
                for (String subDir : subDirectories) {
                    tree(subDir, indent + 1, maxDepth);
                }
        }     
        } catch (IOException e) {
            if (e.getMessage().contains("Connection")) {
                System.err.println("Connection lost while traversing: " + path);
                throw e;
            }
        }
    }
    
    /**
     * Builds tree structure using breadth-first search (text mode)
     */
    public void treeBFS(String path, int maxDepth) throws IOException {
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
                ListCommand listCmd = new ListCommand(this, currentPath);
                if (!listCmd.execute()) {
                    continue;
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
                    
                    StringBuilder output = new StringBuilder();
                    for (int i = 0; i < depth; i++) {
                        output.append("│   ");
                    }
                    
                    if (line.startsWith("d")) {
                        output.append("├── [").append(name).append("]");
                        String childPath = currentPath.isEmpty() ? name : currentPath + "/" + name;
                        queue.add(new PathDepthPair(childPath, depth + 1));
                    } else {
                        output.append("├── ").append(name);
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
     * Builds tree structure using breadth-first search 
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
                ListCommand listCmd = new ListCommand(this, currentPath);
                if (!listCmd.execute()) {
                    continue;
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