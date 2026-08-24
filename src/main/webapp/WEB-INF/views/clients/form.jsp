<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>${client.id != null ? 'Modifier' : 'Nouveau'} client - MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<jsp:include page="/WEB-INF/views/tools/_navbar.jsp"/>
<div class="container mt-4" style="max-width: 600px;">
    <h3>${client.id != null ? 'Modifier le client' : 'Nouveau client'}</h3>

    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <form method="post"
          action="${pageContext.request.contextPath}/clients/${client.id != null ? 'update' : 'create'}">

        <c:if test="${client.id != null}">
            <input type="hidden" name="id" value="${client.id}">
        </c:if>

        <div class="mb-3">
            <label class="form-label">Nom *</label>
            <input type="text" class="form-control" name="nom" value="${client.nom}" required>
        </div>
        <div class="mb-3">
            <label class="form-label">Prénom *</label>
            <input type="text" class="form-control" name="prenom" value="${client.prenom}" required>
        </div>
        <div class="mb-3">
            <label class="form-label">Date de naissance</label>
            <input type="date" class="form-control" name="dateNaissance" value="${client.dateNaissance}">
        </div>
        <div class="mb-3">
            <label class="form-label">Téléphone *</label>
            <input type="text" class="form-control" name="telephone" value="${client.telephone}" required>
        </div>
        <div class="mb-3">
            <label class="form-label">Email</label>
            <input type="email" class="form-control" name="email" value="${client.email}">
        </div>
        <div class="mb-3">
            <label class="form-label">Adresse</label>
            <input type="text" class="form-control" name="adresse" value="${client.adresse}">
        </div>
        <div class="mb-3">
            <label class="form-label">Numéro de pièce</label>
            <input type="text" class="form-control" name="numeroPiece" value="${client.numeroPiece}">
        </div>

        <button type="submit" class="btn btn-primary">Enregistrer</button>
        <a href="${pageContext.request.contextPath}/clients" class="btn btn-secondary">Annuler</a>
    </form>
</div>
</body>
</html>