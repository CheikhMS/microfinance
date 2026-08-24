<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Retrait - MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<jsp:include page="/WEB-INF/views/tools/_navbar.jsp"/>
<div class="container mt-4" style="max-width: 500px;">
    <h3>Retrait sur le compte ${account.numeroCompte}</h3>
    <p class="text-muted">Solde actuel : ${account.solde}</p>

    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/operations/withdraw">
        <input type="hidden" name="accountId" value="${account.id}">

        <div class="mb-3">
            <label class="form-label">Montant *</label>
            <input type="number" step="0.01" min="0.01" max="${account.solde}" class="form-control" name="montant" required>
        </div>
        <div class="mb-3">
            <label class="form-label">Description</label>
            <input type="text" class="form-control" name="description">
        </div>

        <button type="submit" class="btn btn-warning">Retirer</button>
        <a href="${pageContext.request.contextPath}/accounts/details?id=${account.id}" class="btn btn-secondary">Annuler</a>
    </form>
</div>
</body>
</html>