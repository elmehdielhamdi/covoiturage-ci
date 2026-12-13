<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="fr">
<head>
    <jsp:include page="/WEB-INF/views/shared/head.jsp">
        <jsp:param name="title" value="Profil" />
    </jsp:include>
</head>
<body>
    <div class="app-shell">
        <jsp:include page="/WEB-INF/views/shared/connected-header.jsp">
            <jsp:param name="activeNav" value="profile" />
        </jsp:include>

        <main class="page page--profile">
            <header class="page-header">
                <h1 class="page-title">Mon profil</h1>
            </header>

            <p class="message message--success">${success}</p>
            <p class="message message--error">${error}</p>

            <section class="profile-top">
                <div class="profile-card profile-card--identity">
                    <div class="profile-avatar" aria-hidden="true">${profileInitials}</div>
                    <div class="profile-identity">
                        <h2>${profileDisplayName}</h2>
                        <p>
                            <i class="ph ph-envelope-simple" aria-hidden="true"></i>
                            <span>${profileEmail}</span>
                        </p>
                        <p>
                            <i class="ph ph-calendar" aria-hidden="true"></i>
                            <span>${profileMemberSince}</span>
                        </p>
                    </div>
                </div>

                <section class="profile-card profile-card--settings" aria-label="Places disponibles">
                    <form class="form profile-seats-form" method="post" action="${pageContext.request.contextPath}/profile">
                        <input type="hidden" name="csrfToken" value="${csrfToken}">

                        <div class="form-field">
                            <label for="availableSeats">Places disponibles (en tant que conducteur)</label>
                            <div class="input-shell">
                                <i class="ph ph-car input-shell__icon" aria-hidden="true"></i>
                                <select id="availableSeats" name="availableSeats" required>
                                    <option value="0"${profileAvailableSeats == 0 ? ' selected' : ''}>0</option>
                                    <option value="1"${profileAvailableSeats == 1 ? ' selected' : ''}>1</option>
                                    <option value="2"${profileAvailableSeats == 2 ? ' selected' : ''}>2</option>
                                    <option value="3"${profileAvailableSeats == 3 ? ' selected' : ''}>3</option>
                                    <option value="4"${profileAvailableSeats == 4 ? ' selected' : ''}>4</option>
                                    <option value="5"${profileAvailableSeats == 5 ? ' selected' : ''}>5</option>
                                    <option value="6"${profileAvailableSeats == 6 ? ' selected' : ''}>6</option>
                                    <option value="7"${profileAvailableSeats == 7 ? ' selected' : ''}>7</option>
                                    <option value="8"${profileAvailableSeats == 8 ? ' selected' : ''}>8</option>
                                </select>
                            </div>
                            <p class="field-help">Indiquez le nombre de places que vous pouvez proposer.</p>
                        </div>

                        <div class="form-actions profile-form-actions">
                            <button class="button" type="submit">Enregistrer</button>
                        </div>
                    </form>
                </section>
            </section>

            <section class="profile-section" aria-labelledby="profile-stats-title">
                <h2 id="profile-stats-title" class="section-title">Mes statistiques</h2>

                <div class="profile-stats-grid">
                    <div class="profile-stat-card">
                        <i class="ph ph-users" aria-hidden="true"></i>
                        <strong>${profileCompletedTrips}</strong>
                        <span>Trajets réalisés</span>
                    </div>

                    <div class="profile-stat-card">
                        <i class="ph ph-star" aria-hidden="true"></i>
                        <strong>${profileAverageRating}</strong>
                        <span>Note moyenne reçue</span>
                    </div>

                    <div class="profile-stat-card">
                        <i class="ph ph-car" aria-hidden="true"></i>
                        <strong>${profileDriverTrips}</strong>
                        <span>Trajets en tant que conducteur</span>
                    </div>

                    <div class="profile-stat-card">
                        <i class="ph ph-user" aria-hidden="true"></i>
                        <strong>${profilePassengerTrips}</strong>
                        <span>Trajets en tant que passager</span>
                    </div>
                </div>
            </section>
        </main>
    </div>
</body>
</html>
