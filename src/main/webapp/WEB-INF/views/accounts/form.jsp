<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>${account != null ? 'Modifier' : 'Nouveau'} compte - MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<jsp:include page="/WEB-INF/views/tools/_navbar.jsp"/>
<div class="container mt-4" style="max-width: 600px;">
    <h3>${account != null ? 'Modifier le compte' : 'Nouveau compte'}</h3>

    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <form method="post"
          action="${pageContext.request.contextPath}/accounts/${account != null ? 'update' : 'create'}">

        <c:if test="${account != null}">
            <input type="hidden" name="id" value="${account.id}">
            <input type="hidden" name="returnUrl" value="${returnUrl}">
        </c:if>

        <div class="mb-3">
            <label class="form-label">Client *</label>
            <select class="form-select" name="clientId" required>
                <option value="">-- Sélectionner un client --</option>
                <c:forEach var="c" items="${clients}">
                    <option value="${c.id}"
                            <c:if test="${(account != null && account.client.id == c.id) || (account == null && selectedClientId == c.id)}">
                                selected
                            </c:if>
                    >${c.nom} ${c.prenom}</option>
                </c:forEach>
            </select>
        </div>

        <div class="mb-3">
            <label class="form-label">Numéro de compte *</label>
            <input type="text" class="form-control" name="numeroCompte"
                   value="${account.numeroCompte}" required>
        </div>

        <div class="mb-3">
            <label class="form-label">Type *</label>
            <select class="form-select" name="type" required>
                <option value="">-- Sélectionner --</option>
                <option value="COURANT" ${account.type == 'COURANT' ? 'selected' : ''}>COURANT</option>
                <option value="EPARGNE" ${account.type == 'EPARGNE' ? 'selected' : ''}>EPARGNE</option>
            </select>
        </div>

        <c:if test="${account == null}">
            <div class="mb-3">
                <label class="form-label">Dépôt initial (facultatif)</label>
                <input type="number" step="0.01" min="0" class="form-control" name="montantInitial" value="0">
                <small class="text-muted">Enregistré comme une opération de dépôt (§15).</small>
            </div>
        </c:if>

        <button type="submit" class="btn btn-primary">Enregistrer</button>
        <a href="${pageContext.request.contextPath}/accounts" class="btn btn-secondary">Annuler</a>
    </form>
</div>
</body>
</html>