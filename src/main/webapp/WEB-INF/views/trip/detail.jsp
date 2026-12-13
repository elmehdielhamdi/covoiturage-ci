<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="fr">
<head>
    <jsp:include page="/WEB-INF/views/shared/head.jsp">
        <jsp:param name="title" value="Détail du trajet" />
    </jsp:include>
    <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css">
</head>
<body>
    <div class="app-shell">
        <jsp:include page="/WEB-INF/views/shared/connected-header.jsp">
            <jsp:param name="activeNav" value="trips" />
        </jsp:include>

        <main class="page page--trip-detail">
            <div class="page-header">
                <div>
                    <h1 class="page-title">Détail du trajet</h1>
                </div>
                <a class="button button--secondary" href="${pageContext.request.contextPath}/trips">Retour</a>
            </div>

            <p class="message message--success">${success}</p>
            <p class="message message--error">${error}</p>

            <section class="trip-detail">
                <div class="trip-detail__people">
                    <div class="trip-person">
                        <span class="trip-person__label">Passager</span>
                        <strong><i class="ph ph-user" aria-hidden="true"></i>${passenger}</strong>
                    </div>
                    <div class="trip-road" aria-hidden="true">
                        <span></span>
                        <i class="ph ph-car"></i>
                        <span></span>
                    </div>
                    <div class="trip-person">
                        <span class="trip-person__label">Conducteur</span>
                        <strong><i class="ph ph-steering-wheel" aria-hidden="true"></i>${driver}</strong>
                    </div>
                </div>

                <div class="trip-detail__body">
                    <div class="trip-route">
                        <div class="trip-route__step">
                            <i class="ph-fill ph-map-pin" aria-hidden="true"></i>
                            <span>
                                <span>Point de départ</span>
                                <strong>${pickupLocation}</strong>
                            </span>
                        </div>
                        <div class="trip-route__line" aria-hidden="true"></div>
                        <div class="trip-route__step trip-route__step--destination">
                            <i class="ph-fill ph-map-pin" aria-hidden="true"></i>
                            <span>
                                <span>Destination</span>
                                <strong>${destination}</strong>
                            </span>
                        </div>
                    </div>

                    <dl class="trip-facts">
                        <div>
                            <dt><i class="ph ph-hash" aria-hidden="true"></i> Référence</dt>
                            <dd>#${tripId}</dd>
                        </div>
                        <div>
                            <dt><i class="ph ph-calendar-blank" aria-hidden="true"></i> Date</dt>
                            <dd>${createdAt}</dd>
                        </div>
                        <div>
                            <dt><i class="ph ph-users" aria-hidden="true"></i> Places</dt>
                            <dd>${requestedSeats}</dd>
                        </div>
                        <div>
                            <dt><i class="ph ph-check-circle" aria-hidden="true"></i> Statut</dt>
                            <dd>${status}</dd>
                        </div>
                    </dl>
                </div>

                <aside class="request-map-card request-map-card--detail trip-detail__map" aria-label="Carte du trajet">
                    <div
                        class="request-map"
                        data-readonly-route-map
                        data-default-lat="48.8566"
                        data-default-lon="2.3522"
                        data-pickup-label="${pickupLocation}"
                        data-pickup-lat="${pickupLatitude}"
                        data-pickup-lon="${pickupLongitude}"
                        data-destination-label="${destination}"
                        data-destination-lat="${destinationLatitude}"
                        data-destination-lon="${destinationLongitude}">
                    </div>
                    <p class="request-map-status" data-readonly-route-status aria-live="polite">Chargement de la carte.</p>
                </aside>
            </section>

            <div class="trip-detail-actions">
                ${completeForm}
            </div>

            ${ratingSection}
        </main>
    </div>
    <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
    <script src="${pageContext.request.contextPath}/assets/js/readonly-route-map.js"></script>
</body>
</html>
