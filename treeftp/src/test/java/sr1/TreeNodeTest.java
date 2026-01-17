package sr1;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class TreeNodeTest {
    
    @Test
    void testTreeNodeConstructor() {
        TreeNode node = new TreeNode("test", "directory", "/test");
        
        assertEquals("test", node.getName());
        assertEquals("directory", node.getType());
        assertEquals("/test", node.getPath());
        assertNotNull(node.getChildren());
        assertTrue(node.getChildren().isEmpty());
    }
    
    @Test
    void testIsDirectoryForDirectory() {
        TreeNode node = new TreeNode("folder", "directory", "/folder");
        assertTrue(node.isDirectory());
    }
    
    @Test
    void testIsDirectoryForFile() {
        TreeNode node = new TreeNode("file.txt", "file", "/file.txt");
        assertFalse(node.isDirectory());
    }
    
    @Test
    void testAddChild() {
        TreeNode parent = new TreeNode("parent", "directory", "/parent");
        TreeNode child = new TreeNode("child", "file", "/parent/child");
        
        parent.addChild(child);
        
        assertEquals(1, parent.getChildren().size());
        assertEquals(child, parent.getChildren().get(0));
    }
    
    @Test
    void testAddMultipleChildren() {
        TreeNode parent = new TreeNode("parent", "directory", "/parent");
        TreeNode child1 = new TreeNode("child1", "file", "/parent/child1");
        TreeNode child2 = new TreeNode("child2", "directory", "/parent/child2");
        
        parent.addChild(child1);
        parent.addChild(child2);
        
        assertEquals(2, parent.getChildren().size());
    }
}

