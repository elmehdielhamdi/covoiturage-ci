<%@ page pageEncoding="UTF-8" %>
<header class="app-header">
    <div class="app-header__inner">
        <a class="brand" href="${pageContext.request.contextPath}/login">
            <span class="brand__mark" aria-hidden="true">
                <i class="ph ph-car"></i>
            </span>
            <span>TP-0809</span>
        </a>
        <nav class="app-nav" aria-label="Navigation publique">
            <a class="nav-link" href="${pageContext.request.contextPath}/login">Se connecter</a>
            <a class="nav-link" href="${pageContext.request.contextPath}/register">Créer un compte</a>
        </nav>
    </div>
</header>
