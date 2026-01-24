package sr1.tree;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class TreeNodeTest {
    
    private TreeNode node;
    
    @BeforeEach
    void setUp() {
        node = new TreeNode("test", "directory", "/test");
    }
    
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
    void testTreeNodeWithFileType() {
        TreeNode fileNode = new TreeNode("file.txt", "file", "/path/file.txt");
        
        assertEquals("file.txt", fileNode.getName());
        assertEquals("file", fileNode.getType());
        assertEquals("/path/file.txt", fileNode.getPath());
    }
    
    @Test
    void testGetName() {
        assertEquals("test", node.getName());
    }
    
    @Test
    void testGetType() {
        assertEquals("directory", node.getType());
    }
    
    @Test
    void testGetPath() {
        assertEquals("/test", node.getPath());
    }
    
    @Test
    void testGetChildren() {
        List<TreeNode> children = node.getChildren();
        assertNotNull(children);
        assertTrue(children.isEmpty());
    }
    
    @Test
    void testIsDirectoryForDirectory() {
        TreeNode dirNode = new TreeNode("folder", "directory", "/folder");
        assertTrue(dirNode.isDirectory());
    }
    
    @Test
    void testIsDirectoryForFile() {
        TreeNode fileNode = new TreeNode("file.txt", "file", "/file.txt");
        assertFalse(fileNode.isDirectory());
    }
    
    @Test
    void testIsDirectoryWithInvalidType() {
        TreeNode invalidNode = new TreeNode("invalid", "other", "/invalid");
        assertFalse(invalidNode.isDirectory());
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
        assertTrue(parent.getChildren().contains(child1));
        assertTrue(parent.getChildren().contains(child2));
    }
    
    @Test
    void testAddChildMaintainsOrder() {
        TreeNode parent = new TreeNode("parent", "directory", "/parent");
        TreeNode child1 = new TreeNode("first", "file", "/parent/first");
        TreeNode child2 = new TreeNode("second", "file", "/parent/second");
        TreeNode child3 = new TreeNode("third", "file", "/parent/third");
        
        parent.addChild(child1);
        parent.addChild(child2);
        parent.addChild(child3);
        
        assertEquals(child1, parent.getChildren().get(0));
        assertEquals(child2, parent.getChildren().get(1));
        assertEquals(child3, parent.getChildren().get(2));
    }
    
    @Test
    void testChildrenListIsModifiable() {
        TreeNode parent = new TreeNode("parent", "directory", "/parent");
        TreeNode child = new TreeNode("child", "file", "/parent/child");
        
        parent.addChild(child);
        List<TreeNode> children = parent.getChildren();
        
        TreeNode anotherChild = new TreeNode("another", "file", "/parent/another");
        parent.addChild(anotherChild);
        
        assertEquals(2, children.size());
    }
    
    @Test
    void testTreeNodeWithEmptyName() {
        TreeNode emptyNameNode = new TreeNode("", "file", "/");
        assertEquals("", emptyNameNode.getName());
    }
    
    @Test
    void testTreeNodeWithNullValues() {
        TreeNode nullNode = new TreeNode(null, null, null);
        assertNull(nullNode.getName());
        assertNull(nullNode.getType());
        assertNull(nullNode.getPath());
        assertFalse(nullNode.isDirectory()); 
    }
    
    @Test
    void testTreeNodeWithSpecialCharacters() {
        TreeNode specialNode = new TreeNode("file with spaces & symbols!@#.txt", 
                                           "file", 
                                           "/path/to/file with spaces & symbols!@#.txt");
        assertEquals("file with spaces & symbols!@#.txt", specialNode.getName());
    }
    
    @Test
    void testTreeNodeWithLongPath() {
        String longPath = "/very/long/path/with/many/nested/directories/and/subdirectories/file.txt";
        TreeNode longPathNode = new TreeNode("file.txt", "file", longPath);
        assertEquals(longPath, longPathNode.getPath());
    }
    
    @Test
    void testAddSameChildMultipleTimes() {
        TreeNode parent = new TreeNode("parent", "directory", "/parent");
        TreeNode child = new TreeNode("child", "file", "/parent/child");
        
        parent.addChild(child);
        parent.addChild(child);
        
        assertEquals(2, parent.getChildren().size());
    }
    
    @Test
    void testNestedDirectoryStructure() {
        TreeNode root = new TreeNode("root", "directory", "/");
        TreeNode dir1 = new TreeNode("dir1", "directory", "/dir1");
        TreeNode dir2 = new TreeNode("dir2", "directory", "/dir1/dir2");
        TreeNode file = new TreeNode("file.txt", "file", "/dir1/dir2/file.txt");
        
        dir2.addChild(file);
        dir1.addChild(dir2);
        root.addChild(dir1);
        
        assertEquals(1, root.getChildren().size());
        assertEquals(1, dir1.getChildren().size());
        assertEquals(1, dir2.getChildren().size());
        assertEquals(0, file.getChildren().size());
    }
}