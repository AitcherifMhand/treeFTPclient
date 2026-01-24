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
class UserCommandTest {
    
    @Mock
    private Client mockClient;
    
    @Test
    void testUserCommandConstructor() {
        Client client = new Client("ftp.ubuntu.com", 21);
        UserCommand cmd = new UserCommand(client, "testuser");
        
        assertNotNull(cmd);
    }
    
    @Test
    void testUserCommandWithEmptyUsername() {
        Client client = new Client("ftp.ubuntu.com", 21);
        UserCommand cmd = new UserCommand(client, "");
        
        assertNotNull(cmd);
    }
    
    @Test
    void testUserCommandWithNullUsername() {
        Client client = new Client("ftp.ubuntu.com", 21);
        UserCommand cmd = new UserCommand(client, null);
        
        assertNotNull(cmd);
    }
    
    @Test
    void testExecuteSuccess() throws IOException {
        UserCommand command = new UserCommand(mockClient, "john");
        when(mockClient.readResponse()).thenReturn("230 User logged in");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("USER john");
        verify(mockClient).readResponse();
    }
    
    @Test
    void testExecuteNeedPassword() throws IOException {
        UserCommand command = new UserCommand(mockClient, "john");
        when(mockClient.readResponse()).thenReturn("331 Password required for john");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("USER john");
    }
    
    @Test
    void testExecuteFailure() throws IOException {
        UserCommand command = new UserCommand(mockClient, "invaliduser");
        when(mockClient.readResponse()).thenReturn("530 Not logged in");
        
        boolean result = command.execute();
        
        assertFalse(result);
        verify(mockClient).sendCommand("USER invaliduser");
    }
    
    @Test
    void testExecuteWithAnonymousUser() throws IOException {
        UserCommand command = new UserCommand(mockClient, "anonymous");
        when(mockClient.readResponse()).thenReturn("331 Guest login ok");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("USER anonymous");
    }
    
    @Test
    void testExecuteWithEmptyUsername() throws IOException {
        UserCommand command = new UserCommand(mockClient, "");
        when(mockClient.readResponse()).thenReturn("230 Login successful");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("USER ");
    }
    
    @Test
    void testExecuteWithSpecialCharacters() throws IOException {
        UserCommand command = new UserCommand(mockClient, "user@domain.com");
        when(mockClient.readResponse()).thenReturn("331 Password required");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("USER user@domain.com");
    }
    
    @Test
    void testExecuteWithSpacesInUsername() throws IOException {
        UserCommand command = new UserCommand(mockClient, "user name");
        when(mockClient.readResponse()).thenReturn("331 Password required for user name");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("USER user name");
    }
    
    @Test
    void testExecuteThrowsIOException() throws IOException {
        UserCommand command = new UserCommand(mockClient, "user");
        doThrow(new IOException("Connection lost")).when(mockClient).sendCommand(anyString());
        
        assertThrows(IOException.class, () -> command.execute());
    }
    
    @Test
    void testExecuteReadResponseThrows() throws IOException {
        UserCommand command = new UserCommand(mockClient, "user");
        when(mockClient.readResponse()).thenThrow(new IOException("Read timeout"));
        
        assertThrows(IOException.class, () -> command.execute());
    }
    
    @Test
    void testExecuteWithDifferentSuccessCodes() throws IOException {
        UserCommand command = new UserCommand(mockClient, "user");
        
        when(mockClient.readResponse()).thenReturn("200 Command okay");
        assertTrue(command.execute());
        
        command = new UserCommand(mockClient, "user");
        when(mockClient.readResponse()).thenReturn("331 User name okay, need password");
        assertTrue(command.execute());
        
        command = new UserCommand(mockClient, "user");
        when(mockClient.readResponse()).thenReturn("332 Need account for login");
        assertTrue(command.execute());
    }
    
    @Test
    void testExecuteWithLongUsername() throws IOException {
        String longUsername = "a".repeat(1000);
        UserCommand command = new UserCommand(mockClient, longUsername);
        when(mockClient.readResponse()).thenReturn("331 Password required");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("USER " + longUsername);
    }
    
    @Test
    void testExecuteWithServerBusy() throws IOException {
        UserCommand command = new UserCommand(mockClient, "user");
        when(mockClient.readResponse()).thenReturn("421 Service not available");
        
        boolean result = command.execute();
        
        assertFalse(result);
        verify(mockClient).sendCommand("USER user");
    }
}