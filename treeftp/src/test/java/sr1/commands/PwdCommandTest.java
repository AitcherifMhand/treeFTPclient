package commands;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import sr1.Client;

class PwdCommandTest {
    
    @Test
    void testPwdCommandConstructor() {
        Client client = new Client("test", 21);
        PwdCommand cmd = new PwdCommand(client);
        
        assertNotNull(cmd);
    }
    
    @Test
    void testGetCurrentDirectoryBeforeExecution() {
        Client client = new Client("test", 21);
        PwdCommand cmd = new PwdCommand(client);
        
        assertNull(cmd.getCurrentDirectory());
    }
}

