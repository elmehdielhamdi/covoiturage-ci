<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="fr.univ.covoiturage.web.SessionUtils" %>
<%
    String currentMode = SessionUtils.currentUserMode(request);
    boolean passengerMode = SessionUtils.PASSENGER_MODE.equals(currentMode);
    boolean driverMode = SessionUtils.DRIVER_MODE.equals(currentMode);
    String subtitle = "Choisissez un mode pour commencer.";

    if (passengerMode) {
        subtitle = "Vos actions en tant que passager.";
    } else if (driverMode) {
        subtitle = "Vos actions en tant que conducteur.";
    }
%>
<!doctype html>
<html lang="fr">
<head>
    <jsp:include page="/WEB-INF/views/shared/head.jsp">
        <jsp:param name="title" value="Accueil" />
    </jsp:include>
</head>
<body>
    <div class="app-shell">
        <jsp:include page="/WEB-INF/views/shared/connected-header.jsp" />

        <main class="page page--home">
            <section class="home-intro">
                <h1 class="page-title">Bonjour, ${userFirstName}</h1>
                <p class="page-subtitle"><%= subtitle %></p>
            </section>

            <section class="home-actions" aria-label="Actions principales">
                <div class="quick-grid quick-grid--home">
                    <% if (passengerMode) { %>
                        <a class="quick-card quick-card--primary" href="${pageContext.request.contextPath}/requests/new">
                            <span class="quick-card__icon" aria-hidden="true">
                                <i class="ph ph-plus"></i>
                            </span>
                            <span class="quick-card__body">
                                <strong>Créer une demande</strong>
                                <span>Envoyez une demande de trajet.</span>
                            </span>
                            <i class="ph ph-arrow-right quick-card__arrow" aria-hidden="true"></i>
                        </a>

                        <a class="quick-card" href="${pageContext.request.contextPath}/requests">
                            <span class="quick-card__icon" aria-hidden="true">
                                <i class="ph ph-file-text"></i>
                            </span>
                            <span class="quick-card__body">
                                <strong>Ma demande</strong>
                                <span>Consultez votre demande en cours.</span>
                            </span>
                            <i class="ph ph-arrow-right quick-card__arrow" aria-hidden="true"></i>
                        </a>
                    <% } else if (driverMode) { %>
                        <a class="quick-card quick-card--primary" href="${pageContext.request.contextPath}/driver/requests">
                            <span class="quick-card__icon" aria-hidden="true">
                                <i class="ph ph-car"></i>
                            </span>
                            <span class="quick-card__body">
                                <strong>Demandes disponibles</strong>
                                <span>Voir les demandes que vous pouvez accepter.</span>
                            </span>
                            <i class="ph ph-arrow-right quick-card__arrow" aria-hidden="true"></i>
                        </a>
                    <% } else { %>
                        <a class="quick-card quick-card--primary" href="${pageContext.request.contextPath}/mode">
                            <span class="quick-card__icon" aria-hidden="true">
                                <i class="ph ph-compass"></i>
                            </span>
                            <span class="quick-card__body">
                                <strong>Choisir le mode</strong>
                                <span>Sélectionnez passager ou conducteur.</span>
                            </span>
                            <i class="ph ph-arrow-right quick-card__arrow" aria-hidden="true"></i>
                        </a>
                    <% } %>

                    <% if (currentMode != null) { %>
                        <a class="quick-card" href="${pageContext.request.contextPath}/trips">
                            <span class="quick-card__icon" aria-hidden="true">
                                <i class="ph ph-car"></i>
                            </span>
                            <span class="quick-card__body">
                                <strong>Mes trajets</strong>
                                <span>Suivez vos trajets en cours ou terminés.</span>
                            </span>
                            <i class="ph ph-arrow-right quick-card__arrow" aria-hidden="true"></i>
                        </a>
                    <% } %>

                    <a class="quick-card" href="${pageContext.request.contextPath}/profile">
                        <span class="quick-card__icon" aria-hidden="true">
                            <i class="ph ph-user"></i>
                        </span>
                        <span class="quick-card__body">
                            <strong>Profil</strong>
                            <span>Gérez vos informations personnelles.</span>
                        </span>
                        <i class="ph ph-arrow-right quick-card__arrow" aria-hidden="true"></i>
                    </a>
                </div>
            </section>
        </main>
    </div>
</body>
</html>
