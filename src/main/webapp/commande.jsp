<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
   <%@	taglib prefix="c" uri= "jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Commandes</title>
</head>
<body>
<%-- <c:if test="${nombreDetails >= 1}"> --%>
<h2>Ajouter un commande</h2>

	
	<form action="${pageContext.request.contextPath}/CommandeServlet" method="post">
	<h3>Coordonées</h3>
	<a href="${pageContext.request.contextPath}/UserServlet">Choisir ou ajouter le client</a> <br> 
	<c:if test="${userSelectione == 'ok'}">
	    <h4>Client sélectionné</h4>
	    <p><strong>ID :</strong> <c:out value="${userICommande.idUser}"/></p>
	    <p><strong>Nom :</strong> <c:out value="${userICommande.nom}"/></p>
	    <p><strong>Email :</strong> <c:out value="${userICommande.email}"/></p>
	    <p><strong>Contact :</strong> <c:out value="${userICommande.contact}"/></p>
	    <p><strong>Rôle :</strong> <c:out value="${userICommande.role}"/></p>
	    <p><strong>Statut :</strong> <c:out value="${userICommande.status}"/></p>
	
	    <input type="hidden" name="idUser" value="${userICommande.idUser}">
	</c:if>

	<c:if test="${userSelectione != 'ok'}">
	    <p>Aucun client sélectionné. Clique sur « Choisir ou ajouter le client ».</p>
	</c:if>
		
		<h3>Descriptions</h3>
	
	    <label for="lieu">Lieu :</label>
	    <input type="text" id="lieu" name="lieu" maxlength="50" required><br>
	
	    <label for="date">Date :</label>
	    <input type="datetime-local" id="date" name="date"><br>
	
	    <label for="statut">Statut :</label>
	    <select id="statut" name="statut" required>
	        <option value="attente" selected>attente</option>
	        <option value="Ok">Ok</option>
	        <option value="annulé">annulé</option>
	    </select><br>
	
	    <label for="totalAvecFrais">Total avec frais :</label>
	    <input type="number" id="totalAvecFrais" name="totalAvecFrais" min="0" step="1" required><br>

<!-- 	    <input type="number" id="idUser" name="idUser" min="1" step="1" required><br> -->
	    <button type="submit" name="action" value="ajouterCommande">Enregistrer les coordonnées</button>
	    <button type="reset">Effacer</button>
	</form>
	    <c:forEach var="i" begin="1" end="${nombreDetails}">
			<h3>Détail de la commande</h3>
			
		    <label for="couleur">Couleur :</label>
		    <input type="text" id="couleur" name="couleur" maxlength="20" required><br>
		
		    <label for="taille">Taille :</label>
		    <input type="text" id="taille" name="taille" maxlength="20" required><br>
		
		    <label for="marque">Marque :</label>
		    <input type="text" id="marque" name="marque" maxlength="20" required><br>
		
		    <label for="nombre">Nombre :</label>
		    <input type="number" id="nombre" name="nombre" min="1" max="12" step="1" required><br>
	
		
		    <button type="submit" name="ajouter" value="plusDetails">( + )</button>
		    
		</c:forEach>
	    <button type="submit" name="action" value="ajouterCommande">Enregistrer</button>
	    <button type="reset">Effacer</button>
	
<%-- </c:if> --%>
<h2>Liste des commandes</h2>
		<table>
			<c:forEach var="commande" items="${commandeAvecUser}">
				<tr>
					<td>
						<h3>#<c:out value="${commande.getKey()}"></c:out></h3>
						<p><c:out value="${commande.value['date']}"></c:out> <br> Client : <c:out value="${commande.value['nom']}"></c:out></p>
					</td>
					<td>
						<h3><c:out value="${commande.value['lieu']}"></c:out></h3>
						<p><c:out value="${commande.value['email']}"></c:out><br>
						<c:out value="${commande.value['contact']}"></c:out> </p>
					</td>
					<td>
						<h3><c:out value="${commande.value['statut']}"></c:out></h3>
						<br>
						<p><c:out value="${commande.value['totalAvecFrais']}"></c:out></p>
					</td>
					<td><a href="${pageContext.request.contextPath}/CommandeServlet?action=modifier&idCommande=${commande.getKey()}">🖊️</a></td>
					<td><a href="${pageContext.request.contextPath}/CommandeServlet?action=details&idCommande=${commande.getKey()}">
						<svg xmlns="http://w3.org" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
  						<path d="M2.062 12.348a1 1 0 0 1 0-.696 10.75 10.75 0 0 1 19.876 0 1 1 0 0 1 0 .696 10.75 10.75 0 0 1-19.876 0"/>
		  				<circle cx="12" cy="12" r="3"/>
						</svg>
					</a></td>
				</tr>
			</c:forEach>
		</table>
		
</body>
</html>