<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>${editUser != null ? 'Modifier' : 'Nouvel'} utilisateur - MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<jsp:include page="/WEB-INF/views/tools/_navbar.jsp"/>
<div class="container mt-4" style="max-width: 500px;">
    <h3>${editUser != null ? "Modifier l'utilisateur" : 'Nouvel utilisateur'}</h3>

        <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
        </c:if>

        <form method="post"
                action="${pageContext.request.contextPath}/users/${editUser != null ? 'update' : 'create'}">

                <c:if test="${editUser != null}">
        <input type="hidden" name="id" value="${editUser.id}">
        </c:if>

        <div class="mb-3">
        <label class="form-label">Nom *</label>
        <input type="text" class="form-control" name="nom" value="${editUser.nom}" required>
        </div>
        <div class="mb-3">
        <label class="form-label">Prénom *</label>
        <input type="text" class="form-control" name="prenom" value="${editUser.prenom}" required>
        </div>
        <div class="mb-3">
        <label class="form-label">Login *</label>
        <input type="text" class="form-control" name="login" value="${editUser.login}" required>
        </div>
        <div class="mb-3">
        <label class="form-label">
        Mot de passe ${editUser != null ? '(laisser vide pour ne pas changer)' : '*'}
        </label>
        <input type="password" class="form-control" name="password" ${editUser == null ? 'required' : ''}>
        </div>
        <div class="mb-3">
        <label class="form-label">Rôle *</label>
        <select class="form-select" name="role" required>
        <option value="">-- Sélectionner --</option>
        <option value="AGENT" ${editUser.role == 'AGENT' ? 'selected' : ''}>AGENT</option>
        <option value="ADMIN" ${editUser.role == 'ADMIN' ? 'selected' : ''}>ADMIN</option>
        </select>
        </div>

        <button type="submit" class="btn btn-primary">Enregistrer</button>
        <a href="${pageContext.request.contextPath}/users" class="btn btn-secondary">Annuler</a>
        </form>
        </div>
        </body>
        </html>