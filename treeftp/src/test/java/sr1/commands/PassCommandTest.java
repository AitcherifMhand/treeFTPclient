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
class PassCommandTest {
    
    @Mock
    private Client mockClient;
    
    @Test
    void testPassCommandConstructor() {
        Client client = new Client("ftp.ubuntu.com", 21);
        PassCommand cmd = new PassCommand(client, "password123");
        
        assertNotNull(cmd);
    }
    
    @Test
    void testPassCommandWithEmptyPassword() {
        Client client = new Client("ftp.ubuntu.com", 21);
        PassCommand cmd = new PassCommand(client, "");
        
        assertNotNull(cmd);
    }
    
    @Test
    void testPassCommandWithNullPassword() {
        Client client = new Client("ftp.ubuntu.com", 21);
        PassCommand cmd = new PassCommand(client, null);
        
        assertNotNull(cmd);
    }
    
    @Test
    void testExecuteSuccess() throws IOException {
        PassCommand command = new PassCommand(mockClient, "mypassword");
        when(mockClient.readResponse()).thenReturn("230 User logged in");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("PASS mypassword");
        verify(mockClient).readResponse();
    }
    
    @Test
    void testExecuteFailure() throws IOException {
        PassCommand command = new PassCommand(mockClient, "wrongpassword");
        when(mockClient.readResponse()).thenReturn("530 Login incorrect");
        
        boolean result = command.execute();
        
        assertFalse(result);
        verify(mockClient).sendCommand("PASS wrongpassword");
    }
    
    @Test
    void testExecuteWithEmptyPassword() throws IOException {
        PassCommand command = new PassCommand(mockClient, "");
        when(mockClient.readResponse()).thenReturn("230 Login successful");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("PASS ");
    }
    
    @Test
    void testExecuteWithSpecialCharacters() throws IOException {
        PassCommand command = new PassCommand(mockClient, "p@ssw0rd!");
        when(mockClient.readResponse()).thenReturn("230 Logged in");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("PASS p@ssw0rd!");
    }
    
    @Test
    void testExecuteWithSpacesInPassword() throws IOException {
        PassCommand command = new PassCommand(mockClient, "my password 123");
        when(mockClient.readResponse()).thenReturn("230 OK");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("PASS my password 123");
    }
    
    @Test
    void testExecuteThrowsIOException() throws IOException {
        PassCommand command = new PassCommand(mockClient, "password");
        doThrow(new IOException("Connection lost")).when(mockClient).sendCommand(anyString());
        
        assertThrows(IOException.class, () -> command.execute());
    }
    
    @Test
    void testExecuteReadResponseThrows() throws IOException {
        PassCommand command = new PassCommand(mockClient, "password");
        when(mockClient.readResponse()).thenThrow(new IOException("Read timeout"));
        
        assertThrows(IOException.class, () -> command.execute());
    }
    
    @Test
    void testExecuteWithDifferentSuccessCodes() throws IOException {
        PassCommand command = new PassCommand(mockClient, "pass");
        
        when(mockClient.readResponse()).thenReturn("202 Command not implemented");
        assertTrue(command.execute());
        
        command = new PassCommand(mockClient, "pass");
        when(mockClient.readResponse()).thenReturn("331 Need account for login");
        assertTrue(command.execute());
    }
    
    @Test
    void testExecuteWithLongPassword() throws IOException {
        String longPassword = "a".repeat(1000);
        PassCommand command = new PassCommand(mockClient, longPassword);
        when(mockClient.readResponse()).thenReturn("230 Login successful");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("PASS " + longPassword);
    }
}