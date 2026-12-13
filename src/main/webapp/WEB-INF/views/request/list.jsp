<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="fr">
<head>
    <jsp:include page="/WEB-INF/views/shared/head.jsp">
        <jsp:param name="title" value="Ma demande" />
    </jsp:include>
</head>
<body>
    <div class="app-shell">
        <jsp:include page="/WEB-INF/views/shared/connected-header.jsp">
            <jsp:param name="activeNav" value="requests" />
        </jsp:include>

        <main class="page page--requests">
            <header class="page-header">
                <h1 class="page-title">Ma demande</h1>
            </header>

            <p class="message message--success">${success}</p>
            <p class="message message--error">${error}</p>

            <section class="single-request-area" aria-label="Demande active">
                ${requestContent}
            </section>
        </main>
    </div>
</body>
</html>
