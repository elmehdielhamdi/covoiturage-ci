package fr.univ.covoiturage.service;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class AuthException extends RuntimeException {
    public AuthException(String message) {
        super(message);
    }
}
