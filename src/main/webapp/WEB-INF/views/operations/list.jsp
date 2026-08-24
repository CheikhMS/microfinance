<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Opérations - MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<jsp:include page="/WEB-INF/views/tools/_navbar.jsp"/>
<div class="container mt-4">
    <h3>
        <c:choose>
            <c:when test="${not empty account}">Historique du compte ${account.numeroCompte}</c:when>
            <c:otherwise>Toutes les opérations</c:otherwise>
        </c:choose>
    </h3>

    <c:if test="${not empty account}">
        <a href="${pageContext.request.contextPath}/accounts/details?id=${account.id}" class="d-inline-block mb-3">
            &laquo; Retour au compte
        </a>
    </c:if>

    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <form method="get" action="${pageContext.request.contextPath}/operations" class="row g-2 mb-3 align-items-end">
        <c:if test="${not empty accountId}">
            <input type="hidden" name="accountId" value="${accountId}">
        </c:if>

        <div class="col-auto">
            <label class="form-label mb-0">Type</label>
            <select class="form-select" name="type">
                <option value="">Tous</option>
                <option value="DEPOT" ${type == 'DEPOT' ? 'selected' : ''}>DEPOT</option>
                <option value="RETRAIT" ${type == 'RETRAIT' ? 'selected' : ''}>RETRAIT</option>
                <option value="VIREMENT_EMIS" ${type == 'VIREMENT_EMIS' ? 'selected' : ''}>VIREMENT EMIS</option>
                <option value="VIREMENT_RECU" ${type == 'VIREMENT_RECU' ? 'selected' : ''}>VIREMENT RECU</option>
            </select>
        </div>
        <div class="col-auto">
            <label class="form-label mb-0">Du</label>
            <input type="date" class="form-control" name="dateDebut" value="${dateDebut}">
        </div>
        <div class="col-auto">
            <label class="form-label mb-0">Au</label>
            <input type="date" class="form-control" name="dateFin" value="${dateFin}">
        </div>
        <div class="col-auto">
            <label class="form-label mb-0">Montant min</label>
            <input type="number" step="0.01" class="form-control" name="montantMin" value="${montantMin}">
        </div>
        <div class="col-auto">
            <label class="form-label mb-0">Montant max</label>
            <input type="number" step="0.01" class="form-control" name="montantMax" value="${montantMax}">
        </div>
        <div class="col-auto">
            <button type="submit" class="btn btn-outline-secondary">Rechercher</button>
            <a class="btn btn-outline-success"
               href="${pageContext.request.contextPath}/operations/export?accountId=${accountId}&type=${type}&dateDebut=${dateDebut}&dateFin=${dateFin}&montantMin=${montantMin}&montantMax=${montantMax}">
                Exporter CSV
            </a>
        </div>
    </form>

    <table class="table table-striped table-bordered">
        <thead>
        <tr>
            <th>Référence</th>
            <th>Date</th>
            <th>Type</th>
            <th>Montant</th>
            <th>Compte</th>
            <th>Description</th>
            <th>Agent</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="op" items="${pageResult.content}">
            <tr>
                <td>${op.reference}</td>
                <td>${op.dateOperationFormat}</td>
                <td>
                    <c:choose>
                        <c:when test="${op.type == 'DEPOT' || op.type == 'VIREMENT_RECU'}">
                            <span class="badge bg-success">${op.type}</span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge bg-danger">${op.type}</span>
                        </c:otherwise>
                    </c:choose>
                </td>
                <td>${op.montant}</td>
                <td>${op.account.numeroCompte}</td>
                <td>${op.description}</td>
                <td>${op.user.login}</td>
            </tr>
        </c:forEach>
        <c:if test="${empty pageResult.content}">
            <tr><td colspan="7" class="text-center text-muted">Aucune opération.</td></tr>
        </c:if>
        </tbody>
    </table>

    <nav>
        <ul class="pagination">
            <li class="page-item ${pageResult.hasPrevious ? '' : 'disabled'}">
                <a class="page-link"
                   href="${pageContext.request.contextPath}/operations?accountId=${accountId}&type=${type}&dateDebut=${dateDebut}&dateFin=${dateFin}&montantMin=${montantMin}&montantMax=${montantMax}&page=${pageResult.page - 1}&size=${pageResult.size}">
                    Précédent
                </a>
            </li>
            <c:if test="${pageResult.totalPages > 0}">
                <c:forEach begin="0" end="${pageResult.totalPages - 1}" var="p">
                    <li class="page-item ${p == pageResult.page ? 'active' : ''}">
                        <a class="page-link"
                           href="${pageContext.request.contextPath}/operations?accountId=${accountId}&type=${type}&dateDebut=${dateDebut}&dateFin=${dateFin}&montantMin=${montantMin}&montantMax=${montantMax}&page=${p}&size=${pageResult.size}">
                                ${p + 1}
                        </a>
                    </li>
                </c:forEach>
            </c:if>
            <li class="page-item ${pageResult.hasNext ? '' : 'disabled'}">
                <a class="page-link"
                   href="${pageContext.request.contextPath}/operations?accountId=${accountId}&type=${type}&dateDebut=${dateDebut}&dateFin=${dateFin}&montantMin=${montantMin}&montantMax=${montantMax}&page=${pageResult.page + 1}&size=${pageResult.size}">
                    Suivant
                </a>
            </li>
        </ul>
    </nav>
</div>
</body>
</html>