package sr1.tree;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.google.gson.*;

class JSONTreeBuilderTest {
    
    private TreeNode rootNode;
    private TreeNode childDir;
    private TreeNode childFile;
    
    @BeforeEach
    void setUp() {
        rootNode = new TreeNode("root", NodeType.DIRECTORY, "/");
        childDir = new TreeNode("documents", NodeType.DIRECTORY, "/documents");
        childFile = new TreeNode("readme.txt", NodeType.FILE, "/readme.txt");
    }
    
    @Test
    void testToJSONCreatesValidJSON() {
        rootNode.addChild(childFile);
        
        String json = JSONTreeBuilder.toJSON(rootNode, false);
        
        assertNotNull(json);
        assertTrue(json.contains("\"name\":\"root\""));
        assertTrue(json.contains("\"type\":\"DIRECTORY\""));
        assertTrue(json.contains("\"name\":\"readme.txt\""));
    }
    
    @Test
    void testToJSONWithPrettyPrinting() {
        String json = JSONTreeBuilder.toJSON(rootNode, true);
        
        assertTrue(json.contains("\n"));
        assertTrue(json.contains("  ")); 
    }
    
    @Test
    void testToJSONWithoutPrettyPrinting() {
        String json = JSONTreeBuilder.toJSON(rootNode, false);
        
        assertNotNull(json);
        assertTrue(json.length() > 0);
    }
    
    @Test
    void testToJSONDefaultPrettyPrint() {
        String json = JSONTreeBuilder.toJSON(rootNode);
        
        assertTrue(json.contains("\n"));
    }
    
    @Test
    void testToJSONPreservesStructure() {
        TreeNode file1 = new TreeNode("file1.txt", NodeType.FILE, "/documents/file1.txt");
        
        childDir.addChild(file1);
        rootNode.addChild(childDir);
        
        String json = JSONTreeBuilder.toJSON(rootNode, false);
        JsonObject parsed = JsonParser.parseString(json).getAsJsonObject();
        
        assertEquals("root", parsed.get("name").getAsString());
        JsonArray children = parsed.getAsJsonArray("children");
        assertEquals(1, children.size());
        
        JsonObject child = children.get(0).getAsJsonObject();
        assertEquals("documents", child.get("name").getAsString());
        assertEquals(1, child.getAsJsonArray("children").size());
    }
    
    @Test
    void testToJSONWithEmptyChildren() {
        TreeNode emptyDir = new TreeNode("empty", NodeType.DIRECTORY, "/empty");
        
        String json = JSONTreeBuilder.toJSON(emptyDir, false);
        JsonObject parsed = JsonParser.parseString(json).getAsJsonObject();
        
        assertEquals("empty", parsed.get("name").getAsString());
        assertEquals("DIRECTORY", parsed.get("type").getAsString());
        assertEquals("/empty", parsed.get("path").getAsString());
        JsonArray children = parsed.getAsJsonArray("children");
        assertEquals(0, children.size());
    }
    
    @Test
    void testToJSONWithDeepNesting() {
        TreeNode level1 = new TreeNode("level1", NodeType.DIRECTORY, "/level1");
        TreeNode level2 = new TreeNode("level2", NodeType.DIRECTORY, "/level1/level2");
        TreeNode level3 = new TreeNode("level3", NodeType.DIRECTORY, "/level1/level2/level3");
        TreeNode deepFile = new TreeNode("deep.txt", NodeType.FILE, "/level1/level2/level3/deep.txt");
        
        level3.addChild(deepFile);
        level2.addChild(level3);
        level1.addChild(level2);
        rootNode.addChild(level1);
        
        String json = JSONTreeBuilder.toJSON(rootNode, true);
        
        assertNotNull(json);
        assertTrue(json.contains("level1"));
        assertTrue(json.contains("level2"));
        assertTrue(json.contains("level3"));
        assertTrue(json.contains("deep.txt"));
    }
    
    @Test
    void testToJSONWithMultipleSiblings() {
        TreeNode file1 = new TreeNode("file1.txt", NodeType.FILE, "/file1.txt");
        TreeNode file2 = new TreeNode("file2.txt", NodeType.FILE, "/file2.txt");
        TreeNode dir1 = new TreeNode("dir1", NodeType.DIRECTORY, "/dir1");
        
        rootNode.addChild(file1);
        rootNode.addChild(file2);
        rootNode.addChild(dir1);
        
        String json = JSONTreeBuilder.toJSON(rootNode, false);
        JsonObject parsed = JsonParser.parseString(json).getAsJsonObject();
        JsonArray children = parsed.getAsJsonArray("children");
        
        assertEquals(3, children.size());
    }
    
    @Test
    void testToJSONPreservesFileType() {
        String json = JSONTreeBuilder.toJSON(childFile, false);
        JsonObject parsed = JsonParser.parseString(json).getAsJsonObject();
        
        assertEquals("FILE", parsed.get("type").getAsString());
    }
    
    @Test
    void testToJSONPreservesDirectoryType() {
        String json = JSONTreeBuilder.toJSON(childDir, false);
        JsonObject parsed = JsonParser.parseString(json).getAsJsonObject();
        
        assertEquals("DIRECTORY", parsed.get("type").getAsString());
    }
    
    @Test
    void testToJSONPreservesPath() {
        String json = JSONTreeBuilder.toJSON(childFile, false);
        JsonObject parsed = JsonParser.parseString(json).getAsJsonObject();
        
        assertEquals("/readme.txt", parsed.get("path").getAsString());
    }
    
    @Test
    void testToJSONWithSpecialCharactersInName() {
        TreeNode specialNode = new TreeNode("file with spaces & special.txt", NodeType.FILE, "/special/file with spaces & special.txt");
        
        String json = JSONTreeBuilder.toJSON(specialNode, false);
        
        assertNotNull(json);
        assertTrue(json.contains("file with spaces"));
    }
}