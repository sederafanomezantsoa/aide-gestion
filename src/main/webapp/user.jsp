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
</head>
<body>

<!-- ============ EN-TÊTE CONNEXION ============ -->
<div style="text-align:right; padding:5px; border-bottom:1px solid #ccc; margin-bottom:10px;">
    Connecté : <strong><c:out value="${sessionScope.userConnecte.nom}"/></strong>
    (<c:out value="${sessionScope.userConnecte.role}"/>)
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/CommandeServlet">Commandes</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/UserServlet"><strong>Utilisateurs</strong></a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/LivraisonServlet">Livraisons</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/LogoutServlet">Déconnexion</a>
</div>

<!-- ============ BANDEAU WIZARD ============ -->
<c:if test="${not empty sessionScope.contextSelection}">
    <div style="background:#eef;padding:10px;margin-bottom:10px;border:1px solid #99c;">
        <c:choose>
            <c:when test="${sessionScope.contextSelection == 'client'}">
                🎯 <strong>Sélectionnez un CLIENT</strong> pour la commande en cours.
            </c:when>
            <c:when test="${sessionScope.contextSelection == 'assistant'}">
                🎯 <strong>Sélectionnez un UTILISATEUR</strong> (assistant validateur).
            </c:when>
        </c:choose>
        &nbsp;|&nbsp;
        <a href="${pageContext.request.contextPath}/CommandeServlet?action=wizard">
            ← Retour au wizard
        </a>
    </div>
</c:if>

<!-- ============ RECHERCHE ============ -->
<h2 id="rechercher">Rechercher un utilisateur</h2>
<form action="${pageContext.request.contextPath}/UserServlet" method="post">
    <label for="motRecherche">Mot dans nom ou email (SANS ESPACE)</label><br>
    <input type="text" name="motRecherche" required placeholder="rakoto" autofocus>
    <button type="submit" name="action" value="rechercher">Rechercher</button>
</form>

<c:if test="${usersTrouver != null}">
    <c:choose>
        <c:when test="${usersTrouver.size() > 0}">
            <h3>Résultats de la recherche (${usersTrouver.size()})</h3>
            <table border="1">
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
                            <c:out value="${u.email}"/>
                        </td>
                        <td><c:out value="${u.status}"/></td>
                        <td><c:out value="${u.role}"/></td>
                        <td>
                            <a href="${pageContext.request.contextPath}/UserServlet?action=modifier&id=${u.idUser}">🖊️</a>
                        </td>
                        <td>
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

<br><br>

<!-- ============ LISTE COMPLÈTE ============ -->
<h2>Liste des utilisateurs</h2>
<table border="1">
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
                <c:out value="${u.key.email}"/>
            </td>
            <td><c:out value="${u.key.status}"/></td>
            <td><c:out value="${u.key.role}"/></td>
            <td><c:out value="${u.value}"/></td>
            <td>
                <a href="${pageContext.request.contextPath}/UserServlet?action=modifier&id=${u.key.idUser}">🖊️</a>
            </td>
            <td>
                <a href="${pageContext.request.contextPath}/CommandeServlet?action=selectionner&id=${u.key.idUser}&context=${sessionScope.contextSelection}">✅</a>
            </td>
        </tr>
    </c:forEach>
    </tbody>
</table>

<!-- ============ AJOUTER UN UTILISATEUR ============ -->
<h1 id="ajouterUser">Ajouter un utilisateur</h1>
<form action="${pageContext.request.contextPath}/UserServlet" method="post">
    <label for="nom">Nom : </label>
    <input type="text" required name="nom">
    <br>

    <label for="email">Email : </label>
    <input type="email" required name="email">
    <br>

    <label for="contact">Contact : </label>
    <input type="text" required name="contact" pattern="[0-9]{10}"
           maxlength="10" inputmode="numeric">
    <br>

    <%-- Champs réservés à l'ADMIN --%>
    <c:if test="${sessionScope.userConnecte.role == 'admin'}">
        <label for="status">Statut : </label>
        <select name="status" id="status">
            <option value="active">Activer</option>
            <option value="inactive">Désactiver</option>
        </select>
        <br>

        <label for="role">Rôle : </label>
        <select name="role" id="role">
            <option value="client">Client</option>
            <option value="assistant">Assistant</option>
            <option value="admin">Admin</option>
        </select>
        <br>
    </c:if>

    <%-- Message pour l'ASSISTANT --%>
    <c:if test="${sessionScope.userConnecte.role != 'admin'}">
        <p style="color:#666; font-style:italic;">
            ℹ️ Le nouvel utilisateur sera créé comme <strong>client actif</strong>.
            <br>La modification du rôle et du statut est réservée aux administrateurs.
        </p>
    </c:if>

    <button type="submit" name="action" value="ajouter">Ajouter</button>
    <a href="${pageContext.request.contextPath}/UserServlet">
        <button type="button">Retour</button>
    </a>
</form>

</body>
</html>