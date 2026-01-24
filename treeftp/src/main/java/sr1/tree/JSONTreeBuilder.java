package sr1.tree;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class JSONTreeBuilder {
    
    /**
     * Converts a TreeNode to JSON string
     * @param root The root node of the tree
     * @param pretty Whether to pretty-print the JSON
     * @return JSON string representation
     */
    public static String toJSON(TreeNode root, boolean pretty) {
        Gson gson;
        if (pretty) {
            gson = new GsonBuilder().setPrettyPrinting().create();
        } else {
            gson = new Gson();
        }
        return gson.toJson(root);
    }
    
    /**
     * Converts a TreeNode to pretty-printed JSON string
     * @param root The root node of the tree
     * @return Pretty-printed JSON string
     */
    public static String toJSON(TreeNode root) {
        return toJSON(root, true);
    }
}