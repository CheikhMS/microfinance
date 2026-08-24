<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Détail client - MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<jsp:include page="/WEB-INF/views/tools/_navbar.jsp"/>
<div class="container mt-4">
    <h3>${client.nom} ${client.prenom}</h3>
    <table class="table table-bordered w-auto">
        <tr><th>Téléphone</th><td>${client.telephone}</td></tr>
        <tr><th>Email</th><td>${client.email}</td></tr>
        <tr><th>Adresse</th><td>${client.adresse}</td></tr>
        <tr><th>N° pièce</th><td>${client.numeroPiece}</td></tr>
        <tr><th>Date de naissance</th><td>${client.dateNaissance}</td></tr>
        <tr><th>Date de création</th><td>${client.dateCreation}</td></tr>
        <tr><th>Statut</th><td>${client.statut}</td></tr>
    </table>

    <h5 class="mt-4">Comptes</h5>
    <table class="table table-striped">
        <thead><tr><th>Numéro</th><th>Type</th><th>Solde</th><th>Statut</th><th></th></tr></thead>
        <tbody>
        <c:forEach var="account" items="${client.accounts}">
            <tr>
                <td>${account.numeroCompte}</td>
                <td>${account.type}</td>
                <td>${account.solde}</td>
                <td>${account.statut}</td>
                <td><a href="${pageContext.request.contextPath}/accounts/details?id=${account.id}"
                       class="btn btn-sm btn-outline-info">Voir</a></td>
            </tr>
        </c:forEach>
        <c:if test="${empty client.accounts}">
            <tr><td colspan="5" class="text-center text-muted">Aucun compte.</td></tr>
        </c:if>
        </tbody>
    </table>

    <a href="${pageContext.request.contextPath}/clients" class="btn btn-secondary">Retour</a>
</div>
</body>
</html>