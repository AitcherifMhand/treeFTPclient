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
class CdupCommandTest {
    
    @Mock
    private Client mockClient;
    
    private CdupCommand command;
    
    @BeforeEach
    void setUp() {
        command = new CdupCommand(mockClient);
    }
    
    @Test
    void testCdupCommandConstructor() {
        Client client = new Client("ftp.ubuntu.com", 21);
        CdupCommand cmd = new CdupCommand(client);
        
        assertNotNull(cmd);
    }
    
    @Test
    void testCdupCommandWithNullClient() {
        CdupCommand cmd = new CdupCommand(null);
        assertNotNull(cmd);
    }
    
    @Test
    void testExecuteSuccess() throws IOException {
        when(mockClient.readResponse()).thenReturn("200 Directory changed to parent");
        
        boolean result = command.execute();
        
        assertTrue(result);
        verify(mockClient).sendCommand("CDUP");
        verify(mockClient).readResponse();
    }
    
    @Test
    void testExecuteFailure() throws IOException {
        when(mockClient.readResponse()).thenReturn("550 Failed to change directory");
        
        boolean result = command.execute();
        
        assertFalse(result);
        verify(mockClient).sendCommand("CDUP");
        verify(mockClient).readResponse();
    }
    
    @Test
    void testExecuteThrowsIOException() throws IOException {
        doThrow(new IOException("Connection lost")).when(mockClient).sendCommand(anyString());
        
        assertThrows(IOException.class, () -> command.execute());
    }
    
    @Test
    void testExecuteWithDifferentSuccessCodes() throws IOException {
        when(mockClient.readResponse()).thenReturn("250 CDUP command successful");
        assertTrue(command.execute());
    
        command = new CdupCommand(mockClient);
        when(mockClient.readResponse()).thenReturn("200 Changed to parent directory");
        assertTrue(command.execute());
    }
    
    @Test
    void testExecuteReadResponseThrows() throws IOException {
        when(mockClient.readResponse()).thenThrow(new IOException("Read failed"));
        
        assertThrows(IOException.class, () -> command.execute());
        verify(mockClient).sendCommand("CDUP");
    }
}