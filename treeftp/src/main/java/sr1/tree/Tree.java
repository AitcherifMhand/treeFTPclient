package sr1.tree;

import java.io.IOException;
import java.util.*;
import sr1.Client;
import sr1.commands.*;

/**
 * Tree structure representation
 */
public class Tree {

    private Client client;
    private List<String> listing;

    public Tree(Client client, List<String> listCmd) {
        this.client = client;
        this.listing = listCmd;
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
     * Builds tree structure (depth-first)
     * 
     * @param path     Current directory path
     * @param indent   Current indentation level
     * @param maxDepth Maximum depth to traverse
     * @throws IOException
     */
    private void tree(String path, int indent, int maxDepth) throws IOException {
        if (maxDepth >= 0 && indent >= maxDepth) {
            return;
        }

        List<String> directories = new ArrayList<>();
        List<String> files = new ArrayList<>();
        List<String> directoryLines = new ArrayList<>();
        List<String> fileLines = new ArrayList<>();

        for (String line : listing) {
            String[] parts = line.split("\\s+");
            if (parts.length < 9)
                continue;

            StringBuilder nameBuilder = new StringBuilder();
            for (int i = 8; i < parts.length; i++) {
                nameBuilder.append(parts[i]);
                if (i < parts.length - 1) {
                    nameBuilder.append(" ");
                }
            }
            String name = nameBuilder.toString();
            if (name.equals(".") || name.equals(".."))
                continue;

            boolean isDirectory = line.startsWith("d");

            if (Client.isDirFlag() && !isDirectory) {
                continue;
            }

            if (isDirectory) {
                directories.add(name);
                directoryLines.add(line);
            } else {
                files.add(name);
                fileLines.add(line);
            }
        }

        int totalItems = files.size() + directories.size();
        int itemCount = 0;

        for (int i = 0; i < files.size(); i++) {
            itemCount++;
            boolean isLast = (itemCount == totalItems);

            for (int j = 0; j < indent; j++) {
                System.out.print("│   ");
            }

            String prefix = isLast ? "└── " : "├── ";

            if (Client.isInfoFlag()) {
                System.out.println(prefix + files.get(i) + " " + fileLines.get(i));
            } else {
                System.out.println(prefix + files.get(i));
            }
        }

        for (int i = 0; i < directories.size(); i++) {
            String dirName = directories.get(i);
            String dirLine = directoryLines.get(i);
            itemCount++;
            boolean isLast = (itemCount == totalItems);

            for (int j = 0; j < indent; j++) {
                System.out.print("│   ");
            }

            String prefix = isLast ? "└── " : "├── ";

            if (Client.isInfoFlag()) {
                System.out.println(prefix + "[" + dirName + "] " + dirLine);
            } else {
                System.out.println(prefix + "[" + dirName + "]");
            }

            try {
                CwdCommand cwdCmd = new CwdCommand(client, dirName);
                if (cwdCmd.execute()) {
                    ListCommand listCmd = new ListCommand(client);
                    if (listCmd.execute()) {
                        Tree subTree = new Tree(client, listCmd.getListing());
                        subTree.tree("", indent + 1, maxDepth);
                    }
                    CdupCommand cdupCmd = new CdupCommand(client);
                    cdupCmd.execute();
                }
            } catch (IOException e) {
                if (e.getMessage().contains("Connection")) {
                    System.err.println("Connection lost while traversing: " + dirName);
                    throw e;
                }
            }
        }
    }

    /**
     * Builds tree structure using breadth-first search (text mode)
     * This processes directories level by level but prints in tree order
     * 
     * @param path     Starting directory path
     * @param maxDepth Maximum depth to traverse
     * @throws IOException
     */
    private void treeBFS(String path, int maxDepth) throws IOException {
        Queue<PathDepthPair> queue = new LinkedList<>();
        queue.add(new PathDepthPair(path, 0, null));

        Map<String, List<TreePrintNode>> childrenByParent = new LinkedHashMap<>();
        childrenByParent.put("", new ArrayList<>());

        String initialDir = null;
        try {
            PwdCommand pwdCmd = new PwdCommand(client);
            if (pwdCmd.execute()) {
                initialDir = pwdCmd.getCurrentDirectory();
            }
        } catch (IOException e) {
            // Ignore exceptions during PWD
        }

        while (!queue.isEmpty()) {
            PathDepthPair current = queue.poll();
            String currentPath = current.path;
            int depth = current.depth;
            String parentPath = current.parentPath;

            if (maxDepth >= 0 && depth >= maxDepth) {
                continue;
            }

            try {
                if (initialDir != null && depth > 0) {
                    CwdCommand resetCmd = new CwdCommand(client, initialDir);
                    resetCmd.execute();
                }

                if (!currentPath.isEmpty()) {
                    CwdCommand cwdCmd = new CwdCommand(client, currentPath);
                    if (!cwdCmd.execute()) {
                        continue;
                    }
                }

                ListCommand listCmd = new ListCommand(client);
                if (!listCmd.execute()) {
                    continue;
                }

                List<String> listing = listCmd.getListing();

                for (String line : listing) {
                    String[] parts = line.split("\\s+");
                    if (parts.length < 9)
                        continue;

                    StringBuilder nameBuilder = new StringBuilder();
                    for (int i = 8; i < parts.length; i++) {
                        nameBuilder.append(parts[i]);
                        if (i < parts.length - 1) {
                            nameBuilder.append(" ");
                        }
                    }
                    String name = nameBuilder.toString();
                    if (name.equals(".") || name.equals(".."))
                        continue;

                    boolean isDirectory = line.startsWith("d");

                    if (Client.isDirFlag() && !isDirectory) {
                        continue;
                    }

                    String childFullPath = currentPath.isEmpty() ? name : currentPath + "/" + name;

                    TreePrintNode printNode = new TreePrintNode(name, depth, isDirectory, line, childFullPath,
                            currentPath);

                    if (!childrenByParent.containsKey(currentPath)) {
                        childrenByParent.put(currentPath, new ArrayList<>());
                    }
                    childrenByParent.get(currentPath).add(printNode);

                    if (isDirectory) {
                        queue.add(new PathDepthPair(childFullPath, depth + 1, currentPath));
                    }
                }

            } catch (IOException e) {
                if (e.getMessage().contains("Connection")) {
                    System.err.println("Connection lost while traversing: " + currentPath);
                    throw e;
                }
            }
        }

        if (initialDir != null) {
            try {
                CwdCommand resetCmd = new CwdCommand(client, initialDir);
                resetCmd.execute();
            } catch (IOException e) {
                // Ignore exceptions during reset 
            }
        }

        printTree(childrenByParent, "", 0);
    }

    /**
     * Prints the tree structure recursively
     * 
     * @param childrenByParent
     * @param currentPath
     * @param depth
     */
    private void printTree(Map<String, List<TreePrintNode>> childrenByParent, String currentPath, int depth) {
        List<TreePrintNode> children = childrenByParent.get(currentPath);
        if (children == null || children.isEmpty()) {
            return;
        }

        for (int i = 0; i < children.size(); i++) {
            TreePrintNode node = children.get(i);
            boolean isLast = (i == children.size() - 1);

            for (int j = 0; j < depth; j++) {
                System.out.print("│   ");
            }

            String prefix = isLast ? "└── " : "├── ";

            if (node.isDirectory) {
                if (Client.isInfoFlag()) {
                    System.out.println(prefix + "[" + node.name + "] " + node.fullLine);
                } else {
                    System.out.println(prefix + "[" + node.name + "]");
                }
                printTree(childrenByParent, node.path, depth + 1);
            } else {
                if (Client.isInfoFlag()) {
                    System.out.println(prefix + node.name + " " + node.fullLine);
                } else {
                    System.out.println(prefix + node.name);
                }
            }
        }
    }

    /**
     * Builds tree structure and returns TreeNode (for JSON, depth-first)
     * 
     * @param path         Current directory path
     * @param maxDepth     Maximum depth to traverse
     * @param currentDepth Current depth in recursion
     * @return Root TreeNode of the built structure
     */
    public TreeNode buildTreeNode(String path, int maxDepth, int currentDepth) throws IOException {
        if (maxDepth >= 0 && currentDepth >= maxDepth) {
            return null;
        }

        String dirName = path.isEmpty() ? "/" : path.substring(path.lastIndexOf('/') + 1);
        TreeNode node = new TreeNode(dirName, NodeType.DIRECTORY, path);

        try {
            ListCommand listCmd = new ListCommand(client, path);
            if (!listCmd.execute()) {
                return node;
            }

            List<String> listing = listCmd.getListing();

            for (String line : listing) {
                String[] parts = line.split("\\s+");
                if (parts.length < 9)
                    continue;

                StringBuilder nameBuilder = new StringBuilder();
                for (int i = 8; i < parts.length; i++) {
                    nameBuilder.append(parts[i]);
                    if (i < parts.length - 1) {
                        nameBuilder.append(" ");
                    }
                }
                String name = nameBuilder.toString();
                if (name.equals(".") || name.equals(".."))
                    continue;

                String childPath = path.isEmpty() ? name : path + "/" + name;

                if (line.startsWith("d")) {
                    TreeNode childNode = buildTreeNode(childPath, maxDepth, currentDepth + 1);
                    if (childNode != null) {
                        node.addChild(childNode);
                    }
                } else {
                    TreeNode fileNode = new TreeNode(name, NodeType.FILE, childPath);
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
     * 
     * @param path     Starting directory path
     * @param maxDepth Maximum depth to traverse
     * @return Root TreeNode of the built structure
     * @throws IOException
     */
    public TreeNode buildTreeNodeBFS(String path, int maxDepth) throws IOException {
        String rootName = path.isEmpty() ? "/" : path.substring(path.lastIndexOf('/') + 1);
        TreeNode root = new TreeNode(rootName, NodeType.DIRECTORY, path);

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
                    if (parts.length < 9)
                        continue;

                    StringBuilder nameBuilder = new StringBuilder();
                    for (int i = 8; i < parts.length; i++) {
                        nameBuilder.append(parts[i]);
                        if (i < parts.length - 1) {
                            nameBuilder.append(" ");
                        }
                    }
                    String name = nameBuilder.toString();
                    if (name.equals(".") || name.equals(".."))
                        continue;

                    String childPath = currentPath.isEmpty() ? name : currentPath + "/" + name;

                    if (line.startsWith("d")) {
                        TreeNode childNode = new TreeNode(name, NodeType.DIRECTORY, childPath);
                        currentNode.addChild(childNode);
                        queue.add(new TreeNodeDepthPair(childNode, childPath, depth + 1));
                    } else {
                        TreeNode fileNode = new TreeNode(name, NodeType.FILE, childPath);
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

    /**
     * Helper class to store path and depth information for BFS traversal
     */
    private static class PathDepthPair {
        String path;
        int depth;
        String parentPath;

        PathDepthPair(String path, int depth, String parentPath) {
            this.path = path;
            this.depth = depth;
            this.parentPath = parentPath;
        }
    }

    /**
     * Helper class to store TreeNode and depth information for BFS traversal
     */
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

    /**
     * Helper class to store information for printing tree structure
     */
    private static class TreePrintNode {
        String name;
        int depth;
        boolean isDirectory;
        String fullLine;
        String path;
        String parentPath;

        TreePrintNode(String name, int depth, boolean isDirectory, String fullLine, String path, String parentPath) {
            this.name = name;
            this.depth = depth;
            this.isDirectory = isDirectory;
            this.fullLine = fullLine;
            this.path = path;
            this.parentPath = parentPath;
        }
    }
}