<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="fr">
<head>
    <jsp:include page="/WEB-INF/views/shared/head.jsp">
        <jsp:param name="title" value="Détail de la demande" />
    </jsp:include>
    <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css">
</head>
<body>
    <div class="app-shell">
        <jsp:include page="/WEB-INF/views/shared/connected-header.jsp">
            <jsp:param name="activeNav" value="requests" />
        </jsp:include>

        <main class="page">
            <div class="page-header">
                <div>
                    <h1 class="page-title">Détail de la demande</h1>
                </div>
                <a class="button button--secondary" href="${pageContext.request.contextPath}/requests">Retour</a>
            </div>

            <p class="message message--error">${error}</p>

            <div class="route-detail-grid">
                <section class="card">
                    <dl class="description-list">
                        <dt>ID</dt>
                        <dd>${requestId}</dd>

                        <dt>Date</dt>
                        <dd>${createdAt}</dd>

                        <dt>Statut</dt>
                        <dd>${status}</dd>

                        <dt>Places demandées</dt>
                        <dd>${requestedSeats}</dd>
                    </dl>
                </section>

                <aside class="request-map-card request-map-card--detail" aria-label="Carte du trajet">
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
            </div>

            <section class="ticket-card route-card route-card--request-detail">
                <div class="route-step">
                    <span class="route-pin" aria-hidden="true"></span>
                    <span>
                        <span class="route-label">Point de départ</span>
                        <span class="route-value">${pickupLocation}</span>
                    </span>
                </div>
                <div class="route-step">
                    <span class="route-pin route-pin--destination" aria-hidden="true"></span>
                    <span>
                        <span class="route-label">Destination</span>
                        <span class="route-value">${destination}</span>
                    </span>
                </div>
            </section>
        </main>
    </div>
    <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
    <script src="${pageContext.request.contextPath}/assets/js/readonly-route-map.js"></script>
</body>
</html>
