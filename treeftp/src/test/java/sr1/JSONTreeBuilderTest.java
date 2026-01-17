package sr1;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.google.gson.*;

class JSONTreeBuilderTest {
    
    @Test
    void testToJSONCreatesValidJSON() {
        TreeNode root = new TreeNode("root", "directory", "/");
        TreeNode child = new TreeNode("file.txt", "file", "/file.txt");
        root.addChild(child);
        
        String json = JSONTreeBuilder.toJSON(root, false);
        
        assertNotNull(json);
        assertTrue(json.contains("\"name\":\"root\""));
        assertTrue(json.contains("\"type\":\"directory\""));
        assertTrue(json.contains("\"name\":\"file.txt\""));
    }
    
    @Test
    void testToJSONWithPrettyPrinting() {
        TreeNode root = new TreeNode("root", "directory", "/");
        
        String json = JSONTreeBuilder.toJSON(root, true);
        
        assertTrue(json.contains("\n"));
        assertTrue(json.contains("  ")); 
    }
    
    @Test
    void testToJSONDefaultPrettyPrint() {
        TreeNode root = new TreeNode("root", "directory", "/");
        
        String json = JSONTreeBuilder.toJSON(root);
        
        assertTrue(json.contains("\n"));
    }
    
    @Test
    void testToJSONPreservesStructure() {
        TreeNode root = new TreeNode("root", "directory", "/");
        TreeNode dir1 = new TreeNode("dir1", "directory", "/dir1");
        TreeNode file1 = new TreeNode("file1.txt", "file", "/dir1/file1.txt");
        
        dir1.addChild(file1);
        root.addChild(dir1);
        
        String json = JSONTreeBuilder.toJSON(root, false);
        JsonObject parsed = JsonParser.parseString(json).getAsJsonObject();
        
        assertEquals("root", parsed.get("name").getAsString());
        JsonArray children = parsed.getAsJsonArray("children");
        assertEquals(1, children.size());
        
        JsonObject child = children.get(0).getAsJsonObject();
        assertEquals("dir1", child.get("name").getAsString());
        assertEquals(1, child.getAsJsonArray("children").size());
    }
}

