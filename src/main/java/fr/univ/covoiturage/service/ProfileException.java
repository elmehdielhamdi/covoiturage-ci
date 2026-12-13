package fr.univ.covoiturage.service;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class ProfileException extends RuntimeException {
    public ProfileException(String message) {
        super(message);
    }
}
