package sr1;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import sr1.commands.*;
import sr1.exception.*;
import sr1.tree.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.io.*;
import java.net.Socket;
import java.net.SocketException;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class ClientTest {
    
    @Mock
    private Socket mockSocket;
    
    @Mock
    private BufferedReader mockReader;
    
    @Mock
    private PrintWriter mockWriter;
    
    private Client client;
    
    @BeforeEach
    void setUp() {
        client = new Client("ftp.ubuntu.com", 21);
    }
    
    @Test
    void testClientConstructor() {
        Client client = new Client("ftp.ubuntu.com", 21);
        assertEquals("ftp.ubuntu.com", client.getHost());
    }
    
    @Test
    void testGetHost() {
        assertEquals("ftp.ubuntu.com", client.getHost());
    }
    
    @Test
    void testIsConnectedWhenNotConnected() {
        assertFalse(client.isConnected());
    }
    
    @Test
    void testConnectionFailureAfterMaxRetries() {
        Client clientWithInvalidHost = new Client("invalid.host.nowhere", 9999);
        
        ConnectionException exception = assertThrows(ConnectionException.class, () -> {
            clientWithInvalidHost.connect();
        });
        
        assertTrue(exception.getMessage().contains("Failed to connect after"));
    }
    
    @Test
    void testSendCommandWhenNotConnected() {
        IOException exception = assertThrows(IOException.class, () -> {
            client.sendCommand("USER test");
        });
        
        assertEquals("Not connected to server", exception.getMessage());
    }
    
    @Test
    void testReadResponse() throws Exception {
        ByteArrayInputStream inputStream = new ByteArrayInputStream("220 Welcome\r\n".getBytes());
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        
        java.lang.reflect.Field readerField = Client.class.getDeclaredField("reader");
        readerField.setAccessible(true);
        readerField.set(client, reader);
        
        String response = client.readResponse();
        assertEquals("220 Welcome", response);
    }
    
    @Test
    void testReadResponseConnectionClosed() throws Exception {
        BufferedReader reader = mock(BufferedReader.class);
        when(reader.readLine()).thenReturn(null);
        
        java.lang.reflect.Field readerField = Client.class.getDeclaredField("reader");
        readerField.setAccessible(true);
        readerField.set(client, reader);
        
        IOException exception = assertThrows(IOException.class, () -> {
            client.readResponse();
        });
        
        assertEquals("Connection closed by server", exception.getMessage());
    }
    
    @Test
    void testReadResponseSocketException() throws Exception {
        BufferedReader reader = mock(BufferedReader.class);
        when(reader.readLine()).thenThrow(new SocketException("Connection reset"));
        
        java.lang.reflect.Field readerField = Client.class.getDeclaredField("reader");
        readerField.setAccessible(true);
        readerField.set(client, reader);
        
        IOException exception = assertThrows(IOException.class, () -> {
            client.readResponse();
        });
        
        assertTrue(exception.getMessage().contains("Connection lost"));
    }
    
    @Test
    void testDisconnectWhenNotConnected() {
        assertDoesNotThrow(() -> client.disconnect());
    }
    
    @Test
    void testDisconnectWithActiveConnection() throws Exception {
        Socket socket = mock(Socket.class);
        BufferedReader reader = mock(BufferedReader.class);
        PrintWriter writer = mock(PrintWriter.class);
        
        when(socket.isClosed()).thenReturn(false);
        when(socket.isConnected()).thenReturn(true);
        
        java.lang.reflect.Field socketField = Client.class.getDeclaredField("controlSocket");
        socketField.setAccessible(true);
        socketField.set(client, socket);
        
        java.lang.reflect.Field readerField = Client.class.getDeclaredField("reader");
        readerField.setAccessible(true);
        readerField.set(client, reader);
        
        java.lang.reflect.Field writerField = Client.class.getDeclaredField("writer");
        writerField.setAccessible(true);
        writerField.set(client, writer);
        
        client.disconnect();
    
    }
}