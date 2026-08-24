<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Utilisateurs - MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<jsp:include page="/WEB-INF/views/tools/_navbar.jsp"/>
<div class="container mt-4">

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h3>Utilisateurs</h3>
        <a href="${pageContext.request.contextPath}/users/new" class="btn btn-primary">+ Nouvel utilisateur</a>
    </div>

    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <table class="table table-striped table-bordered">
        <thead>
        <tr>
            <th>Login</th>
            <th>Nom</th>
            <th>Prénom</th>
            <th>Rôle</th>
            <th>Statut</th>
            <th>Actions</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="u" items="${users}">
            <tr>
                <td>${u.login}</td>
                <td>${u.nom}</td>
                <td>${u.prenom}</td>
                <td>${u.role}</td>
                <td>
                    <c:choose>
                        <c:when test="${u.actif}">
                            <span class="badge bg-success">Actif</span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge bg-secondary">Désactivé</span>
                        </c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <a href="${pageContext.request.contextPath}/users/edit?id=${u.id}"
                       class="btn btn-sm btn-outline-secondary">Modifier</a>
                    <c:choose>
                        <c:when test="${u.actif}">
                            <a href="${pageContext.request.contextPath}/users/deactivate?id=${u.id}"
                               class="btn btn-sm btn-outline-warning"
                               onclick="return confirm('Désactiver cet utilisateur ?');">Désactiver</a>
                        </c:when>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/users/activate?id=${u.id}"
                               class="btn btn-sm btn-outline-success">Activer</a>
                        </c:otherwise>
                    </c:choose>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty users}">
            <tr><td colspan="6" class="text-center text-muted">Aucun utilisateur.</td></tr>
        </c:if>
        </tbody>
    </table>
</div>
</body>
</html>