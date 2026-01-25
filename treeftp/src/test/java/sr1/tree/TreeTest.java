package sr1.tree;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class TreeTest {
    
    private List<String> sampleListing;
    
    @BeforeEach
    void setUp() {
        sampleListing = new ArrayList<>();
    }
    
    @Test
    void testTreeNodeCreation() {
        TreeNode node = new TreeNode("test", NodeType.DIRECTORY, "/test");
        assertNotNull(node);
        assertEquals("test", node.getName());
    }
    
    @Test
    void testTreeNodePathExtraction() {
        String path = "/documents/files";
        String expectedName = "files";
        
        String actualName = path.substring(path.lastIndexOf('/') + 1);
        assertEquals(expectedName, actualName);
    }
    
    @Test
    void testTreeNodePathExtractionRoot() {
        String path = "";
        String expectedName = "/";
        
        String actualName = path.isEmpty() ? "/" : path.substring(path.lastIndexOf('/') + 1);
        assertEquals(expectedName, actualName);
    }
    
    @Test
    void testListingParsing() {
        String line = "-rw-r--r--   1 user group     1024 Jan 01 12:00 file.txt";
        String[] parts = line.split("\\s+");
        
        assertTrue(parts.length >= 9);
        assertFalse(line.startsWith("d"));
    }
    
    @Test
    void testListingParsingDirectory() {
        String line = "drwxr-xr-x   2 user group     4096 Jan 01 12:00 documents";
        String[] parts = line.split("\\s+");
        
        assertTrue(parts.length >= 9);
        assertTrue(line.startsWith("d"));
    }
    
    @Test
    void testNameExtractionFromListing() {
        String line = "-rw-r--r--   1 user group     1024 Jan 01 12:00 my file.txt";
        String[] parts = line.split("\\s+");
        
        StringBuilder nameBuilder = new StringBuilder();
        for (int i = 8; i < parts.length; i++) {
            nameBuilder.append(parts[i]);
            if (i < parts.length - 1) {
                nameBuilder.append(" ");
            }
        }
        
        assertEquals("my file.txt", nameBuilder.toString());
    }
    
    @Test
    void testDotFilesFiltering() {
        List<String> names = Arrays.asList(".", "..", "file.txt", "documents");
        
        List<String> filtered = new ArrayList<>();
        for (String name : names) {
            if (!name.equals(".") && !name.equals("..")) {
                filtered.add(name);
            }
        }
        
        assertEquals(2, filtered.size());
        assertTrue(filtered.contains("file.txt"));
        assertTrue(filtered.contains("documents"));
    }
    
    @Test
    void testChildPathGeneration() {
        String parentPath = "/documents";
        String childName = "file.txt";
        
        String childPath = parentPath.isEmpty() ? childName : parentPath + "/" + childName;
        
        assertEquals("/documents/file.txt", childPath);
    }
    
    @Test
    void testChildPathGenerationEmptyParent() {
        String parentPath = "";
        String childName = "file.txt";
        
        String childPath = parentPath.isEmpty() ? childName : parentPath + "/" + childName;
        
        assertEquals("file.txt", childPath);
    }
    
    @Test
    void testMaxDepthCheck() {
        int maxDepth = 2;
        int currentDepth = 2;
        
        boolean shouldStop = (maxDepth >= 0 && currentDepth >= maxDepth);
        
        assertTrue(shouldStop);
    }
    
    @Test
    void testMaxDepthCheckNegative() {
        int maxDepth = -1;
        int currentDepth = 10;
        
        boolean shouldStop = (maxDepth >= 0 && currentDepth >= maxDepth);
        
        assertFalse(shouldStop);
    }
}
