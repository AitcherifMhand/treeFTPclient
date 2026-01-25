package sr1.tree;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class TreeNodeTest {
    
    private TreeNode node;
    
    @BeforeEach
    void setUp() {
        node = new TreeNode("test", NodeType.DIRECTORY, "/test");
    }
    
    @Test
    void testTreeNodeConstructor() {
        TreeNode node = new TreeNode("test", NodeType.DIRECTORY, "/test");
        
        assertEquals("test", node.getName());
        assertEquals(NodeType.DIRECTORY, node.getType());
        assertEquals("/test", node.getPath());
        assertNotNull(node.getChildren());
        assertTrue(node.getChildren().isEmpty());
    }
    
    @Test
    void testTreeNodeWithFileType() {
        TreeNode fileNode = new TreeNode("file.txt", NodeType.FILE, "/path/file.txt");
        
        assertEquals("file.txt", fileNode.getName());
        assertEquals(NodeType.FILE, fileNode.getType());
        assertEquals("/path/file.txt", fileNode.getPath());
    }
    
    @Test
    void testGetName() {
        assertEquals("test", node.getName());
    }
    
    @Test
    void testGetType() {
        assertEquals(NodeType.DIRECTORY, node.getType());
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
    void testAddChild() {
        TreeNode parent = new TreeNode("parent", NodeType.DIRECTORY, "/parent");
        TreeNode child = new TreeNode("child", NodeType.FILE, "/parent/child");
        
        parent.addChild(child);
        
        assertEquals(1, parent.getChildren().size());
        assertEquals(child, parent.getChildren().get(0));
    }
    
    @Test
    void testAddMultipleChildren() {
        TreeNode parent = new TreeNode("parent", NodeType.DIRECTORY, "/parent");
        TreeNode child1 = new TreeNode("child1", NodeType.FILE, "/parent/child1");
        TreeNode child2 = new TreeNode("child2", NodeType.DIRECTORY, "/parent/child2");
        
        parent.addChild(child1);
        parent.addChild(child2);
        
        assertEquals(2, parent.getChildren().size());
        assertTrue(parent.getChildren().contains(child1));
        assertTrue(parent.getChildren().contains(child2));
    }
    
    @Test
    void testAddChildMaintainsOrder() {
        TreeNode parent = new TreeNode("parent", NodeType.DIRECTORY, "/parent");
        TreeNode child1 = new TreeNode("first", NodeType.FILE, "/parent/first");
        TreeNode child2 = new TreeNode("second", NodeType.FILE, "/parent/second");
        TreeNode child3 = new TreeNode("third", NodeType.FILE, "/parent/third");
        
        parent.addChild(child1);
        parent.addChild(child2);
        parent.addChild(child3);
        
        assertEquals(child1, parent.getChildren().get(0));
        assertEquals(child2, parent.getChildren().get(1));
        assertEquals(child3, parent.getChildren().get(2));
    }
    
    @Test
    void testChildrenListIsModifiable() {
        TreeNode parent = new TreeNode("parent", NodeType.DIRECTORY, "/parent");
        TreeNode child = new TreeNode("child", NodeType.FILE, "/parent/child");
        
        parent.addChild(child);
        List<TreeNode> children = parent.getChildren();
        
        TreeNode anotherChild = new TreeNode("another", NodeType.FILE, "/parent/another");
        parent.addChild(anotherChild);
        
        assertEquals(2, children.size());
    }
    
    @Test
    void testTreeNodeWithEmptyName() {
        TreeNode emptyNameNode = new TreeNode("", NodeType.FILE, "/");
        assertEquals("", emptyNameNode.getName());
    }
    
    @Test
    void testTreeNodeWithNullValues() {
        TreeNode nullNode = new TreeNode(null, null, null);
        assertNull(nullNode.getName());
        assertNull(nullNode.getType());
        assertNull(nullNode.getPath());
    }
    
    @Test
    void testTreeNodeWithSpecialCharacters() {
        TreeNode specialNode = new TreeNode("file with spaces & symbols!@#.txt", 
                                           NodeType.FILE, 
                                           "/path/to/file with spaces & symbols!@#.txt");
        assertEquals("file with spaces & symbols!@#.txt", specialNode.getName());
    }
    
    @Test
    void testTreeNodeWithLongPath() {
        String longPath = "/very/long/path/with/many/nested/directories/and/subdirectories/file.txt";
        TreeNode longPathNode = new TreeNode("file.txt", NodeType.FILE, longPath);
        assertEquals(longPath, longPathNode.getPath());
    }
    
    @Test
    void testAddSameChildMultipleTimes() {
        TreeNode parent = new TreeNode("parent", NodeType.DIRECTORY, "/parent");
        TreeNode child = new TreeNode("child", NodeType.FILE, "/parent/child");
        
        parent.addChild(child);
        parent.addChild(child);
        
        assertEquals(2, parent.getChildren().size());
    }
    
    @Test
    void testNestedDirectoryStructure() {
        TreeNode root = new TreeNode("root", NodeType.DIRECTORY, "/");
        TreeNode dir1 = new TreeNode("dir1", NodeType.DIRECTORY, "/dir1");
        TreeNode dir2 = new TreeNode("dir2", NodeType.DIRECTORY, "/dir1/dir2");
        TreeNode file = new TreeNode("file.txt", NodeType.FILE, "/dir1/dir2/file.txt");
        
        dir2.addChild(file);
        dir1.addChild(dir2);
        root.addChild(dir1);
        
        assertEquals(1, root.getChildren().size());
        assertEquals(1, dir1.getChildren().size());
        assertEquals(1, dir2.getChildren().size());
        assertEquals(0, file.getChildren().size());
    }
}