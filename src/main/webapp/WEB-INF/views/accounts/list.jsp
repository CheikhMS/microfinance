<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Comptes - MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<jsp:include page="/WEB-INF/views/tools/_navbar.jsp"/>
<div class="container mt-4">

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h3>
            <c:choose>
                <c:when test="${not empty client}">
                    Comptes de ${client.nom} ${client.prenom}
                </c:when>
                <c:otherwise>Tous les comptes</c:otherwise>
            </c:choose>
        </h3>
        <a href="${pageContext.request.contextPath}/accounts/new${not empty client ? '?clientId='.concat(client.id) : ''}"
           class="btn btn-primary">+ Nouveau compte</a>
    </div>

    <c:if test="${not empty client}">
        <a href="${pageContext.request.contextPath}/clients/details?id=${client.id}" class="d-inline-block mb-3">
            &laquo; Retour au client
        </a>
    </c:if>

    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <table class="table table-striped table-bordered">
        <thead>
        <tr>
            <th>Numéro de compte</th>
            <th>Type</th>
            <th>Solde</th>
            <th>Statut</th>
            <th>Client</th>
            <th>Actions</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="account" items="${accounts}">
            <tr>
                <td>${account.numeroCompte}</td>
                <td>${account.type}</td>
                <td>${account.solde}</td>
                <td>
                    <c:choose>
                        <c:when test="${account.statut == 'ACTIF'}">
                            <span class="badge bg-success">ACTIF</span>
                        </c:when>
                        <c:when test="${account.statut == 'BLOQUE'}">
                            <span class="badge bg-warning text-dark">BLOQUE</span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge bg-secondary">${account.statut}</span>
                        </c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <a href="${pageContext.request.contextPath}/clients/details?id=${account.client.id}">
                            ${account.client.nom} ${account.client.prenom}
                    </a>
                </td>
                <td>
                    <a href="${pageContext.request.contextPath}/accounts/details?id=${account.id}"
                       class="btn btn-sm btn-outline-info">Voir</a>
                    <a href="${pageContext.request.contextPath}/accounts/edit?id=${account.id}"
                       class="btn btn-sm btn-outline-secondary">Modifier</a>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty accounts}">
            <tr><td colspan="6" class="text-center text-muted">Aucun compte trouvé.</td></tr>
        </c:if>
        </tbody>
    </table>
</div>
</body>
</html>