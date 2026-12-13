<%@ page pageEncoding="UTF-8" %>
<%@ page import="fr.univ.covoiturage.web.SessionUtils" %>
<%
    String currentMode = SessionUtils.currentUserMode(request);
    boolean passengerMode = SessionUtils.PASSENGER_MODE.equals(currentMode);
    boolean driverMode = SessionUtils.DRIVER_MODE.equals(currentMode);
    String activeNav = request.getParameter("activeNav");
    String contextPath = request.getContextPath();
%>
<header class="app-header app-header--connected">
    <div class="app-header__inner">
        <a class="brand" href="<%= contextPath %>/home">
            <span class="brand__mark" aria-hidden="true">
                <i class="ph ph-car"></i>
            </span>
            <span>TP-0809</span>
        </a>
        <nav class="app-nav app-nav--connected" aria-label="Navigation principale">
            <div class="nav-links">
                <% if (passengerMode) { %>
                    <a class="nav-link<%= "requests".equals(activeNav) ? " is-active" : "" %>" href="<%= contextPath %>/requests">Ma demande</a>
                <% } %>

                <% if (driverMode) { %>
                    <a class="nav-link<%= "available-requests".equals(activeNav) ? " is-active" : "" %>" href="<%= contextPath %>/driver/requests">Demandes disponibles</a>
                <% } %>

                <% if (currentMode != null) { %>
                    <a class="nav-link<%= "trips".equals(activeNav) ? " is-active" : "" %>" href="<%= contextPath %>/trips">Mes trajets</a>
                    <a class="nav-link<%= "profile".equals(activeNav) ? " is-active" : "" %>" href="<%= contextPath %>/profile">Profil</a>
                <% } %>

                <a class="nav-link<%= "mode".equals(activeNav) ? " is-active" : "" %>" href="<%= contextPath %>/mode">
                    <%= currentMode == null ? "Choisir le mode" : "Changer de mode" %>
                </a>
            </div>
            <form class="nav-form" method="post" action="<%= contextPath %>/logout">
                <input type="hidden" name="csrfToken" value="${csrfToken}">
                <button class="nav-button nav-button--danger" type="submit">
                    <i class="ph ph-sign-out" aria-hidden="true"></i>
                    <span>Déconnexion</span>
                </button>
            </form>
        </nav>
    </div>
</header>
