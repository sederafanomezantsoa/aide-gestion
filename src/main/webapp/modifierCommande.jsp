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
		
		<p>etape=${etape} | actif=${idDetailsActif} | param.etape=${param.etape} | tailles=${idDetailsActif} | couleur=${couleurChoisie}</p>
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
		
		            <c:if test="${etape == 1 and detail.idDetails == idDetailsActif}">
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
		
		            <c:if test="${etape == 2 and detail.idDetails == idDetailsActif}">
		                <tr>
		                    <td colspan="5">
								<p> couleur actuel confirmé : ${detail.couleur}</p>
		                        <form action="${pageContext.request.contextPath}/DetailsServlet"
		                              method="post">
		                            <input type="hidden" name="idDetailsActif"
		                                   value="${detail.idDetails}">
		                            <label>Nouvelle taille :</label>		
		                            <select name="nouveauTaille" required>
		                                <c:forEach var="t" items="${tailleDispoPourCeCouleur}">
		                                    <option value="${t}">${t}</option>
		                                </c:forEach>
		                            </select>
		
		                            <button type="submit" value="modifierTaille" name="action">
		                                Confirmer la taille
		                            </button>
		
		                        </form>
		
		                    </td>
		                </tr>
		
		            </c:if>
		            <c:if test="${etape == 3 and detail.idDetails == idDetailsActif}">
		                <tr>
		                    <td colspan="5">
								<p> couleur actuel confirmé : ${detail.couleur}</p>
								<p> taille actuelle confirmée : ${detail.taille}</p>
		                        <form action="${pageContext.request.contextPath}/DetailsServlet"
		                              method="post">
		                            <input type="hidden" name="idDetailsActif"
		                                   value="${detail.idDetails}">
		                            <label>Nouveau marque :</label>		
		                            <select name="nouveauMarque" required>
		                                <c:forEach var="m" items="${marqueDispo}">
		                                    <option value="${m.marque}">${m.marque}</option>
		                                </c:forEach>
		                            </select>
		
		                            <button type="submit" value="modifierMarque" name="action">
		                                Confirmer le marque
		                            </button>
		
		                        </form>

		                    </td>
		                </tr>
		            </c:if>
					<c:if test="${etape == 4 and detail.idDetails == idDetailsActif}">
		                <tr>
		                    <td colspan="5">
								<p> couleur actuel confirmé : ${detail.couleur}</p>
								<p> taille actuelle confirmée : ${detail.taille}</p>
								<p> marque actuelle confirmée : ${detail.marque}</p>
								<h3>nombre du stock disponnible pour ce detail : ${stockDispo}</h3>
		                        <form action="${pageContext.request.contextPath}/DetailsServlet"
		                              method="post">
		                            <input type="hidden" name="idDetailsActif"
		                                   value="${detail.idDetails}">
		                            <label>ajouter le nombre pour ce detail confirmé :  </label>		
		                            <input type="number" value="1" name ="nombre" required min="0" max="${stockDispo}" step="1">
		
		                            <button type="submit" value="modifierNombre" name="action">
		                                Confirmer le nombre
		                            </button>
		                        </form>
		                    </td>
		                </tr>
		            </c:if>
		
		        </c:forEach>
		    </tbody>
		</table>
				

		
	
</body>
</html>