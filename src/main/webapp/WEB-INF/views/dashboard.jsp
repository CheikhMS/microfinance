<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Tableau de bord - MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<jsp:include page="/WEB-INF/views/tools/_navbar.jsp"/>
<div class="container mt-4">
    <h3 class="mb-4">Tableau de bord</h3>

    <div class="row g-3">
        <div class="col-md-3">
            <div class="card text-center shadow-sm">
                <div class="card-body">
                    <h6 class="text-muted">Clients</h6>
                    <p class="fs-3 fw-bold mb-0">${nbClients}</p>
                </div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="card text-center shadow-sm">
                <div class="card-body">
                    <h6 class="text-muted">Comptes</h6>
                    <p class="fs-3 fw-bold mb-0">${nbComptes}</p>
                </div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="card text-center shadow-sm">
                <div class="card-body">
                    <h6 class="text-muted">Solde total</h6>
                    <p class="fs-3 fw-bold mb-0">${soldeTotal} FCFA</p>
                </div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="card text-center shadow-sm">
                <div class="card-body">
                    <h6 class="text-muted">Opérations du jour</h6>
                    <p class="fs-3 fw-bold mb-0">${operationsDuJour}</p>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>