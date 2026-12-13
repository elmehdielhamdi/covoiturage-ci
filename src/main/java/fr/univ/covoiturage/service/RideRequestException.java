package fr.univ.covoiturage.service;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class RideRequestException extends RuntimeException {
    public RideRequestException(String message) {
        super(message);
    }
}
