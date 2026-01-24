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
class PwdCommandTest {
    
    @Mock
    private Client mockClient;
    
    @Test
    void testPwdCommandConstructor() {
        Client client = new Client("ftp.ubuntu.com", 21);
        PwdCommand cmd = new PwdCommand(client);
        
        assertNotNull(cmd);
    }
    
    @Test
    void testGetCurrentDirectoryBeforeExecution() {
        Client client = new Client("ftp.ubuntu.com", 21);
        PwdCommand cmd = new PwdCommand(client);
        
        assertNull(cmd.getCurrentDirectory());
    }
    
    @Test
    void testExecuteSuccess() throws IOException {
        PwdCommand command = new PwdCommand(mockClient);
        when(mockClient.readResponse()).thenReturn("257 \"/home/user\" is current directory");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("PWD");
        verify(mockClient).readResponse();
        assertEquals("/home/user", command.getCurrentDirectory());
    }
    
    @Test
    void testExecuteFailure() throws IOException {
        PwdCommand command = new PwdCommand(mockClient);
        when(mockClient.readResponse()).thenReturn("550 Command failed");
        
        boolean result = command.execute();
        
        assertFalse(result);
        verify(mockClient).sendCommand("PWD");
    }
    
    @Test
    void testExecuteWithRootDirectory() throws IOException {
        PwdCommand command = new PwdCommand(mockClient);
        when(mockClient.readResponse()).thenReturn("257 \"/\" is current directory");
        
        boolean result = command.execute();
        
        assertTrue(result);
        assertEquals("/", command.getCurrentDirectory());
    }
    
    @Test
    void testExecuteWithComplexPath() throws IOException {
        PwdCommand command = new PwdCommand(mockClient);
        when(mockClient.readResponse()).thenReturn("257 \"/home/user/documents/work\" created");
        
        boolean result = command.execute();
        
        assertTrue(result);
        assertEquals("/home/user/documents/work", command.getCurrentDirectory());
    }
    
    @Test
    void testExecuteWithNoQuotes() throws IOException {
        PwdCommand command = new PwdCommand(mockClient);
        when(mockClient.readResponse()).thenReturn("257 No quotes in response");
        
        boolean result = command.execute();
        
        assertTrue(result);
        assertNull(command.getCurrentDirectory());
    }
    
    @Test
    void testExecuteWithSingleQuote() throws IOException {
        PwdCommand command = new PwdCommand(mockClient);
        when(mockClient.readResponse()).thenReturn("257 \"Only one quote");
        
        boolean result = command.execute();
        
        assertTrue(result);
        assertNull(command.getCurrentDirectory());
    }
    
    @Test
    void testExecuteWithEmptyPath() throws IOException {
        PwdCommand command = new PwdCommand(mockClient);
        when(mockClient.readResponse()).thenReturn("257 \"\"");
        
        boolean result = command.execute();
        
        assertTrue(result);
        assertEquals("", command.getCurrentDirectory());
    }
    
    @Test
    void testExecuteWithPathContainingSpaces() throws IOException {
        PwdCommand command = new PwdCommand(mockClient);
        when(mockClient.readResponse()).thenReturn("257 \"/path with spaces/folder\"");
        
        boolean result = command.execute();
        
        assertTrue(result);
        assertEquals("/path with spaces/folder", command.getCurrentDirectory());
    }
    
    @Test
    void testExecuteWithPathContainingSpecialChars() throws IOException {
        PwdCommand command = new PwdCommand(mockClient);
        when(mockClient.readResponse()).thenReturn("257 \"/path/with/@/special\" is the current directory");
        
        boolean result = command.execute();
        
        assertTrue(result);
        assertEquals("/path/with/@/special", command.getCurrentDirectory());
    }
    
    @Test
    void testExecuteThrowsIOException() throws IOException {
        PwdCommand command = new PwdCommand(mockClient);
        doThrow(new IOException("Connection lost")).when(mockClient).sendCommand(anyString());
        
        assertThrows(IOException.class, () -> command.execute());
    }
    
    @Test
    void testExecuteReadResponseThrows() throws IOException {
        PwdCommand command = new PwdCommand(mockClient);
        when(mockClient.readResponse()).thenThrow(new IOException("Read timeout"));
        
        assertThrows(IOException.class, () -> command.execute());
    }
    
    @Test
    void testMultipleExecutionsOverwriteDirectory() throws IOException {
        PwdCommand command = new PwdCommand(mockClient);
        
        when(mockClient.readResponse()).thenReturn("257 \"/first\" is current directory");
        command.execute();
        assertEquals("/first", command.getCurrentDirectory());
        
        when(mockClient.readResponse()).thenReturn("257 \"/second\" is current directory");
        command.execute();
        assertEquals("/second", command.getCurrentDirectory());
    }
    
    @Test
    void testExecuteWithQuotesInPath() throws IOException {
        PwdCommand command = new PwdCommand(mockClient);
        when(mockClient.readResponse()).thenReturn("257 \"/path/to/folder\"");
        
        boolean result = command.execute();
        
        assertTrue(result);
        assertEquals("/path/to/folder", command.getCurrentDirectory());
    }
}