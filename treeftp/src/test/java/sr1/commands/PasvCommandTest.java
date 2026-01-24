package sr1.commands;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import sr1.Client;
import java.io.IOException;
import java.net.Socket;

@ExtendWith(MockitoExtension.class)
class PasvCommandTest {
    
    @Mock
    private Client mockClient;
    
    @Test
    void testPasvCommandConstructor() {
        Client client = new Client("ftp.ubuntu.com", 21);
        PasvCommand cmd = new PasvCommand(client);
        
        assertNotNull(cmd);
    }
    
    @Test
    void testGetDataSocketBeforeExecution() {
        Client client = new Client("ftp.ubuntu.com", 21);
        PasvCommand cmd = new PasvCommand(client);
        
        assertNull(cmd.getDataSocket());
    }
    
    @Test
    void testExecuteFailureWithErrorResponse() throws IOException {
        PasvCommand command = new PasvCommand(mockClient);
        when(mockClient.readResponse()).thenReturn("500 Command not understood");
        
        boolean result = command.execute();
        
        assertFalse(result);
        verify(mockClient).sendCommand("PASV");
        assertNull(command.getDataSocket());
    }
    
    @Test
    void testExecuteThrowsIOException() throws IOException {
        PasvCommand command = new PasvCommand(mockClient);
        doThrow(new IOException("Connection lost")).when(mockClient).sendCommand(anyString());
        
        assertThrows(IOException.class, () -> command.execute());
    }
    
    @Test
    void testExecuteReadResponseThrows() throws IOException {
        PasvCommand command = new PasvCommand(mockClient);
        when(mockClient.readResponse()).thenThrow(new IOException("Read failed"));
        
        assertThrows(IOException.class, () -> command.execute());
    }
    
    @Test
    void testExecuteWithInvalidResponseFormat() throws IOException {
        PasvCommand command = new PasvCommand(mockClient);
        when(mockClient.readResponse()).thenReturn("227 Invalid format");
        
        assertThrows(Exception.class, () -> command.execute());
    }
    
    @Test
    void testExecuteWithResponseEndingWithPeriod() throws IOException {
        PasvCommand command = new PasvCommand(mockClient);
        when(mockClient.getHost()).thenReturn("invalid.host.test");
        when(mockClient.readResponse()).thenReturn("227 Entering Passive Mode (127,0,0,1,195,149).");
        
        boolean result = command.execute();
        
        assertFalse(result);
        verify(mockClient).sendCommand("PASV");
    }
    
    @Test
    void testMultiplePasvCommandsIndependent() {
        Client client = new Client("ftp.ubuntu.com", 21);
        PasvCommand cmd1 = new PasvCommand(client);
        PasvCommand cmd2 = new PasvCommand(client);
        
        assertNotSame(cmd1, cmd2);
        assertNull(cmd1.getDataSocket());
        assertNull(cmd2.getDataSocket());
    }
}