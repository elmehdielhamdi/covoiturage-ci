package fr.univ.covoiturage.service;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class RatingException extends RuntimeException {
    public RatingException(String message) {
        super(message);
    }
}
