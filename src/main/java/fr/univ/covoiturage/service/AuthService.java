package fr.univ.covoiturage.service;

import fr.univ.covoiturage.model.UserAccount;
import fr.univ.covoiturage.repository.UserRepository;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Locale;

@Stateless
public class AuthService {
    private static final int BCRYPT_MAX_PASSWORD_BYTES = 72;
    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_EMAIL_LENGTH = 255;

    @EJB
    private UserRepository userRepository;

    public UserAccount register(String firstName, String lastName, String email, String password) {
        String cleanFirstName = required(firstName, "Le prénom est obligatoire.");
        validateMaxLength(cleanFirstName, MAX_NAME_LENGTH, "Le prénom ne doit pas dépasser 100 caractères.");

        String cleanLastName = required(lastName, "Le nom est obligatoire.");
        validateMaxLength(cleanLastName, MAX_NAME_LENGTH, "Le nom ne doit pas dépasser 100 caractères.");

        String cleanEmail = normalizeEmail(email);
        validateEmail(cleanEmail);
        validatePassword(password);

        if (userRepository.existsByEmail(cleanEmail)) {
            throw new AuthException("Un compte existe déjà avec cet email.");
        }

        UserAccount user = new UserAccount();
        user.setFirstName(cleanFirstName);
        user.setLastName(cleanLastName);
        user.setEmail(cleanEmail);
        user.setPasswordHash(PasswordService.hash(password));
        user.setAvailableSeats(0);
        user.setCreatedAt(LocalDateTime.now());

        userRepository.save(user);
        return user;
    }

    public UserAccount authenticate(String email, String password) {
        String cleanEmail = normalizeEmail(email);
        UserAccount user = userRepository.findByEmail(cleanEmail);

        if (user == null || !PasswordService.matches(password, user.getPasswordHash())) {
            throw new AuthException("Email ou mot de passe incorrect.");
        }

        return user;
    }

    public UserAccount findById(Long id) {
        if (id == null) {
            return null;
        }

        return userRepository.findById(id);
    }

    private String required(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new AuthException(message);
        }

        return value.trim();
    }

    private String normalizeEmail(String email) {
        String cleanEmail = required(email, "L'email est obligatoire.").toLowerCase(Locale.ROOT);
        validateMaxLength(cleanEmail, MAX_EMAIL_LENGTH, "L'email ne doit pas dépasser 255 caractères.");
        return cleanEmail;
    }

    private void validateEmail(String email) {
        int atIndex = email.indexOf('@');
        int dotIndex = email.lastIndexOf('.');

        if (atIndex <= 0 || dotIndex <= atIndex + 1 || dotIndex == email.length() - 1) {
            throw new AuthException("L'email n'est pas valide.");
        }
    }

    private void validatePassword(String password) {
        if (password == null || password.isBlank()) {
            throw new AuthException("Le mot de passe est obligatoire.");
        }

        if (password.length() < 6) {
            throw new AuthException("Le mot de passe doit contenir au moins 6 caractères.");
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_PASSWORD_BYTES) {
            throw new AuthException("Le mot de passe est trop long.");
        }
    }

    private void validateMaxLength(String value, int maxLength, String message) {
        if (value.length() > maxLength) {
            throw new AuthException(message);
        }
    }
}
