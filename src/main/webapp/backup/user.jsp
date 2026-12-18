<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@	taglib prefix="c" uri= "jakarta.tags.core" %>
<%@page import="service.*"%>

<%@page import="java.util.List" %>
<%@page import="java.util.ArrayList"%>
<% 

%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Utilisateurs</title>
</head>
<body>
	<h2 id="rechercher">Faire une recherche des utilisateurs</h2>
	<form action="${pageContext.request.contextPath}/UserServlet" method="post">
		<label for="motRecherche">Rechercher un mot qui peut etre dans son nom,email SANS ESPACE</label><br>
	 	<input type="text" name="motRecherche" required placeholder="rakoto" autofocus>
	 	<button type="submit" name="action" value="rechercher" >Rechercher</button>
 	</form>
 	<p>size trouvée : <c:out value=""></c:out></p>
 	<c:if test="${usersTrouver.size() > 0}">
 		<h3>Voici le(s) utilisateur(s) toruvé(s)</h3>
	 	<table>
			<thead>
				<tr>
					<td>Nom & email</td>
					<td>Status</td>
					<td>Nombre des commandes</td>
					<td>Actions</td>
					<td>Selection</td>
				</tr>
			</thead>
			<tbody>
			<c:forEach var="u" items="${usersTrouver}">
				<tr>
					<td><c:out value="${u.getNom() }"></c:out><br><c:out value="${u.getEmail()}"></c:out></td>
					<td><c:out value="${u.getStatus()}"></c:out></td>
					<td><c:out value="${u.getRole()}"></c:out></td>
					<td><a href="${pageContext.request.contextPath}/UserServlet?action=modifier&id=${u.idUser}">🖊️</a></td>
					<td><a href="${pageContext.request.contextPath}/CommandeServlet?action=selectionner&id=${u.idUser}"> ✅ </a></td>
				</tr>
			</c:forEach>
			</tbody>
		</table>
	 	
 	</c:if>
 	<c:if test="${usersTrouver.size() == 0}">
 	<p>Aucun utilisateur trouvé</p>
 	</c:if>
 	<br>
 	<br>
	<h2>Liste des utilisateurs</h2>
	<table>
		<thead>
			<tr>
				<td>Nom & email</td>
				<td>Status</td>
				<td>Nombre des commandes</td>
				<td>Actions</td>
				<td>Selections</td>
			</tr>
		</thead>
		<tbody>
		<c:forEach var="u" items="${usersAvecNbCommande}">
			<tr>
				<td><c:out value="${u.key.getNom() }"></c:out><br><c:out value="${u.key.getEmail()}"></c:out></td>
				<td><c:out value="${u.key.getStatus()}"></c:out></td>
				<td><c:out value="${u.key.getRole()}"></c:out></td>
				<td><c:out value="${u.value}"></c:out></td>
				<td><a href="${pageContext.request.contextPath}/UserServlet?action=modifier&id=${u.key.idUser}">🖊️</a></td>
				<td><a href="${pageContext.request.contextPath}/CommandeServlet?action=selectionner&id=${u.key.idUser}">✅</a></td>
			</tr>
		</c:forEach>
		</tbody>
	</table>
		<h1 id="ajouterUser">Ajouter un utilisateur</h1>
		<form action="${pageContext.request.contextPath}/UserServlet" method="post">
			<label for="nom">Entrer son nom : </label>
			<input type="text"  required name="nom">
			<br>
			<label for="email">Entrer son email : </label>
			<input type="email" required name="email">
			<br>
			<label for="contact">Entrer son contact : </label>
			<input type="text" required name="contact" pattern="[0-9]{10}" maxlength="10" inputmode="numeric">
			<br>
			<label for="status">Select status</label>
			<select name="status">
				<option value="active">Activer</option>
				<option value="inactive">Desaciver</option>
			</select>
			<br>
		    <label for="role">Select role</label>
		    <select name="role" id="role">
		        <option value="client"    >Client</option>
		        <option value="assistant">Assistant</option>
		        <option value="admin"    >Admin</option>
		    </select>
		    <br>
		    <button type="submit" name="action" value="ajouter">Ajouter</button>
		    <a href="${pageContext.request.contextPath}/UserServlet">
			    <button type="button">Retour</button>
			</a>
		</form>
		
		
</body>
</html>