package sr1.commands;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import sr1.Client;
import java.io.*;
import java.net.Socket;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ListCommandTest {
    
    @Mock
    private Client mockClient;
    
    @Mock
    private Socket mockDataSocket;
    
    @Test
    void testListCommandConstructorWithPath() {
        Client client = new Client("ftp.ubuntu.com", 21);
        ListCommand cmd = new ListCommand(client, "/home");
        
        assertNotNull(cmd);
    }
    
    @Test
    void testListCommandConstructorWithoutPath() {
        Client client = new Client("ftp.ubuntu.com", 21);
        ListCommand cmd = new ListCommand(client);
        
        assertNotNull(cmd);
    }
    
    @Test
    void testListCommandWithEmptyPath() {
        Client client = new Client("ftp.ubuntu.com", 21);
        ListCommand cmd = new ListCommand(client, "");
        
        assertNotNull(cmd);
    }
    
    @Test
    void testListCommandWithNullPath() {
        Client client = new Client("ftp.ubuntu.com", 21);
        ListCommand cmd = new ListCommand(client, null);
        
        assertNotNull(cmd);
    }
    
    @Test
    void testGetListingBeforeExecution() {
        Client client = new Client("ftp.ubuntu.com", 21);
        ListCommand cmd = new ListCommand(client);
        
        assertNotNull(cmd.getListing());
        assertTrue(cmd.getListing().isEmpty());
    }
    
    @Test
    void testGetListingReturnsModifiableList() {
        Client client = new Client("ftp.ubuntu.com", 21);
        ListCommand cmd = new ListCommand(client);
        
        List<String> listing = cmd.getListing();
        assertNotNull(listing);
        
        assertDoesNotThrow(() -> listing.clear());
    }
    
    @Test
    void testListCommandWithLongPath() {
        Client client = new Client("ftp.ubuntu.com", 21);
        String longPath = "/long/path/with/many/directories/and/subdirectories";
        ListCommand cmd = new ListCommand(client, longPath);
        
        assertNotNull(cmd);
    }
    
    @Test
    void testListCommandWithSpecialCharacters() {
        Client client = new Client("ftp.ubuntu.com", 21);
        ListCommand cmd = new ListCommand(client, "/path with spaces/special@");
        
        assertNotNull(cmd);
    }
    
    @Test
    void testMultipleListCommandsIndependent() {
        Client client = new Client("ftp.ubuntu.com", 21);
        ListCommand cmd1 = new ListCommand(client, "/path1");
        ListCommand cmd2 = new ListCommand(client, "/path2");
        
        assertNotSame(cmd1.getListing(), cmd2.getListing());
    }
}