<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="fr">
<head>
    <jsp:include page="/WEB-INF/views/shared/head.jsp">
        <jsp:param name="title" value="Mes trajets" />
    </jsp:include>
</head>
<body>
    <div class="app-shell">
        <jsp:include page="/WEB-INF/views/shared/connected-header.jsp">
            <jsp:param name="activeNav" value="trips" />
        </jsp:include>

        <main class="page">
            <div class="page-header">
                <div>
                    <h1 class="page-title">Mes trajets</h1>
                </div>
            </div>

            <p class="message message--success">${success}</p>
            <p class="message message--error">${error}</p>

            ${tripListContent}
        </main>
    </div>
</body>
</html>
