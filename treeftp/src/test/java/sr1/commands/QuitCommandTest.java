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
class QuitCommandTest {
    
    @Mock
    private Client mockClient;
    
    private QuitCommand command;
    
    @BeforeEach
    void setUp() {
        command = new QuitCommand(mockClient);
    }
    
    @Test
    void testQuitCommandConstructor() {
        Client client = new Client("ftp.ubuntu.com", 21);
        QuitCommand cmd = new QuitCommand(client);
        
        assertNotNull(cmd);
    }
    
    @Test
    void testQuitCommandWithNullClient() {
        QuitCommand cmd = new QuitCommand(null);
        assertNotNull(cmd);
    }
    
    @Test
    void testExecuteSuccess() throws IOException {
        when(mockClient.readResponse()).thenReturn("221 Goodbye");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("QUIT");
        verify(mockClient).readResponse();
    }
    
    @Test
    void testExecuteFailure() throws IOException {
        when(mockClient.readResponse()).thenReturn("500 Command not recognized");
        
        boolean result = command.execute();
        
        assertFalse(result);
        verify(mockClient).sendCommand("QUIT");
        verify(mockClient).readResponse();
    }
    
    @Test
    void testExecuteThrowsIOException() throws IOException {
        doThrow(new IOException("Connection lost")).when(mockClient).sendCommand(anyString());
        
        assertThrows(IOException.class, () -> command.execute());
    }
    
    @Test
    void testExecuteWithDifferentSuccessCodes() throws IOException {
        when(mockClient.readResponse()).thenReturn("221 Service closing control connection");
        assertTrue(command.execute());
    
        command = new QuitCommand(mockClient);
        when(mockClient.readResponse()).thenReturn("200 Command okay");
        assertTrue(command.execute());
    }
    
    @Test
    void testExecuteReadResponseThrows() throws IOException {
        when(mockClient.readResponse()).thenThrow(new IOException("Read failed"));
        
        assertThrows(IOException.class, () -> command.execute());
        verify(mockClient).sendCommand("QUIT");
    }
    
    @Test
    void testExecuteWithCustomGoodbyeMessage() throws IOException {
        when(mockClient.readResponse()).thenReturn("221 Thank you for using our FTP server");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("QUIT");
    }
    
    @Test
    void testExecuteWithServerError() throws IOException {
        when(mockClient.readResponse()).thenReturn("421 Service not available");
        
        boolean result = command.execute();
        
        assertFalse(result);
        verify(mockClient).sendCommand("QUIT");
    }
}