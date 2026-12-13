<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="fr">
<head>
    <jsp:include page="/WEB-INF/views/shared/head.jsp">
        <jsp:param name="title" value="Demandes disponibles" />
    </jsp:include>
</head>
<body>
    <div class="app-shell">
        <jsp:include page="/WEB-INF/views/shared/connected-header.jsp">
            <jsp:param name="activeNav" value="available-requests" />
        </jsp:include>

        <main class="page">
            <div class="page-header">
                <div>
                    <h1 class="page-title">Demandes disponibles</h1>
                </div>
            </div>

            <p class="message message--success">${success}</p>
            <p class="message message--error">${error}</p>

            ${requestListContent}
        </main>
    </div>
</body>
</html>
