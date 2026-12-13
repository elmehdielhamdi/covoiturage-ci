<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="fr">
<head>
    <jsp:include page="/WEB-INF/views/shared/head.jsp">
        <jsp:param name="title" value="Inscription" />
    </jsp:include>
</head>
<body>
    <div class="app-shell">
        <jsp:include page="/WEB-INF/views/shared/public-header.jsp" />

        <main class="page page--login">
            <div class="login-heading">
                <h1 class="page-title">Inscription</h1>
                <p>Créez votre compte pour commencer.</p>
            </div>

            <p class="message message--error">${error}</p>

            <section class="login-panel">
                <form class="form" method="post" action="${pageContext.request.contextPath}/register">
                    <input type="hidden" name="csrfToken" value="${csrfToken}">

                    <div class="form-field">
                        <label for="fullName">Nom complet</label>
                        <div class="input-shell">
                            <i class="ph ph-user input-shell__icon" aria-hidden="true"></i>
                            <input id="fullName" name="fullName" type="text" value="${fullName}" maxlength="201" placeholder="Votre nom complet" autocomplete="name" required>
                        </div>
                    </div>

                    <div class="form-field">
                        <label for="email">Email</label>
                        <div class="input-shell">
                            <i class="ph ph-envelope-simple input-shell__icon" aria-hidden="true"></i>
                            <input id="email" name="email" type="email" value="${email}" maxlength="255" placeholder="votre@email.com" autocomplete="email" required>
                        </div>
                    </div>

                    <div class="form-field">
                        <label for="password">Mot de passe</label>
                        <div class="input-shell">
                            <i class="ph ph-lock-key input-shell__icon" aria-hidden="true"></i>
                            <input id="password" name="password" type="password" placeholder="••••••••" autocomplete="new-password" required minlength="6">
                            <button class="input-shell__button" type="button" aria-label="Afficher le mot de passe" data-password-toggle>
                                <i class="ph ph-eye" aria-hidden="true"></i>
                            </button>
                        </div>
                        <p class="field-help">Minimum 6 caractères.</p>
                    </div>

                    <div class="form-actions">
                        <button class="button button--full" type="submit">
                            <i class="ph ph-user-plus" aria-hidden="true"></i>
                            <span>Créer le compte</span>
                        </button>
                    </div>

                    <div class="login-register">
                        <p>Déjà inscrit ?</p>
                        <a class="login-link" href="${pageContext.request.contextPath}/login">Se connecter</a>
                    </div>
                </form>
            </section>
        </main>
    </div>
    <script>
        const passwordToggle = document.querySelector("[data-password-toggle]");
        const passwordInput = document.querySelector("#password");

        if (passwordToggle && passwordInput) {
            passwordToggle.addEventListener("click", () => {
                const isHidden = passwordInput.type === "password";
                passwordInput.type = isHidden ? "text" : "password";
                passwordToggle.setAttribute("aria-label", isHidden ? "Masquer le mot de passe" : "Afficher le mot de passe");
                passwordToggle.querySelector(".ph").className = isHidden ? "ph ph-eye-slash" : "ph ph-eye";
            });
        }
    </script>
</body>
</html>
