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