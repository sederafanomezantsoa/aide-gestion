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
<title>Utilisateurs</title>
<link rel="stylesheet" href="css/user.css">
</head>
<body>

<!-- ============ EN-TÊTE CONNEXION ============ -->
<div class="topbar">
    Connecté : <strong><c:out value="${sessionScope.userConnecte.nom}"/></strong>
    (<c:out value="${sessionScope.userConnecte.role}"/>)
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/CommandeServlet">Commandes</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/UserServlet" class="active">Utilisateurs</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/LivraisonServlet">Livraisons</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/StockServlet">Stock</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/LogoutServlet">Déconnexion</a>
</div>

<!-- ============ BANDEAU WIZARD ============ -->
<c:if test="${not empty sessionScope.contextSelection}">
    <div class="wizard-banner">
        <c:choose>
            <c:when test="${sessionScope.contextSelection == 'client'}">
                🎯 <strong>Sélectionnez un CLIENT</strong> pour la commande en cours.
            </c:when>
            <c:when test="${sessionScope.contextSelection == 'assistant'}">
                🎯 <strong>Sélectionnez un UTILISATEUR</strong> (assistant validateur).
            </c:when>
        </c:choose>
        <a href="${pageContext.request.contextPath}/CommandeServlet?action=wizard">
            ← Retour au wizard
        </a>
    </div>
</c:if>

<!-- ============ RECHERCHE ============ -->
<div class="card-box">
    <h2 id="rechercher">Rechercher un utilisateur</h2>
    <form action="${pageContext.request.contextPath}/UserServlet" method="post" class="search-form">
        <label for="motRecherche">Mot dans nom ou email (SANS ESPACE)</label>
        <input type="text" name="motRecherche" required placeholder="rakoto" autofocus>
        <button type="submit" name="action" value="rechercher">Rechercher</button>
    </form>

    <c:if test="${usersTrouver != null}">
        <c:choose>
            <c:when test="${usersTrouver.size() > 0}">
                <h3>Résultats de la recherche (${usersTrouver.size()})</h3>
                <table>
                    <thead>
                        <tr>
                            <th>Nom &amp; email</th>
                            <th>Status</th>
                            <th>Rôle</th>
                            <th>Actions</th>
                            <th>Sélection</th>
                        </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="u" items="${usersTrouver}">
                        <tr>
                            <td>
                                <c:out value="${u.nom}"/><br>
                                <small style="color:#6b6b66;"><c:out value="${u.email}"/></small>
                            </td>
                            <td>
                                <span class="badge badge-${u.status == 'active' ? 'active' : 'inactive'}">
                                    <c:out value="${u.status}"/>
                                </span>
                            </td>
                            <td>
                                <span class="badge badge-${u.role == 'admin' ? 'admin' : (u.role == 'assistant' ? 'assistant' : 'client')}">
                                    <c:out value="${u.role}"/>
                                </span>
                            </td>
                            <td class="actions-cell">
                                <a href="${pageContext.request.contextPath}/UserServlet?action=modifier&id=${u.idUser}">🖊️</a>
                            </td>
                            <td class="actions-cell">
                                <a href="${pageContext.request.contextPath}/CommandeServlet?action=selectionner&id=${u.idUser}&context=${sessionScope.contextSelection}">✅</a>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:when>
            <c:otherwise>
                <p>Aucun utilisateur trouvé.</p>
            </c:otherwise>
        </c:choose>
    </c:if>
</div>

<!-- ============ LISTE COMPLÈTE ============ -->
<div class="card-box">
    <h2>Liste des utilisateurs</h2>
    <table>
        <thead>
            <tr>
                <th>Nom &amp; email</th>
                <th>Status</th>
                <th>Rôle</th>
                <th>Nb commandes</th>
                <th>Actions</th>
                <th>Sélection</th>
            </tr>
        </thead>
        <tbody>
        <c:forEach var="u" items="${usersAvecNbCommande}">
            <tr>
                <td>
                    <c:out value="${u.key.nom}"/><br>
                    <small style="color:#6b6b66;"><c:out value="${u.key.email}"/></small>
                </td>
                <td>
                    <span class="badge badge-${u.key.status == 'active' ? 'active' : 'inactive'}">
                        <c:out value="${u.key.status}"/>
                    </span>
                </td>
                <td>
                    <span class="badge badge-${u.key.role == 'admin' ? 'admin' : (u.key.role == 'assistant' ? 'assistant' : 'client')}">
                        <c:out value="${u.key.role}"/>
                    </span>
                </td>
                <td><c:out value="${u.value}"/></td>
                <td class="actions-cell">
                    <a href="${pageContext.request.contextPath}/UserServlet?action=modifier&id=${u.key.idUser}">🖊️</a>
                </td>
                <td class="actions-cell">
                    <a href="${pageContext.request.contextPath}/CommandeServlet?action=selectionner&id=${u.key.idUser}&context=${sessionScope.contextSelection}">✅</a>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<!-- ============ AJOUTER UN UTILISATEUR ============ -->
<div class="card-box">
    <h1 id="ajouterUser">Ajouter un utilisateur</h1>
    <form action="${pageContext.request.contextPath}/UserServlet" method="post">
        <div class="form-row">
            <label for="nom">Nom :</label>
            <input type="text" required name="nom">
        </div>
        <div class="form-row">
            <label for="email">Email :</label>
            <input type="email" required name="email">
        </div>
        <div class="form-row">
            <label for="contact">Contact :</label>
            <input type="text" required name="contact" pattern="[0-9]{10}"
                   maxlength="10" inputmode="numeric">
        </div>

        <%-- Champs réservés à l'ADMIN --%>
        <c:if test="${sessionScope.userConnecte.role == 'admin'}">
            <div class="form-row">
                <label for="status">Statut :</label>
                <select name="status" id="status">
                    <option value="active">Activer</option>
                    <option value="inactive">Désactiver</option>
                </select>
            </div>
            <div class="form-row">
                <label for="role">Rôle :</label>
                <select name="role" id="role">
                    <option value="client">Client</option>
                    <option value="assistant">Assistant</option>
                    <option value="admin">Admin</option>
                </select>
            </div>
        </c:if>

        <%-- Message pour l'ASSISTANT --%>
        <c:if test="${sessionScope.userConnecte.role != 'admin'}">
            <div class="info-note">
                ℹ️ Le nouvel utilisateur sera créé comme <strong>client actif</strong>.
                <br>La modification du rôle et du statut est réservée aux administrateurs.
            </div>
        </c:if>

        <button type="submit" name="action" value="ajouter" class="btn-add">Ajouter</button>
        <a href="${pageContext.request.contextPath}/UserServlet" class="btn-link">Retour</a>
    </form>
</div>

</body>
</html>