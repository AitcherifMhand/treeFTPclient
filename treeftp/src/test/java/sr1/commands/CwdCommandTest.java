package sr1.commands;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import sr1.Client;
import java.io.IOException;

@ExtendWith(MockitoExtension.class)
class CwdCommandTest {
    
    @Mock
    private Client mockClient;
    
    @Test
    void testCwdCommandConstructor() {
        Client client = new Client("ftp.ubuntu.com", 21);
        CwdCommand cmd = new CwdCommand(client, "/home/user");
        
        assertNotNull(cmd);
    }
    
    @Test
    void testCwdCommandWithEmptyDirectory() {
        Client client = new Client("ftp.ubuntu.com", 21);
        CwdCommand cmd = new CwdCommand(client, "");
        
        assertNotNull(cmd);
    }
    
    @Test
    void testCwdCommandWithNullDirectory() {
        Client client = new Client("ftp.ubuntu.com", 21);
        CwdCommand cmd = new CwdCommand(client, null);
        
        assertNotNull(cmd);
    }
    
    @Test
    void testExecuteSuccess() throws IOException {
        CwdCommand command = new CwdCommand(mockClient, "/home/user");
        when(mockClient.readResponse()).thenReturn("250 Directory changed to /home/user");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("CWD /home/user");
        verify(mockClient).readResponse();
    }
    
    @Test
    void testExecuteFailure() throws IOException {
        CwdCommand command = new CwdCommand(mockClient, "/invalid/path");
        when(mockClient.readResponse()).thenReturn("550 Directory not found");
        
        boolean result = command.execute();
        
        assertFalse(result);
        verify(mockClient).sendCommand("CWD /invalid/path");
    }
    
    @Test
    void testExecuteWithRootDirectory() throws IOException {
        CwdCommand command = new CwdCommand(mockClient, "/");
        when(mockClient.readResponse()).thenReturn("250 CWD command successful");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("CWD /");
    }
    
    @Test
    void testExecuteWithRelativePath() throws IOException {
        CwdCommand command = new CwdCommand(mockClient, "../parent");
        when(mockClient.readResponse()).thenReturn("250 Directory changed");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("CWD ../parent");
    }
    
    @Test
    void testExecuteWithSpecialCharacters() throws IOException {
        CwdCommand command = new CwdCommand(mockClient, "/path with spaces/special@");
        when(mockClient.readResponse()).thenReturn("250 OK");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("CWD /path with spaces/special@");
    }
    
    @Test
    void testExecuteThrowsIOException() throws IOException {
        CwdCommand command = new CwdCommand(mockClient, "/test");
        doThrow(new IOException("Connection lost")).when(mockClient).sendCommand(anyString());
        
        assertThrows(IOException.class, () -> command.execute());
    }
    
    @Test
    void testExecuteReadResponseThrows() throws IOException {
        CwdCommand command = new CwdCommand(mockClient, "/test");
        when(mockClient.readResponse()).thenThrow(new IOException("Read timeout"));
        
        assertThrows(IOException.class, () -> command.execute());
    }
    
    @Test
    void testExecuteWithDifferentSuccessCodes() throws IOException {
        CwdCommand command = new CwdCommand(mockClient, "/test");
        
        when(mockClient.readResponse()).thenReturn("200 Command okay");
        assertTrue(command.execute());
        
        command = new CwdCommand(mockClient, "/test");
        when(mockClient.readResponse()).thenReturn("331 Need password");
        assertTrue(command.execute());
    }
}