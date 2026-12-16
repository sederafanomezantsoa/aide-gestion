<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
      <%@	taglib prefix="c" uri="jakarta.tags.core" %>
    
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>modifier</title>
</head>
<body>
	<h1>Modification du commande</h1>
	<form action="${pageContext.request.contextPath}/CommandeServlet">
		<h2>Modifier les coordonées</h2>
			<label for="nomUser">nom : </label>
			<input type="text" name="nomUser" value ="${user.getNom()}" required> <br>
			<label for="emailUser">email : </label>
			<input type="text" name="emailUser" value ="${user.getEmail()}" required> <br>
			<label for="contactUser">contact : </label>
			<input type="text" name="contactUser" value ="${user.getContact()}" required> <br>
			<label for="lieu">lieu : </label>
			<input type="text" name="lieu" value ="${commande.getLieu()}" required> <br>
			<button type="submit" name="action" value="modifierCoordonnees">Modifier</button>
		<h2>Modifier le commande</h2>		
			<label for="statut">statut : </label>
			<select name="statut">
		        <option value="Ok"    ${commande.getStatut() == 'Ok'    ? 'selected' : ''}>Ok</option>
		        <option value="annulé" ${commande.getStatut() == 'annulé'    ? 'selected' : ''}>annulé"</option>
		        <option value="attente"${commande.getStatut() == 'attente'    ? 'selected' : ''}>attente</option>
		    </select><br>
			<label for="totalAvecFrais">total avec frais : </label>
			<input type="number" name="totalAvecFrais" value ="${commande.getTotalAvecFrais()}" required> <br>
			<button type="submit" name="action" value="modifierCommande">Modifier</button>
	</form>
		<h2>Modifier les details du commande</h2>
		<p>etape=${etape} | actif=${idDetailsActif} | param.etape=${param.etape} | tailles=${tailles} | couleur=${couleurChoisie}</p>
		<h3>Details actuel</h3>
		
		<table>
		    <thead>
		        <tr>
		            <th>Couleur</th>
		            <th>Marque</th>
		            <th>Taille</th>
		            <th>Nombre</th>
		            <th>Action</th>
		        </tr>
		    </thead>
		
		    <tbody>
		        <c:forEach var="detail" items="${details}">
		
		            <%-- Affichage des détails actuels --%>
		            <tr>
		                <td>${detail.couleur}</td>
		                <td>${detail.marque}</td>
		                <td>${detail.taille}</td>
		                <td>${detail.nombre}</td>
		                <td>
		                    <a href="${pageContext.request.contextPath}/DetailsServlet?action=modificationActive&idDetails=${detail.idDetails}">
		                        Modifier
		                    </a>
		                </td>
		            </tr>
		
		            <%-- Formulaire uniquement pour le détail sélectionné --%>
		            <c:if test="${etape >= 1 and detail.idDetails == idDetailsActif}">
		                <tr>
		                    <td colspan="5">
		
		                        <form action="${pageContext.request.contextPath}/DetailsServlet"
		                              method="post">
		
		                            <input type="hidden"
		                                   name="idDetails"
		                                   value="${detail.idDetails}">
		
		                            <label>Nouvelle couleur :</label>
		
		                            <select name="nouveauCouleur" required>
		                                <c:forEach var="c" items="${couleurDispo}">
		                                    <option value="${c}"
		                                        ${c == detail.couleur ? 'selected' : ''}>
		                                        ${c}
		                                    </option>
		                                </c:forEach>
		                            </select>
		
		                            <button type="submit" name="action" value="modifierCouleur">
		                                Confirmer la couleur
		                            </button>
		
		                        </form>
		
		                    </td>
		                </tr>
		
		            </c:if>
		
		            <%-- Étape 2 : tailles disponibles --%>
		            <c:if test="${etape >= 2 and detail.idDetails == idDetailsActif}">
		
		                <tr>
		                    <td colspan="5">
		
		                        <form action="${pageContext.request.contextPath}/DetailServlet"
		                              method="post">
		                            <input type="hidden" name="action" value="taille">
		                            <input type="hidden" name="idDetails"
		                                   value="${detail.idDetails}">
		                            <input type="hidden" name="couleur"
		                                   value="${couleurChoisie}">
		
		                            <label>Nouvelle taille :</label>
		
		                            <select name="taille" required>
		                                <c:forEach var="t" items="${tailles}">
		                                    <option value="${t}">${t}</option>
		                                </c:forEach>
		                            </select>
		
		                            <button type="submit">
		                                Confirmer la taille
		                            </button>
		
		                        </form>
		
		                    </td>
		                </tr>
		
		            </c:if>
		
		        </c:forEach>
		    </tbody>
		</table>
				
<!-- 				<form action="DetailCommandeServlet" method="post"> -->
<!-- 				    <input type="hidden" name="action" value="couleur"> -->
<!-- 				    <input type="hidden" -->
<!-- 				           name="idDetails" -->
<%-- 				           value="${detail.idDetails}"> --%>
<!-- 				    <select name="couleur" required> -->
<%-- 				        <c:forEach var="c" items="${stock.couleur}"> --%>
<%-- 				            <option value="${c}">${c}</option> --%>
<%-- 				        </c:forEach> --%>
<!-- 				    </select> -->
<!-- 				    <button type="submit">Confirmer la couleur</button> -->
<!-- 				</form> -->
<%-- 				<c:if test="${etape >= 2}"> --%>
<!-- 			    <form action="DetailCommandeServlet" method="post"> -->
			
<!-- 			        <input type="hidden" name="action" value="taille"> -->
<%-- 			        <input type="hidden" name="idDetails" value="${detail.idDetails}"> --%>
<%-- 			        <input type="hidden" name="couleur" value="${couleurChoisie}"> --%>
<!-- 			        <select name="taille" required> -->
<%-- 			            <c:forEach var="t" items="${tailles}"> --%>
<%-- 			                <option value="${t}">${t}</option> --%>
<%-- 			            </c:forEach> --%>
<!-- 			        </select> -->
			
<!-- 			        <button type="submit">Confirmer la taille</button> -->
<!-- 			    </form> -->
			
<%-- 			</c:if> --%>
				
		
	
</body>
</html>