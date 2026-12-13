package fr.univ.covoiturage.service;

import fr.univ.covoiturage.model.UserAccount;

public record ProfileSummary(
        UserAccount user,
        long completedTrips,
        Double averageRating,
        long driverTrips,
        long passengerTrips
) {
}
