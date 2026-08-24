<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Clients - MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<jsp:include page="/WEB-INF/views/tools/_navbar.jsp"/>
<div class="container mt-4">

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h3>Clients</h3>
        <a href="${pageContext.request.contextPath}/clients/new" class="btn btn-primary">+ Nouveau client</a>
    </div>

    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <form method="get" action="${pageContext.request.contextPath}/clients" class="row g-2 mb-3">
        <div class="col-auto">
            <input type="text" name="search" class="form-control" placeholder="Nom, prénom, téléphone, pièce..."
                   value="${search}">
        </div>
        <div class="col-auto">
            <button type="submit" class="btn btn-outline-secondary">Rechercher</button>
        </div>
    </form>

    <table class="table table-striped table-bordered">
        <thead>
        <tr>
            <th>N°</th>
            <th>Nom</th>
            <th>Prénom</th>
            <th>Téléphone</th>
            <th>Email</th>
            <th>Actions</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="client" items="${pageResult.content}">
            <tr>
                <td>C<fmt:formatNumber value="${client.id}" pattern="000"/></td>
                <td>${client.nom}</td>
                <td>${client.prenom}</td>
                <td>${client.telephone}</td>
                <td>${client.email}</td>
                <td>
                    <a href="${pageContext.request.contextPath}/clients/details?id=${client.id}"
                       class="btn btn-sm btn-outline-info">Voir</a>
                    <a href="${pageContext.request.contextPath}/clients/edit?id=${client.id}"
                       class="btn btn-sm btn-outline-secondary">Modifier</a>
                    <a href="${pageContext.request.contextPath}/clients/delete?id=${client.id}"
                       class="btn btn-sm btn-outline-danger"
                       onclick="return confirm('Supprimer ce client ?');">Supprimer</a>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty pageResult.content}">
            <tr><td colspan="6" class="text-center text-muted">Aucun client trouvé.</td></tr>
        </c:if>
        </tbody>
    </table>

    <nav>
        <ul class="pagination">
            <li class="page-item ${pageResult.hasPrevious ? '' : 'disabled'}">
                <a class="page-link"
                   href="${pageContext.request.contextPath}/clients?page=${pageResult.page - 1}&size=${pageResult.size}&search=${search}">
                    Précédent
                </a>
            </li>
            <c:if test="${pageResult.totalPages > 0}">
                <c:forEach begin="0" end="${pageResult.totalPages - 1}" var="p">
                    <li class="page-item ${p == pageResult.page ? 'active' : ''}">
                        <a class="page-link"
                           href="${pageContext.request.contextPath}/clients?page=${p}&size=${pageResult.size}&search=${search}">
                                ${p + 1}
                        </a>
                    </li>
                </c:forEach>
            </c:if>
            <li class="page-item ${pageResult.hasNext ? '' : 'disabled'}">
                <a class="page-link"
                   href="${pageContext.request.contextPath}/clients?page=${pageResult.page + 1}&size=${pageResult.size}&search=${search}">
                    Suivant
                </a>
            </li>
        </ul>
    </nav>
</div>
</body>
</html>