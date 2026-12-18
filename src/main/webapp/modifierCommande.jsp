<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Modifier commande</title>
</head>
<body>

<c:if test="${not empty erreur}">
    <p style="color:red;font-weight:bold;"><c:out value="${erreur}"/></p>
</c:if>

<h1>Modification de la commande n°${commande.idCommande}</h1>

<!-- ============ COORDONNÉES ============ -->
<h2>Coordonnées du client</h2>
<form action="${pageContext.request.contextPath}/CommandeServlet" method="post">
    <input type="hidden" name="idCommande" value="${commande.idCommande}">
    <label>Nom :   <input type="text" name="nomUser"     value="${user.nom}"     required></label><br>
    <label>Email : <input type="text" name="emailUser"   value="${user.email}"   required></label><br>
    <label>Contact :<input type="text" name="contactUser" value="${user.contact}" required></label><br>
    <label>Lieu :  <input type="text" name="lieu"        value="${commande.lieu}" required></label><br>
    <button type="submit" name="action" value="modifierCoordonnees">Modifier</button>
</form>

<!-- ============ COMMANDE (statut + total) ============ -->
<h2>Statut &amp; total</h2>
<form action="${pageContext.request.contextPath}/CommandeServlet" method="post">
    <input type="hidden" name="idCommande" value="${commande.idCommande}">
    <label>Statut :
        <select name="statut">
            <option value="attente" ${commande.statut == 'attente' ? 'selected' : ''}>attente</option>
            <option value="Ok"      ${commande.statut == 'Ok'      ? 'selected' : ''}>Ok</option>
            <option value="annulé"  ${commande.statut == 'annulé'  ? 'selected' : ''}>annulé</option>
        </select>
    </label><br>
    <label>Total avec frais :
        <input type="number" name="totalAvecFrais" value="${commande.totalAvecFrais}" required>
    </label><br>
    <button type="submit" name="action" value="modifierCommande">Modifier</button>
</form>

<!-- ============ DÉTAILS EXISTANTS ============ -->
<h2>Détails de la commande</h2>
<table border="1">
    <thead>
        <tr>
            <th>Couleur</th>
            <th>Marque</th>
            <th>Taille</th>
            <th>Nombre</th>
            <th>Actions</th>
        </tr>
    </thead>
    <tbody>
    <c:forEach var="detail" items="${details}">
        <tr>
            <td>${detail.couleur}</td>
            <td>${detail.marque}</td>
            <td>${detail.taille}</td>
            <td>${detail.nombre}</td>
            <td>
                <a href="${pageContext.request.contextPath}/DetailsServlet?action=modificationActive&idDetails=${detail.idDetails}">
                    ✏️ Modifier
                </a>
                &nbsp;
                <form action="${pageContext.request.contextPath}/DetailsServlet" method="post" style="display:inline">
                    <input type="hidden" name="idDetails"  value="${detail.idDetails}">
                    <input type="hidden" name="idCommande" value="${detail.idCommande}">
                    <button type="submit" name="action" value="supprimer"
                            onclick="return confirm('Supprimer ce détail ?');">🗑️ Supprimer</button>
                </form>
            </td>
        </tr>

        <!-- Étape 1 : COULEUR -->
        <c:if test="${etape == 1 and detail.idDetails == idDetailsActif}">
            <tr><td colspan="5">
                <form action="${pageContext.request.contextPath}/DetailsServlet" method="post">
                    <input type="hidden" name="idDetails" value="${detail.idDetails}">
                    <label>Nouvelle couleur :</label>
                    <select name="nouveauCouleur" required>
                        <c:forEach var="c" items="${couleurDispo}">
                            <option value="${c}" ${c == detail.couleur ? 'selected' : ''}>${c}</option>
                        </c:forEach>
                    </select>
                    <button type="submit" name="action" value="modifierCouleur">Confirmer</button>
                </form>
            </td></tr>
        </c:if>

        <!-- Étape 2 : TAILLE -->
        <c:if test="${etape == 2 and detail.idDetails == idDetailsActif}">
            <tr><td colspan="5">
                <p>Couleur actuelle confirmée : ${detail.couleur}</p>
                <form action="${pageContext.request.contextPath}/DetailsServlet" method="post">
                    <input type="hidden" name="idDetailsActif" value="${detail.idDetails}">
                    <label>Nouvelle taille :</label>
                    <select name="nouveauTaille" required>
                        <c:forEach var="t" items="${tailleDispoPourCeCouleur}">
                            <option value="${t}" ${t == detail.taille ? 'selected' : ''}>${t}</option>
                        </c:forEach>
                    </select>
                    <button type="submit" name="action" value="modifierTaille">Confirmer</button>
                </form>
            </td></tr>
        </c:if>

        <!-- Étape 3 : MARQUE -->
        <c:if test="${etape == 3 and detail.idDetails == idDetailsActif}">
            <tr><td colspan="5">
                <p>Couleur : ${detail.couleur} &nbsp; Taille : ${detail.taille}</p>
                <form action="${pageContext.request.contextPath}/DetailsServlet" method="post">
                    <input type="hidden" name="idDetailsActif" value="${detail.idDetails}">
                    <label>Nouvelle marque :</label>
                    <select name="nouveauMarque" required>
                        <c:forEach var="m" items="${marqueDispo}">
                            <option value="${m.marque}" ${m.marque == detail.marque ? 'selected' : ''}>${m.marque}</option>
                        </c:forEach>
                    </select>
                    <button type="submit" name="action" value="modifierMarque">Confirmer</button>
                </form>
            </td></tr>
        </c:if>

        <!-- Étape 4 : NOMBRE -->
        <c:if test="${etape == 4 and detail.idDetails == idDetailsActif}">
            <tr><td colspan="5">
                <p>Couleur : ${detail.couleur} &nbsp; Taille : ${detail.taille} &nbsp; Marque : ${detail.marque}</p>
                <p><strong>Stock disponible : ${stockDispo}</strong></p>
                <form action="${pageContext.request.contextPath}/DetailsServlet" method="post">
                    <input type="hidden" name="idDetailsActif" value="${detail.idDetails}">
                    <label>Nombre :</label>
                    <input type="number" name="nombre" value="${detail.nombre}"
                           min="1" max="${stockDispo}" step="1" required>
                    <button type="submit" name="action" value="modifierNombre">Confirmer</button>
                </form>
            </td></tr>
        </c:if>
    </c:forEach>
    <c:if test="${empty details}">
        <tr><td colspan="5">Aucun détail.</td></tr>
    </c:if>
    </tbody>
</table>

<!-- ============ AJOUTER UN NOUVEAU DÉTAIL ============ -->
<h2>Ajouter un nouveau détail</h2>
<form action="${pageContext.request.contextPath}/DetailsServlet" method="post">
    <input type="hidden" name="idCommande" value="${commande.idCommande}">

    <label>Couleur :
        <select name="couleur" id="newCouleur" onchange="loadNewTailles()" required>
            <option value="">-- Choisir --</option>
            <c:forEach var="c" items="${couleurDispo}">
                <option value="${c}">${c}</option>
            </c:forEach>
        </select>
    </label>
    <label>Taille :
        <select name="taille" id="newTaille" required>
            <option value="">-- Choisir une couleur d'abord --</option>
        </select>
    </label>
    <label>Marque :
        <select name="marque" required>
            <option value="">-- Choisir --</option>
            <c:forEach var="m" items="${marqueDispo}">
                <option value="${m.marque}">${m.marque}</option>
            </c:forEach>
        </select>
    </label>
    <label>Nombre :
        <input type="number" name="nombre" min="1" value="1" required>
    </label>
    <button type="submit" name="action" value="ajouterDetail">Ajouter</button>
</form>

<br>
<a href="${pageContext.request.contextPath}/CommandeServlet">← Retour à la liste</a>

<script>
function loadNewTailles() {
    var couleur = document.getElementById('newCouleur').value;
    var sel = document.getElementById('newTaille');
    sel.innerHTML = '<option value="">-- Chargement --</option>';
    if (!couleur) {
        sel.innerHTML = '<option value="">-- Choisir une couleur d\'abord --</option>';
        return;
    }
    fetch('${pageContext.request.contextPath}/CommandeServlet?action=apiTailles&couleur='
          + encodeURIComponent(couleur))
        .then(r => r.json())
        .then(tailles => {
            sel.innerHTML = '';
            if (!tailles || tailles.length === 0) {
                sel.innerHTML = '<option value="">Aucune taille disponible</option>';
                return;
            }
            tailles.forEach(t => {
                var opt = document.createElement('option');
                opt.value = t;
                opt.textContent = t;
                sel.appendChild(opt);
            });
        });
}
</script>

</body>
</html>