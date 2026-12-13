package fr.univ.covoiturage.service;

import static fr.univ.covoiturage.TestSupport.inject;
import static fr.univ.covoiturage.TestSupport.user;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.univ.covoiturage.TestSupport.FakeUserRepository;
import fr.univ.covoiturage.model.UserAccount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthServiceTest {
    private FakeUserRepository userRepository;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = new FakeUserRepository();
        authService = new AuthService();
        inject(authService, "userRepository", userRepository);
    }

    @Test
    void registersValidUserAndNormalizesEmail() {
        UserAccount user = authService.register("Alice", "Passenger", "ALICE@EXAMPLE.COM", "secret12");

        assertNotNull(user.getId());
        assertEquals("Alice", user.getFirstName());
        assertEquals("Passenger", user.getLastName());
        assertEquals("alice@example.com", user.getEmail());
        assertTrue(PasswordService.matches("secret12", user.getPasswordHash()));
        assertEquals(0, user.getAvailableSeats());
        assertEquals(1, userRepository.all().size());
    }

    @Test
    void rejectsDuplicateEmail() {
        userRepository.add(user(1, "Existing", "User", "taken@example.com"));

        assertThrows(AuthException.class, () ->
                authService.register("Alice", "Passenger", "taken@example.com", "secret12"));
    }

    @Test
    void rejectsInvalidEmail() {
        assertThrows(AuthException.class, () ->
                authService.register("Alice", "Passenger", "invalid-email", "secret12"));
    }

    @Test
    void rejectsRequiredFirstName() {
        assertThrows(AuthException.class, () ->
                authService.register(" ", "Passenger", "alice@example.com", "secret12"));
    }

    @Test
    void rejectsRequiredLastName() {
        assertThrows(AuthException.class, () ->
                authService.register("Alice", "", "alice@example.com", "secret12"));
    }

    @Test
    void rejectsRequiredEmail() {
        assertThrows(AuthException.class, () ->
                authService.register("Alice", "Passenger", null, "secret12"));
    }

    @Test
    void rejectsRequiredPassword() {
        assertThrows(AuthException.class, () ->
                authService.register("Alice", "Passenger", "alice@example.com", " "));
    }

    @Test
    void rejectsShortPassword() {
        assertThrows(AuthException.class, () ->
                authService.register("Alice", "Passenger", "alice@example.com", "short"));
    }

    @Test
    void rejectsTooLongPassword() {
        assertThrows(AuthException.class, () ->
                authService.register("Alice", "Passenger", "alice@example.com", "a".repeat(73)));
    }
}
