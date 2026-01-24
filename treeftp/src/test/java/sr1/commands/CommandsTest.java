package sr1.commands;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import sr1.Client;
import java.io.IOException;

@ExtendWith(MockitoExtension.class)
class CommandsTest {
    
    static class TestCommand extends Commands {
        private boolean executeResult;
        private boolean shouldThrowException;
        
        public TestCommand(Client client, boolean executeResult) {
            super(client);
            this.executeResult = executeResult;
            this.shouldThrowException = false;
        }
        
        public TestCommand(Client client, boolean executeResult, boolean shouldThrowException) {
            super(client);
            this.executeResult = executeResult;
            this.shouldThrowException = shouldThrowException;
        }
        
        @Override
        public boolean execute() throws IOException {
            if (shouldThrowException) {
                throw new IOException("Test exception");
            }
            return executeResult;
        }
        
        public int testGetResponseCode(String response) {
            return getResponseCode(response);
        }
        
        public boolean testIsSuccessResponse(String response) {
            return isSuccessResponse(response);
        }
    }
    
    private Client client;
    private TestCommand command;
    
    @BeforeEach
    void setUp() {
        client = new Client("ftp.ubuntu.com", 21);
        command = new TestCommand(client, true);
    }
    
    @Test
    void testCommandConstructor() {
        assertNotNull(command);
        assertNotNull(command.client);
    }
    
    @Test
    void testExecuteReturnsTrue() throws IOException {
        TestCommand cmd = new TestCommand(client, true);
        assertTrue(cmd.execute());
    }
    
    @Test
    void testExecuteReturnsFalse() throws IOException {
        TestCommand cmd = new TestCommand(client, false);
        assertFalse(cmd.execute());
    }
    
    @Test
    void testExecuteThrowsException() {
        TestCommand cmd = new TestCommand(client, false, true);
        assertThrows(IOException.class, () -> cmd.execute());
    }
    
    @Test
    void testGetResponseCodeValid() {
        assertEquals(220, command.testGetResponseCode("220 Welcome to FTP server"));
        assertEquals(230, command.testGetResponseCode("230 Login successful"));
        assertEquals(150, command.testGetResponseCode("150 Opening data connection"));
        assertEquals(331, command.testGetResponseCode("331 Password required"));
        assertEquals(421, command.testGetResponseCode("421 Service not available"));
        assertEquals(530, command.testGetResponseCode("530 Login incorrect"));
    }
    
    @Test
    void testGetResponseCodeWithMultiline() {
        assertEquals(211, command.testGetResponseCode("211-Features:\n UTF8\n211 End"));
    }
    
    @Test
    void testGetResponseCodeNull() {
        assertEquals(-1, command.testGetResponseCode(null));
    }
    
    @Test
    void testGetResponseCodeEmpty() {
        assertEquals(-1, command.testGetResponseCode(""));
    }
    
    @Test
    void testGetResponseCodeShort() {
        assertEquals(-1, command.testGetResponseCode("22"));
        assertEquals(-1, command.testGetResponseCode("2"));
    }
    
    @Test
    void testGetResponseCodeInvalidFormat() {
        assertEquals(-1, command.testGetResponseCode("ABC Invalid"));
        assertEquals(-1, command.testGetResponseCode("X20 Invalid"));
    }
    
    @Test
    void testGetResponseCodeWithExtraSpaces() {
        assertEquals(220, command.testGetResponseCode("220  Multiple spaces"));
    }
    
    @Test
    void testIsSuccessResponse1xx() {
        assertTrue(command.testIsSuccessResponse("100 Continue"));
        assertTrue(command.testIsSuccessResponse("150 Opening data connection"));
        assertTrue(command.testIsSuccessResponse("199 Custom message"));
    }
    
    @Test
    void testIsSuccessResponse2xx() {
        assertTrue(command.testIsSuccessResponse("200 OK"));
        assertTrue(command.testIsSuccessResponse("220 Welcome"));
        assertTrue(command.testIsSuccessResponse("230 Login successful"));
        assertTrue(command.testIsSuccessResponse("250 Action completed"));
        assertTrue(command.testIsSuccessResponse("299 Custom success"));
    }
    
    @Test
    void testIsSuccessResponse3xx() {
        assertTrue(command.testIsSuccessResponse("300 Continue"));
        assertTrue(command.testIsSuccessResponse("331 Password required"));
        assertTrue(command.testIsSuccessResponse("350 Pending further information"));
        assertTrue(command.testIsSuccessResponse("399 Custom message"));
    }
    
    @Test
    void testIsSuccessResponse4xx() {
        assertFalse(command.testIsSuccessResponse("400 Bad request"));
        assertFalse(command.testIsSuccessResponse("421 Service not available"));
        assertFalse(command.testIsSuccessResponse("450 File unavailable"));
        assertFalse(command.testIsSuccessResponse("499 Custom error"));
    }
    
    @Test
    void testIsSuccessResponse5xx() {
        assertFalse(command.testIsSuccessResponse("500 Syntax error"));
        assertFalse(command.testIsSuccessResponse("530 Login incorrect"));
        assertFalse(command.testIsSuccessResponse("550 File not found"));
        assertFalse(command.testIsSuccessResponse("599 Custom error"));
    }
    
    @Test
    void testIsSuccessResponseInvalid() {
        assertFalse(command.testIsSuccessResponse(null));
        assertFalse(command.testIsSuccessResponse(""));
        assertFalse(command.testIsSuccessResponse("Invalid"));
    }
    
}