package fr.univ.covoiturage.service;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class TripException extends RuntimeException {
    public TripException(String message) {
        super(message);
    }
}
