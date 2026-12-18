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
<title>Modifier utilisateur</title>
</head>
<body>

<div style="text-align:right; padding:5px; border-bottom:1px solid #ccc; margin-bottom:10px;">
    Connecté : <strong><c:out value="${sessionScope.userConnecte.nom}"/></strong>
    (<c:out value="${sessionScope.userConnecte.role}"/>)
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/UserServlet">Utilisateurs</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/LogoutServlet">Déconnexion</a>
</div>

<h1>Modifier l'utilisateur</h1>

<c:if test="${sessionScope.userConnecte.role == 'assistant'}">
    <p style="background:#eef; padding:8px; border:1px solid #99c;">
        ℹ️ En tant qu'<strong>assistant</strong>, vous pouvez modifier le nom, l'email et le contact.
        <br>La modification du <strong>rôle</strong> et du <strong>statut</strong> est réservée aux administrateurs.
    </p>
</c:if>

<form action="${pageContext.request.contextPath}/UserServlet" method="post">
    <input type="hidden" name="idUser" value="${user.idUser}">

    <label for="nom">Nom : </label>
    <input type="text" name="nom" id="nom" value="${user.nom}" required>
    <br>

    <label for="email">Email : </label>
    <input type="email" name="email" id="email" value="${user.email}" required>
    <br>

    <label for="contact">Contact : </label>
    <input type="text" name="contact" id="contact" value="${user.contact}"
           required pattern="[0-9]{10}" maxlength="10" inputmode="numeric">
    <br>

    <%-- Champs réservés à l'ADMIN --%>
    <c:if test="${sessionScope.userConnecte.role == 'admin'}">
        <label for="status">Statut : </label>
        <select name="status" id="status">
            <option value="active"   ${user.status == 'active'   ? 'selected' : ''}>Activer</option>
            <option value="inactive" ${user.status == 'inactive' ? 'selected' : ''}>Désactiver</option>
        </select>
        <br>

        <label for="role">Rôle : </label>
        <select name="role" id="role">
            <option value="client"    ${user.role == 'client'    ? 'selected' : ''}>Client</option>
            <option value="assistant" ${user.role == 'assistant' ? 'selected' : ''}>Assistant</option>
            <option value="admin"     ${user.role == 'admin'     ? 'selected' : ''}>Admin</option>
        </select>
        <br>
    </c:if>

    <%-- Pour l'ASSISTANT : on n'envoie PAS role ni status.
         Le servlet les ignorera de toute façon. --%>

    <button type="submit" name="action" value="modifier">Enregistrer</button>
    <a href="${pageContext.request.contextPath}/UserServlet">
        <button type="button">Annuler</button>
    </a>
</form>

<%-- Zone dangereuse : suppression (admin uniquement, pas soi-même) --%>
<c:if test="${sessionScope.userConnecte.role == 'admin' 
             and user.idUser != sessionScope.userConnecte.idUser}">
    <hr>
    <h3>Zone dangereuse</h3>
    <form action="${pageContext.request.contextPath}/UserServlet" method="post"
          onsubmit="return confirm('Supprimer définitivement cet utilisateur ?');">
        <input type="hidden" name="idUser" value="${user.idUser}">
        <button type="submit" name="action" value="supprimer" style="color:red;">
            🗑️ Supprimer cet utilisateur
        </button>
    </form>
</c:if>

</body>
</html>