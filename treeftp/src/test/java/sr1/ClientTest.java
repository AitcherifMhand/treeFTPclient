package sr1;

import org.junit.jupiter.api.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.net.Socket;

class ClientTest {
    
    @Test
    void testClientConstructor() {
        Client client = new Client("ftp.example.com", 21);
        assertEquals("ftp.example.com", client.getHost());
    }
    
    @Test
    void testIsConnectedWhenNotConnected() {
        Client client = new Client("ftp.example.com", 21);
        assertFalse(client.isConnected());
    }
    
    @Test
    void testConnectionFailureAfterMaxRetries() {
        Client client = new Client("invalid.host.nowhere", 9999);
        
        assertThrows(ConnectionException.class, () -> {
            client.connect();
        });
    }
    
    @Test
    void testSendCommandWhenNotConnected() {
        Client client = new Client("ftp.example.com", 21);
        
        assertThrows(IOException.class, () -> {
            client.sendCommand("USER test");
        });
    }
}

