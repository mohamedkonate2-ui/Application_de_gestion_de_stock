package org.example;

import static org.junit.jupiter.api.Assertions.*;

import org.example.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class UserTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("Jean", "Dupont", "jdupont", "1234");
    }

    // ✅ Test 1 : création utilisateur
    @Test
    void testUserCreation() {
        assertNotNull(user, "L'utilisateur ne doit pas être null");
    }

    // ✅ Test 2 : prénom
    @Test
    void testUserPrenom() {
        assertEquals("Jean", user.getPrenom());
    }

    // ✅ Test 3 : nom
    @Test
    void testUserNom() {
        assertEquals("Dupont", user.getNom());
    }

    // ✅ Test 4 : login
    @Test
    void testUserLogin() {
        assertEquals("jdupont", user.getLogin());
    }

    // ✅ Test 5 : vérification mot de passe
    @Test
    void testCheckPassword() {
        assertTrue(user.checkPassword("1234"));
        assertFalse(user.checkPassword("wrong"));
    }

    // ❌ Test 6 : login vide interdit
    @Test
    void testLoginVideInterdit() {
        assertThrows(IllegalArgumentException.class, () -> {
            new User("Jean", "Dupont", "", "1234");
        });
    }
}
