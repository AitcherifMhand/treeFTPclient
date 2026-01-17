package commands;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import sr1.Client;

class ListCommandTest {
    
    @Test
    void testListCommandConstructorWithPath() {
        Client client = new Client("test", 21);
        ListCommand cmd = new ListCommand(client, "/home");
        
        assertNotNull(cmd);
    }
    
    @Test
    void testListCommandConstructorWithoutPath() {
        Client client = new Client("test", 21);
        ListCommand cmd = new ListCommand(client);
        
        assertNotNull(cmd);
    }
    
    @Test
    void testGetListingBeforeExecution() {
        Client client = new Client("test", 21);
        ListCommand cmd = new ListCommand(client);
        
        assertNotNull(cmd.getListing());
        assertTrue(cmd.getListing().isEmpty());
    }
}