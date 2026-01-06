package org.example;

import org.example.util.DBConnection;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;

public class dbTest {
    @Test
    public void testConnexion() {
        assertNotNull(DBConnection.getConnection());
    }



}
