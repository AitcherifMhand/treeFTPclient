package commands;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import sr1.Client;
import java.io.IOException;

class CommandsTest {
    
    static class TestCommand extends Commands {
        private boolean executeResult;
        
        public TestCommand(Client client, boolean executeResult) {
            super(client);
            this.executeResult = executeResult;
        }
        
        @Override
        public boolean execute() throws IOException {
            return executeResult;
        }
    }
    
    @Test
    void testGetResponseCodeValid() {
        Client client = new Client("test", 21);
        TestCommand cmd = new TestCommand(client, true);
        
        int code = cmd.getResponseCode("220 Welcome to FTP server");
        assertEquals(220, code);
    }
    
    @Test
    void testGetResponseCodeNull() {
        Client client = new Client("test", 21);
        TestCommand cmd = new TestCommand(client, true);
        
        int code = cmd.getResponseCode(null);
        assertEquals(-1, code);
    }
    
    @Test
    void testGetResponseCodeShort() {
        Client client = new Client("test", 21);
        TestCommand cmd = new TestCommand(client, true);
        
        int code = cmd.getResponseCode("22");
        assertEquals(-1, code);
    }
    
    @Test
    void testIsSuccessResponse2xx() {
        Client client = new Client("test", 21);
        TestCommand cmd = new TestCommand(client, true);
        
        assertTrue(cmd.isSuccessResponse("220 Ready"));
        assertTrue(cmd.isSuccessResponse("230 Login successful"));
    }
    
    @Test
    void testIsSuccessResponse1xx() {
        Client client = new Client("test", 21);
        TestCommand cmd = new TestCommand(client, true);
        
        assertTrue(cmd.isSuccessResponse("150 Opening data connection"));
    }
    
    @Test
    void testIsSuccessResponse3xx() {
        Client client = new Client("test", 21);
        TestCommand cmd = new TestCommand(client, true);
        
        assertTrue(cmd.isSuccessResponse("331 Password required"));
    }
    
    @Test
    void testIsSuccessResponse4xx() {
        Client client = new Client("test", 21);
        TestCommand cmd = new TestCommand(client, true);
        
        assertFalse(cmd.isSuccessResponse("421 Service not available"));
    }
    
    @Test
    void testIsSuccessResponse5xx() {
        Client client = new Client("test", 21);
        TestCommand cmd = new TestCommand(client, true);
        
        assertFalse(cmd.isSuccessResponse("530 Login incorrect"));
    }
}

