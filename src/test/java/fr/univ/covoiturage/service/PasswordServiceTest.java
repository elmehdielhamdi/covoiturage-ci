package fr.univ.covoiturage.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordServiceTest {
    @Test
    void matchesPasswordWithItsHash() {
        String hash = PasswordService.hash("secret12");

        assertTrue(PasswordService.matches("secret12", hash));
    }

    @Test
    void rejectsWrongPassword() {
        String hash = PasswordService.hash("secret12");

        assertFalse(PasswordService.matches("wrong-password", hash));
    }

    @Test
    void invalidHashReturnsFalse() {
        assertFalse(PasswordService.matches("secret12", "not-a-bcrypt-hash"));
    }
}
