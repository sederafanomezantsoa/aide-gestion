<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Modification des utilisateurs</title>
</head>
<body>
	<h1>Modification ou suppression</h1>
	<form action="${pageContext.request.contextPath}/UserServlet" method="post">
	<input type="hidden" name="idUser" value="${user.idUser}">
		<p>Nom : ${user.nom}</p>
		<p>Email : ${user.email}</p>
		<p>Contact : ${user.contact}</p>
		<button type="submit" name="action" value="supprimer"> Supprimer ce(t) ${user.role}</button>
		<h2>Modifier ses coordonnées</h2>
		<label for="nom">Entrer son nom : </label>
		<input type="text" value='${user.nom}' required name="nom">
		<label for="email">Entrer son email : </label>
		<input type="text" value='${user.email}' required name="email">
		<label for="contact">Entrer son contact : </label>
		<input type="text" value='${user.contact}' required name="contact">
		<h2>Modifier son status</h2>
		<label for="status">Select status</label>
		<select name="status">
			<option value="active" ${user.status == 'active'   ? 'selected' : ''}>Activer</option>
			<option value="inactive" ${user.status == 'inactive'   ? 'selected' : ''}>Desaciver</option>
		</select>
		<h2>Modifier son role</h2>
	    <label for="role">Select role</label>
	    <select name="role" id="role">
	        <option value="client"    ${user.role == 'client'    ? 'selected' : ''}>Client</option>
	        <option value="assistant" ${user.role == 'assistant' ? 'selected' : ''}>Assistant</option>
	        <option value="admin"     ${user.role == 'admin'     ? 'selected' : ''}>Admin</option>
	    </select>
	    <br>
	    <button type="submit" name="action" value="modifier">Confirmer la modification</button>
	    <h3>Voulez vous supprimer cet utilisateur ?</h3>
	    <p> Supprimer ${user.nom} qui est un ${user.role}</p>
	    <button type="submit" name="action" value="supprimer">Supprimer</button>
	    <a href="${pageContext.request.contextPath}/UserServlet">
		    <button type="button">Retour</button>
		</a>
	    
	    
	</form>
</body>
</html>