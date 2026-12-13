<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="fr">
<head>
    <jsp:include page="/WEB-INF/views/shared/head.jsp">
        <jsp:param name="title" value="Choisir un mode" />
    </jsp:include>
</head>
<body>
    <div class="app-shell">
        <jsp:include page="/WEB-INF/views/shared/connected-header.jsp">
            <jsp:param name="activeNav" value="mode" />
        </jsp:include>

        <main class="page page--mode">
            <header class="mode-heading">
                <h1 class="page-title">Choisir un mode</h1>
            </header>

            <p class="message message--error">${error}</p>

            <section class="mode-grid" aria-label="Choix du mode d'utilisation">
                <form class="mode-card${passengerModeClass}" method="post" action="${pageContext.request.contextPath}/mode">
                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                    <input type="hidden" name="mode" value="PASSENGER">
                    <button class="mode-card__button" type="submit">
                        <i class="ph ph-map-pin-line" aria-hidden="true"></i>
                        <span class="mode-card__title">Passager</span>
                        <span class="mode-card__text">Je cherche un trajet</span>
                    </button>
                </form>

                <form class="mode-card${driverModeClass}" method="post" action="${pageContext.request.contextPath}/mode">
                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                    <input type="hidden" name="mode" value="DRIVER">
                    <button class="mode-card__button" type="submit">
                        <i class="ph ph-car" aria-hidden="true"></i>
                        <span class="mode-card__title">Conducteur</span>
                        <span class="mode-card__text">Je peux conduire</span>
                    </button>
                </form>
            </section>
        </main>
    </div>
</body>
</html>
