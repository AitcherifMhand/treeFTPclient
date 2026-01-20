package tree;
import java.util.ArrayList;
import java.util.List;

public class TreeNode {
    private String name;
    private String type; // "directory" or "file"
    private String path;
    private List<TreeNode> children;
    
    public TreeNode(String name, String type, String path) {
        this.name = name;
        this.type = type;
        this.path = path;
        this.children = new ArrayList<>();
    }
    
    public String getName() {
        return name;
    }
    
    public String getType() {
        return type;
    }
    
    public String getPath() {
        return path;
    }
    
    public List<TreeNode> getChildren() {
        return children;
    }
    
    public void addChild(TreeNode child) {
        children.add(child);
    }
    
    public boolean isDirectory() {
        return "directory".equals(type);
    }
}