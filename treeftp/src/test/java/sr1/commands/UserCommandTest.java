package commands;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import sr1.Client;

class UserCommandTest {
    
    @Test
    void testUserCommandConstructor() {
        Client client = new Client("test", 21);
        UserCommand cmd = new UserCommand(client, "testuser");
        
        assertNotNull(cmd);
    }
}
