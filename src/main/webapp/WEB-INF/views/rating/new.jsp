<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="fr">
<head>
    <jsp:include page="/WEB-INF/views/shared/head.jsp">
        <jsp:param name="title" value="Noter le trajet" />
    </jsp:include>
    <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css">
</head>
<body>
    <div class="app-shell">
        <jsp:include page="/WEB-INF/views/shared/connected-header.jsp">
            <jsp:param name="activeNav" value="trips" />
        </jsp:include>

        <main class="page page--rating">
            <div class="page-header">
                <div>
                    <h1 class="page-title">Noter le trajet</h1>
                </div>
            </div>

            <p class="message message--error">${error}</p>

            <form class="rating-form" method="post" action="${pageContext.request.contextPath}/ratings/new">
                <input type="hidden" name="csrfToken" value="${csrfToken}">
                <input type="hidden" name="tripId" value="${tripId}">

                <section class="rating-trip-summary" aria-label="Résumé du trajet">
                    <span class="rating-trip-summary__date">Trajet du ${createdAt}</span>
                    <div class="rating-trip-summary__route">
                        <span>${pickupLocation}</span>
                        <span class="rating-trip-summary__dot" aria-hidden="true"></span>
                        <span class="rating-trip-summary__line" aria-hidden="true"></span>
                        <i class="ph ph-car" aria-hidden="true"></i>
                        <span class="rating-trip-summary__line" aria-hidden="true"></span>
                        <span class="rating-trip-summary__dot" aria-hidden="true"></span>
                        <span>${destination}</span>
                    </div>
                    <span class="rating-trip-summary__status">${status}</span>
                </section>

                <div class="rating-layout">
                    <section class="rating-panel rating-role-panel">
                        <p>Vous avez voyagé en tant que</p>
                        <strong>
                            <i class="ph ph-user" aria-hidden="true"></i>
                            ${userRole}
                        </strong>
                    </section>

                    <section class="rating-panel rating-score-panel">
                        <p>Évaluez ${ratedRole}</p>
                        <strong>
                            <i class="ph ph-user-circle" aria-hidden="true"></i>
                            ${ratedUser}
                        </strong>

                        <fieldset class="rating-star-field" data-rating-stars>
                            <legend class="visually-hidden">Choisir une note</legend>

                            <input class="rating-star-input" id="score1" name="score" type="radio" value="1" required ${score == '1' ? 'checked' : ''}>
                            <label class="rating-star-label" for="score1" aria-label="1 étoile">
                                <i class="ph ph-star" aria-hidden="true"></i>
                            </label>

                            <input class="rating-star-input" id="score2" name="score" type="radio" value="2" ${score == '2' ? 'checked' : ''}>
                            <label class="rating-star-label" for="score2" aria-label="2 étoiles">
                                <i class="ph ph-star" aria-hidden="true"></i>
                            </label>

                            <input class="rating-star-input" id="score3" name="score" type="radio" value="3" ${score == '3' ? 'checked' : ''}>
                            <label class="rating-star-label" for="score3" aria-label="3 étoiles">
                                <i class="ph ph-star" aria-hidden="true"></i>
                            </label>

                            <input class="rating-star-input" id="score4" name="score" type="radio" value="4" ${score == '4' ? 'checked' : ''}>
                            <label class="rating-star-label" for="score4" aria-label="4 étoiles">
                                <i class="ph ph-star" aria-hidden="true"></i>
                            </label>

                            <input class="rating-star-input" id="score5" name="score" type="radio" value="5" ${score == '5' ? 'checked' : ''}>
                            <label class="rating-star-label" for="score5" aria-label="5 étoiles">
                                <i class="ph ph-star" aria-hidden="true"></i>
                            </label>
                        </fieldset>
                    </section>

                    <aside class="request-map-card request-map-card--rating" aria-label="Carte du trajet">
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

                <section class="rating-comment-panel">
                    <label for="comment">Commentaire (optionnel)</label>
                    <textarea id="comment" name="comment" maxlength="1000" placeholder="Votre commentaire...">${comment}</textarea>
                </section>

                <div class="rating-actions">
                    <button class="button button--full" type="submit">Envoyer la note</button>
                </div>
            </form>
        </main>
    </div>
    <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
    <script src="${pageContext.request.contextPath}/assets/js/readonly-route-map.js"></script>
    <script src="${pageContext.request.contextPath}/assets/js/rating-stars.js"></script>
</body>
</html>
