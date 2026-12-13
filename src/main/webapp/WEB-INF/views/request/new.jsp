<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="fr">
<head>
    <jsp:include page="/WEB-INF/views/shared/head.jsp">
        <jsp:param name="title" value="Créer une demande" />
    </jsp:include>
    <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css">
</head>
<body>
    <div class="app-shell">
        <jsp:include page="/WEB-INF/views/shared/connected-header.jsp">
            <jsp:param name="activeNav" value="requests" />
        </jsp:include>

        <main class="page page--request-new">
            <header class="page-header">
                <h1 class="page-title">Créer une demande</h1>
            </header>

            <p class="message message--error">${error}</p>

            <form class="request-create-form" method="post" action="${pageContext.request.contextPath}/requests/new">
                <input type="hidden" name="csrfToken" value="${csrfToken}">
                <input id="pickupLatitude" type="hidden" name="pickupLatitude" value="${pickupLatitude}">
                <input id="pickupLongitude" type="hidden" name="pickupLongitude" value="${pickupLongitude}">
                <input id="destinationLatitude" type="hidden" name="destinationLatitude" value="${destinationLatitude}">
                <input id="destinationLongitude" type="hidden" name="destinationLongitude" value="${destinationLongitude}">

                <div class="request-create-top">
                    <section class="request-form-fields" aria-label="Informations de trajet">
                        <div class="request-form-row">
                            <span class="request-form-icon request-form-icon--pickup" aria-hidden="true">
                                <i class="ph-fill ph-navigation-arrow"></i>
                            </span>
                            <div class="form-field">
                                <label for="pickupLocation">Point de départ</label>
                                <div class="address-field address-field--with-action">
                                    <div class="address-input-row">
                                        <input id="pickupLocation" name="pickupLocation" type="text" value="${pickupLocation}" maxlength="255" placeholder="Ex : Porte de Saint-Cloud, Paris" required autocomplete="off" data-address-input data-address-role="pickup" aria-autocomplete="list" aria-expanded="false" aria-controls="pickupSuggestions">
                                        <button id="useCurrentLocationButton" class="address-current-button" type="button">
                                            <i class="ph ph-crosshair" aria-hidden="true"></i>
                                            <span>Utiliser ma position</span>
                                        </button>
                                    </div>
                                    <div id="pickupSuggestions" class="address-suggestions" data-address-suggestions hidden></div>
                                </div>
                            </div>
                        </div>

                        <div class="request-form-row">
                            <span class="request-form-icon request-form-icon--destination" aria-hidden="true">
                                <i class="ph-fill ph-map-pin"></i>
                            </span>
                            <div class="form-field">
                                <label for="destination">Destination</label>
                                <div class="address-field">
                                    <input id="destination" name="destination" type="text" value="${destination}" maxlength="255" placeholder="Ex : La Défense, 92800 Puteaux" required autocomplete="off" data-address-input data-address-role="destination" aria-autocomplete="list" aria-expanded="false" aria-controls="destinationSuggestions">
                                    <div id="destinationSuggestions" class="address-suggestions" data-address-suggestions hidden></div>
                                </div>
                            </div>
                        </div>

                        <div class="request-form-row">
                            <span class="request-form-icon request-form-icon--seats" aria-hidden="true">
                                <i class="ph ph-users"></i>
                            </span>
                            <div class="form-field">
                                <label for="requestedSeats">Nombre de places</label>
                                <input id="requestedSeats" name="requestedSeats" type="number" value="${requestedSeats}" min="1" max="8" step="1" placeholder="Ex : 1" required>
                            </div>
                        </div>
                    </section>

                    <aside class="request-map-card" aria-label="Carte du trajet">
                        <div id="requestMap" class="request-map" data-default-lat="48.8566" data-default-lon="2.3522"></div>
                        <p id="requestMapStatus" class="request-map-status" aria-live="polite">Sélectionnez des adresses pour afficher le trajet.</p>
                    </aside>
                </div>

                <section class="request-trip-preview" aria-label="Aperçu du trajet">
                    <h2>Aperçu du trajet</h2>
                    <div class="request-trip-preview__body">
                        <span class="request-trip-preview__point">
                            <i class="ph-fill ph-map-pin request-trip-preview__pin request-trip-preview__pin--pickup" aria-hidden="true"></i>
                            <span>${empty pickupLocation ? 'Point de départ' : pickupLocation}</span>
                        </span>

                        <span class="request-trip-preview__line" aria-hidden="true"></span>
                        <i class="ph ph-car request-trip-preview__car" aria-hidden="true"></i>
                        <span class="request-trip-preview__line" aria-hidden="true"></span>

                        <span class="request-trip-preview__point">
                            <i class="ph-fill ph-map-pin request-trip-preview__pin request-trip-preview__pin--destination" aria-hidden="true"></i>
                            <span>${empty destination ? 'Destination' : destination}</span>
                        </span>

                        <span class="request-trip-preview__distance">≈ -- km</span>
                        <span class="request-trip-preview__seats">
                            <i class="ph ph-users" aria-hidden="true"></i>
                            <span>${empty requestedSeats ? 'Places demandées' : requestedSeats}</span>
                        </span>
                    </div>
                </section>

                <div class="form-actions request-create-actions">
                    <button class="button button--full" type="submit">
                        <i class="ph ph-paper-plane-tilt" aria-hidden="true"></i>
                        <span>Envoyer la demande</span>
                    </button>
                </div>
            </form>
        </main>
    </div>
    <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
    <script src="${pageContext.request.contextPath}/assets/js/request-form-map.js"></script>
</body>
</html>
