<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${empty sessionScope.userConnecte or
             (sessionScope.userConnecte.role != 'admin' and sessionScope.userConnecte.role != 'assistant')}">
    <c:redirect url="/LoginServlet"/>
</c:if>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Stock &amp; Marques</title>
<link rel="stylesheet" href="css/stock.css">
</head>
<body>

<!-- ============ EN-TÊTE ============ -->
<div class="topbar">
    Connecté : <strong><c:out value="${sessionScope.userConnecte.nom}"/></strong>
    (<c:out value="${sessionScope.userConnecte.role}"/>)
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/CommandeServlet">Commandes</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/UserServlet">Utilisateurs</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/LivraisonServlet">Livraisons</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/StockServlet" class="active">Stock</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/LogoutServlet">Déconnexion</a>
</div>

<h1>Gestion du stock et des marques</h1>

<!-- ============ MESSAGES FLASH ============ -->
<c:if test="${not empty sessionScope.flash}">
    <div class="flash"><c:out value="${sessionScope.flash}"/></div>
    <c:remove var="flash" scope="session"/>
</c:if>
<c:if test="${not empty sessionScope.flashErreur}">
    <div class="flash-err"><c:out value="${sessionScope.flashErreur}"/></div>
    <c:remove var="flashErreur" scope="session"/>
</c:if>

<!-- ============ STATISTIQUES ============ -->
<div class="stock-summary">
    <div class="stock-card blue">
        <div class="label">💰 Valeur totale du stock</div>
        <div class="value">${stats['valeurStock']} Ar</div>
    </div>
    <div class="stock-card green">
        <div class="label">📦 Pièces en stock</div>
        <div class="value">${stats['piecesStock']}</div>
    </div>
    <div class="stock-card red">
        <div class="label">🚨 Ruptures</div>
        <div class="value">${stats['nbRuptures']}</div>
    </div>
    <div class="stock-card orange">
        <div class="label">⚠️ Stocks faibles</div>
        <div class="value">${stats['nbFaibles']}</div>
    </div>
</div>

<!-- ============ SECTION STOCKS ============ -->
<!-- ============ FILTRE STOCK ============ -->
<form action="${pageContext.request.contextPath}/StockServlet"
      method="get" class="filter-form">

    <label for="filtreCouleur">Couleur :</label>
    <select name="filtreCouleur" id="filtreCouleur">
        <option value="all" ${filtreCouleur == 'all' ? 'selected' : ''}>
            Toutes les couleurs
        </option>
        <c:forEach var="c" items="${couleurs}">
            <option value="${c}" ${filtreCouleur == c ? 'selected' : ''}>
                ${c}
            </option>
        </c:forEach>
    </select>

    <label for="filtreTaille">Taille :</label>
    <select name="filtreTaille" id="filtreTaille">
        <option value="all" ${filtreTaille == 'all' ? 'selected' : ''}>
            Toutes les tailles
        </option>
        <c:forEach var="t" items="${tailles}">
            <option value="${t}" ${filtreTaille == t ? 'selected' : ''}>
                ${t}
            </option>
        </c:forEach>
    </select>

    <button type="submit" class="btn">Filtrer</button>
    <a href="${pageContext.request.contextPath}/StockServlet" class="btn">
        Réinitialiser
    </a>
</form>
<div class="section">
    <h2>Stocks</h2>

    <h3>
    📋 Liste des stocks (${stocks.size()}<c:if test="${stocks.size() != totalStocks}"> sur ${totalStocks}</c:if>)
	</h3>
    <form action="${pageContext.request.contextPath}/StockServlet" method="post">
        <input type="hidden" name="action" value="ajouterStock">
        <div class="form-row">
            <label>Couleur :</label>
            <input type="text" name="couleur" maxlength="10" required>
        </div>
        <div class="form-row">
            <label>Taille :</label>
            <select name="taille" required>
                <option value="">-- Choisir --</option>
                <c:forEach var="t" items="${tailles}">
                    <option value="${t}">${t}</option>
                </c:forEach>
            </select>
        </div>
        <div class="form-row">
            <label>Nombre :</label>
            <input type="number" name="nombre" min="0" value="1" required>
        </div>
        <div class="form-row">
            <label>Prix unitaire :</label>
            <input type="number" name="prixUnitaire" min="1" value="2000" required>
        </div>
        <button type="submit" class="btn btn-add">Ajouter le stock</button>
    </form>

    <h3>📋 Liste des stocks (${stocks.size()})</h3>
    <c:choose>
        <c:when test="${empty stocks}">
            <p>Aucun stock enregistré.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Couleur</th>
                        <th>Taille</th>
                        <th>Nombre</th>
                        <th>Prix unitaire</th>
                        <th>Ajuster nombre</th>
                        <th>Supprimer</th>
                    </tr>
                </thead>
                <tbody>
                <c:forEach var="s" items="${stocks}">
                    <tr class="${s.nombre == 0 ? 'stock-0' : ''}">
                        <td><c:out value="${s.idStock}"/></td>
                        <td><c:out value="${s.couleur}"/></td>
                        <td><c:out value="${s.taille}"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${s.nombre == 0}">
                                    <span class="rupture">0 (rupture)</span>
                                </c:when>
                                <c:otherwise>
                                    <c:out value="${s.nombre}"/>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td><c:out value="${s.prixUnitaire}"/> Ar</td>
                        <td>
                            <form action="${pageContext.request.contextPath}/StockServlet"
                                  method="post" class="inline">
                                <input type="hidden" name="idStock" value="${s.idStock}">
                                <input type="number" name="nombre" min="0"
                                       value="${s.nombre}" required style="width:70px;">
                                <button type="submit" name="action" value="modifierNombre"
                                        class="btn btn-mod">💾</button>
                            </form>
                        </td>
                        <td>
                            <form action="${pageContext.request.contextPath}/StockServlet"
                                  method="post" class="inline"
                                  onsubmit="return confirm('Supprimer ce stock ?');">
                                <input type="hidden" name="idStock" value="${s.idStock}">
                                <button type="submit" name="action" value="supprimerStock"
                                        class="btn btn-del">🗑️</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</div>

<!-- ============ SECTION MARQUES ============ -->
<div class="section">
    <h2>Marques</h2>

    <h3>➕ Ajouter une marque</h3>
    <form action="${pageContext.request.contextPath}/StockServlet" method="post">
        <input type="hidden" name="action" value="ajouterMarque">
        <div class="form-row">
            <label>Marque :</label>
            <input type="text" name="marque" maxlength="10" required>
        </div>
        <button type="submit" class="btn btn-add">Ajouter la marque</button>
    </form>

    <h3>📋 Liste des marques (${marques.size()})</h3>
    <c:choose>
        <c:when test="${empty marques}">
            <p>Aucune marque enregistrée.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Marque</th>
                        <th>Supprimer</th>
                    </tr>
                </thead>
                <tbody>
                <c:forEach var="m" items="${marques}">
                    <tr>
                        <td><c:out value="${m.idMarque}"/></td>
                        <td><c:out value="${m.marque}"/></td>
                        <td>
                            <form action="${pageContext.request.contextPath}/StockServlet"
                                  method="post" class="inline"
                                  onsubmit="return confirm('Supprimer cette marque ?');">
                                <input type="hidden" name="idMarque" value="${m.idMarque}">
                                <button type="submit" name="action" value="supprimerMarque"
                                        class="btn btn-del">🗑️</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</div>

</body>
</html>