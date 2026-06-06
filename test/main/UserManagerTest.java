package main;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for UserManager.
 */
public class UserManagerTest {

    @Test
    void testRegisterDuplicateUsername() {
        String first = UserManager.registerPlayer("testuser1", "testuser1");
        String duplicate = UserManager.registerPlayer("testuser1", "testuser1");

        assertNull(first);
        assertEquals("Username already taken. Please choose a different username.", duplicate);
    }

    @Test
    void testLoginInvalidCredentials() {
        String role = UserManager.login("wronguser", "wrongpass");
        assertNull(role);
        
        String newRole = UserManager.login("testuser1", "testuser1");
        assertNotNull(newRole);
    }
}
