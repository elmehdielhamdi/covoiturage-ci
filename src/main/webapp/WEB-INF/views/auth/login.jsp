<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="fr">
<head>
    <jsp:include page="/WEB-INF/views/shared/head.jsp">
        <jsp:param name="title" value="Connexion" />
    </jsp:include>
</head>
<body>
    <div class="app-shell">
        <jsp:include page="/WEB-INF/views/shared/public-header.jsp" />

        <main class="page page--login">
            <div class="login-heading">
                <h1 class="page-title">Connexion</h1>
                <p>Accédez à votre compte pour continuer.</p>
            </div>

            <p class="message message--error">${error}</p>

            <section class="login-panel">
                <form class="form" method="post" action="${pageContext.request.contextPath}/login">
                    <input type="hidden" name="csrfToken" value="${csrfToken}">

                    <div class="form-field">
                        <label for="email">Email</label>
                        <div class="input-shell">
                            <i class="ph ph-envelope-simple input-shell__icon" aria-hidden="true"></i>
                            <input id="email" name="email" type="email" value="${email}" maxlength="255" placeholder="votre@email.com" required>
                        </div>
                    </div>

                    <div class="form-field">
                        <label for="password">Mot de passe</label>
                        <div class="input-shell">
                            <i class="ph ph-lock-key input-shell__icon" aria-hidden="true"></i>
                            <input id="password" name="password" type="password" placeholder="••••••••" required>
                            <button class="input-shell__button" type="button" aria-label="Afficher le mot de passe" data-password-toggle>
                                <i class="ph ph-eye" aria-hidden="true"></i>
                            </button>
                        </div>
                    </div>

                    <div class="form-actions">
                        <button class="button button--full" type="submit">
                            <i class="ph ph-sign-in" aria-hidden="true"></i>
                            <span>Se connecter</span>
                        </button>
                    </div>

                    <div class="login-separator" aria-hidden="true"></div>

                    <div class="login-register">
                        <p>Pas encore de compte ?</p>
                        <a class="login-link" href="${pageContext.request.contextPath}/register">Créer un compte</a>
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
