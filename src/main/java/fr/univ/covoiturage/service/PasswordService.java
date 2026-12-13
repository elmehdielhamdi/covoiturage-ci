package fr.univ.covoiturage.service;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordService {
    private static final int WORK_FACTOR = 12;

    private PasswordService() {
    }

    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(WORK_FACTOR));
    }

    public static boolean matches(String password, String passwordHash) {
        if (password == null || passwordHash == null || passwordHash.isBlank()) {
            return false;
        }

        try {
            return BCrypt.checkpw(password, passwordHash);
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}
