package org.example;

import static org.junit.jupiter.api.Assertions.*;

import org.example.Data_Access_Object.UserDAO;
import org.example.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class UserDAOTest {

    private UserDAO userDAO;

    @BeforeEach
    void setUp() {
        userDAO = new UserDAO();
    }

    // ✅ Test 1 : ajout utilisateur
    @Test
    void testAddUser() {
        User user = new User("Jean", "Dupont", "jdupont_test", "1234");
        assertDoesNotThrow(() -> userDAO.addUser(user));
    }

    // ✅ Test 2 : login valide
    @Test
    void testLoginValide() {
        User user = new User("Paul", "Martin", "pmartin_test", "abcd");
        userDAO.addUser(user);

        boolean result = userDAO.login("pmartin_test", "abcd");
        assertTrue(result);
    }

    // ❌ Test 3 : login invalide
    @Test
    void testLoginInvalide() {
        boolean result = userDAO.login("inconnu", "wrong");
        assertFalse(result);
    }

    // ❌ Test 4 : doublon login interdit
    @Test
    void testLoginUnique() {
        User u1 = new User("Ali", "Fall", "unique_test", "1111");
        User u2 = new User("Moussa", "Ba", "unique_test", "2222");

        userDAO.addUser(u1);

        assertThrows(RuntimeException.class, () -> {
            userDAO.addUser(u2);
        });
    }
}
