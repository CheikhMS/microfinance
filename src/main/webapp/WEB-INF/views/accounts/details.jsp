<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Détail compte - MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<jsp:include page="/WEB-INF/views/tools/_navbar.jsp"/>
<div class="container mt-4">
    <h3>Compte ${account.numeroCompte}</h3>

    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <table class="table table-bordered w-auto">
        <tr><th>Type</th><td>${account.type}</td></tr>
        <tr><th>Solde</th><td>${account.solde}</td></tr>
        <tr><th>Statut</th><td>${account.statut}</td></tr>
        <tr><th>Date d'ouverture</th><td>${account.dateOuverture}</td></tr>
        <tr>
            <th>Client</th>
            <td>
                <a href="${pageContext.request.contextPath}/clients/details?id=${account.client.id}">
                    ${account.client.nom} ${account.client.prenom}
                </a>
            </td>
        </tr>
    </table>

    <div class="mb-3">
        <a href="${pageContext.request.contextPath}/accounts/edit?id=${account.id}"
           class="btn btn-secondary">Modifier</a>

        <c:if test="${account.statut == 'ACTIF'}">
            <a href="${pageContext.request.contextPath}/accounts/block?id=${account.id}"
               class="btn btn-warning"
               onclick="return confirm('Bloquer ce compte ?');">Bloquer</a>
        </c:if>

        <c:if test="${account.statut == 'BLOQUE'}">
            <a href="${pageContext.request.contextPath}/accounts/activate?id=${account.id}"
               class="btn btn-success">Activer</a>
        </c:if>

        <c:if test="${account.statut != 'CLOTURE' && account.solde == 0}">
            <a href="${pageContext.request.contextPath}/accounts/close?id=${account.id}"
               class="btn btn-dark"
               onclick="return confirm('Clôturer ce compte ?');">Clôturer</a>
        </c:if>

        <c:if test="${account.solde == 0}">
            <a href="${pageContext.request.contextPath}/accounts/delete?id=${account.id}"
               class="btn btn-outline-danger"
               onclick="return confirm('Supprimer ce compte ?');">Supprimer</a>
        </c:if>
        <c:if test="${account.statut == 'ACTIF'}">
            <a href="${pageContext.request.contextPath}/operations/deposit?accountId=${account.id}"
               class="btn btn-success">Déposer</a>
            <a href="${pageContext.request.contextPath}/operations/withdraw?accountId=${account.id}"
               class="btn btn-warning">Retirer</a>
            <a href="${pageContext.request.contextPath}/operations/transfer?accountId=${account.id}"
               class="btn btn-primary">Virer</a>
        </c:if>

        <a href="${pageContext.request.contextPath}/operations?accountId=${account.id}"
           class="btn btn-outline-dark">Historique</a>
        <a href="${pageContext.request.contextPath}/accounts" class="btn btn-outline-secondary">Retour</a>
    </div>
    <div class="mt-4">
        <h6>Relevé de compte (PDF)</h6>
        <form method="get" action="${pageContext.request.contextPath}/accounts/statement"
              target="_blank" class="row g-2 align-items-end">
            <input type="hidden" name="id" value="${account.id}">
            <div class="col-auto">
                <label class="form-label mb-0">Du</label>
                <input type="date" class="form-control" name="dateDebut">
            </div>
            <div class="col-auto">
                <label class="form-label mb-0">Au</label>
                <input type="date" class="form-control" name="dateFin">
            </div>
            <div class="col-auto">
                <button type="submit" class="btn btn-outline-primary">Télécharger le relevé PDF</button>
            </div>
        </form>
        <small class="text-muted">Laisser les dates vides pour tout l'historique.</small>
    </div>
    <div class="mt-4">
        <h6>Historique des opérations</h6>
        <c:choose>
            <c:when test="${empty operations}">
                <p class="text-muted">Aucune opération pour ce compte.</p>
            </c:when>
            <c:otherwise>
                <table class="table table-striped table-sm">
                    <thead>
                        <tr>
                            <th>Date</th>
                            <th>Référence</th>
                            <th>Type</th>
                            <th>Montant</th>
                            <th>Solde</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:set var="runningBalance" value="${account.solde}"/>
                        <c:forEach items="${operations}" var="operation" varStatus="status">
                            <tr>
                                <td>${operation.dateOperationFormat}</td>
                                <td>${operation.reference}</td>
                                <td>${operation.type}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${operation.type == 'RETRAIT' || operation.type == 'VIREMENT_EMIS'}">
                                            <span class="text-danger">-${operation.montant}</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="text-success">+${operation.montant}</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:set var="runningBalance" value="${runningBalance - (operation.type == 'RETRAIT' || operation.type == 'VIREMENT_EMIS' ? operation.montant : -operation.montant)}"/>
                                    ${runningBalance}
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </div>
</div>
</body>
</html>