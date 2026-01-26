package sr1.tree;
import java.util.ArrayList;
import java.util.List;

public class TreeNode {
    private String name;
    private NodeType type; // "directory" or "file"
    private String path;
    private List<TreeNode> children;
    
    public TreeNode(String name, NodeType type, String path) {
        this.name = name;
        this.type = type;
        this.path = path;
        this.children = new ArrayList<>();
    }
    /**
     * Gets the name of the node
     * @return
     */
    public String getName() {
        return name;
    }
    /**
     * Gets the type of the node
     * @return The node type
     */
    public NodeType getType() {
        return type;
    }
    /**
     * Gets the path of the node
     * @return The path
     */
    public String getPath() {
        return path;
    }
    /**
     * Gets the list of child nodes
     * @return List of children
     */
    public List<TreeNode> getChildren() {
        return children;
    }
    /**
     * Adds a child node
     * @param child
     */
    public void addChild(TreeNode child) {
        children.add(child);
    }

}