<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page import="java.util.*" %>
<c:if test="${empty sessionScope.userConnecte or
             (sessionScope.userConnecte.role != 'admin' and sessionScope.userConnecte.role != 'assistant')}">
    <c:redirect url="/LoginServlet"/>
</c:if>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Commandes</title>
</head>
<body>

<c:if test="${not empty erreur}">
    <p style="color:red;font-weight:bold;"><c:out value="${erreur}"/></p>
    <c:remove var="erreur" scope="request"/>
</c:if>

<div style="text-align:right; padding:5px; border-bottom:1px solid #ccc; margin-bottom:10px;">
    Connecté : <strong><c:out value="${sessionScope.userConnecte.nom}"/></strong>
    (<c:out value="${sessionScope.userConnecte.role}"/>)
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/CommandeServlet"><strong>Commandes</strong></a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/UserServlet">Utilisateurs</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/LivraisonServlet">Livraisons</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/LogoutServlet">Déconnexion</a>
</div>

<c:set var="nbCmd" value="${commandeAvecUser.size()}"/>
<c:set var="caTotal" value="0"/>
<c:set var="caAttente" value="0"/>
<c:set var="nbAttente" value="0"/>
<c:set var="nbOk" value="0"/>
<c:set var="nbAnnule" value="0"/>
<c:forEach var="c" items="${commandeAvecUser}">
    <c:set var="caTotal" value="${caTotal + c.value['totalAvecFrais']}"/>
    <c:if test="${c.value['statut'] == 'attente'}">
        <c:set var="nbAttente" value="${nbAttente + 1}"/>
        <c:set var="caAttente" value="${caAttente + c.value['totalAvecFrais']}"/>
    </c:if>
    <c:if test="${c.value['statut'] == 'Ok'}"><c:set var="nbOk" value="${nbOk + 1}"/></c:if>
    <c:if test="${c.value['statut'] == 'annulé'}"><c:set var="nbAnnule" value="${nbAnnule + 1}"/></c:if>
</c:forEach>
<p>Nb commandes : ${nbCmd} | CA total : ${caTotal} Ar</p>
<p>En attente : ${nbAttente} (${caAttente} Ar) | Validées : ${nbOk} | Annulées : ${nbAnnule}</p>

<c:choose>

    <%-- ============== MODE LISTE ============== --%>
    <c:when test="${empty sessionScope.etape}">
        <h1>Liste des commandes</h1>
        <a href="${pageContext.request.contextPath}/CommandeServlet?action=nouveau">
            <button type="button">➕ Nouvelle commande</button>
        </a>
        <table border="1">
            <thead>
                <tr><th>N°</th><th>Client</th><th>Lieu</th><th>Date</th><th>Statut</th><th>Total</th><th>Actions</th></tr>
            </thead>
            <tbody>
            <c:forEach var="c" items="${commandeAvecUser}">
                <tr>
                    <td><c:out value="${c.key}"/></td>
                    <td><c:out value="${c.value['nom']}"/></td>
                    <td><c:out value="${c.value['lieu']}"/></td>
                    <td><c:out value="${c.value['date']}"/></td>
                    <td><c:out value="${c.value['statut']}"/></td>
                    <td><c:out value="${c.value['totalAvecFrais']}"/></td>
                    <td>
                        <a href="${pageContext.request.contextPath}/CommandeServlet?action=modifier&idCommande=${c.key}">🖊️</a>
                        <a href="${pageContext.request.contextPath}/CommandeServlet?action=details&idCommande=${c.key}">👁️</a>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:when>

    <%-- ============== ÉTAPE 1 ============== --%>
    <c:when test="${sessionScope.etape == 1}">
        <h2>Étape 1 : Ajouter les détails</h2>
        <table border="1">
            <thead><tr><th>#</th><th>Couleur</th><th>Taille</th><th>Marque</th><th>Nombre</th><th>Suppr</th></tr></thead>
            <tbody>
            <c:forEach var="d" items="${sessionScope.details}">
                <tr>
                    <td><c:out value="${d.key}"/></td>
                    <td><c:out value="${d.value[0]}"/></td>
                    <td><c:out value="${d.value[1]}"/></td>
                    <td><c:out value="${d.value[2]}"/></td>
                    <td><c:out value="${d.value[3]}"/></td>
                    <td><a href="${pageContext.request.contextPath}/CommandeServlet?action=supprimerDetail&numero=${d.key}">❌</a></td>
                </tr>
            </c:forEach>
            <c:if test="${empty sessionScope.details}">
                <tr><td colspan="6">Aucun détail.</td></tr>
            </c:if>
            </tbody>
        </table>
        <h3>Ajouter un détail</h3>
        <form action="${pageContext.request.contextPath}/CommandeServlet" method="post">
            <label>Couleur :
                <select name="couleur" id="couleurSelect" onchange="loadTailles()" required>
                    <option value="">--</option>
                    <c:forEach var="c" items="${couleurDispo}"><option value="${c}">${c}</option></c:forEach>
                </select>
            </label>
            <label>Taille :
                <select name="taille" id="tailleSelect" required>
                    <option value="">-- choisir couleur --</option>
                </select>
            </label>
            <label>Marque :
                <select name="marque" required>
                    <option value="">--</option>
                    <c:forEach var="m" items="${marqueDispo}"><option value="${m.marque}">${m.marque}</option></c:forEach>
                </select>
            </label>
            <label>Nombre :
                <input type="number" name="nombre" min="1" value="1" required>
            </label>
            <button type="submit" name="action" value="plusDetails">Ajouter</button>
        </form>
        <hr>
        <a href="${pageContext.request.contextPath}/CommandeServlet?action=passerEtape2"><button type="button">Suivant → Étape 2</button></a>
        &nbsp;|&nbsp;
        <a href="${pageContext.request.contextPath}/CommandeServlet">← Annuler</a>
    </c:when>

    <%-- ============== ÉTAPE 2 ============== --%>
    <c:when test="${sessionScope.etape == 2}">
        <h2>Étape 2 : Lieu, statut, date et total</h2>
        <form action="${pageContext.request.contextPath}/CommandeServlet" method="post">
            <label>Lieu : <input type="text" name="lieu" value="${sessionScope.lieu}" required></label><br><br>
            <label>Statut :
                <select name="statut">
                    <option value="attente" <c:if test="${sessionScope.statut == 'attente' or empty sessionScope.statut}">selected</c:if>>En attente</option>
                    <option value="Ok"      <c:if test="${sessionScope.statut == 'Ok'}">selected</c:if>>Validée (Ok)</option>
                    <option value="annulé"  <c:if test="${sessionScope.statut == 'annulé'}">selected</c:if>>Annulée</option>
                </select>
            </label><br><br>
            <label>Date commande :
                <input type="datetime-local" name="date" value="${sessionScope.date}" required>
            </label><br><br>
            <label>Total avec frais (Ar) :
                <input type="number" name="totalAvecFrais"
                       value="${sessionScope.totalAvecFrais}" min="1" required>
            </label><br><br>
            <button type="submit" name="action" value="enregistrerEtape2">Suivant → Étape 3</button>
        </form>
        <br>
        <a href="${pageContext.request.contextPath}/CommandeServlet?action=retourEtape1">← Retour étape 1</a>
    </c:when>

    <%-- ============== ÉTAPE 3 ============== --%>
    <c:when test="${sessionScope.etape == 3}">
        <h2>Étape 3 : Client</h2>
        <c:choose>
            <c:when test="${empty sessionScope.clientSelectionne}">
                <p>Aucun client sélectionné.</p>
            </c:when>
            <c:otherwise>
                <p>Client : <strong><c:out value="${sessionScope.clientSelectionne.nom}"/></strong>
                   (<c:out value="${sessionScope.clientSelectionne.email}"/>)</p>
            </c:otherwise>
        </c:choose>
        <a href="${pageContext.request.contextPath}/CommandeServlet?action=choisirClient"><button type="button">Choisir / créer un client</button></a>
        <hr>
        <h3>Récapitulatif partiel</h3>
        <p>Lieu : <c:out value="${sessionScope.lieu}"/></p>
        <p>Statut : <c:out value="${sessionScope.statut}"/></p>
        <p>Date commande : <c:out value="${sessionScope.date}"/></p>
        <p>Total avec frais : <c:out value="${sessionScope.totalAvecFrais}"/> Ar</p>
        <p>Nb détails : ${sessionScope.details.size()}</p>
        <hr>
        <c:choose>
            <c:when test="${empty sessionScope.clientSelectionne}">
                <button type="button" disabled>Suivant → Étape 4 (Livraison)</button>
            </c:when>
            <c:otherwise>
                <a href="${pageContext.request.contextPath}/CommandeServlet?action=passerEtape4">
                    <button type="button">Suivant → Étape 4 (Livraison)</button>
                </a>
            </c:otherwise>
        </c:choose>
        <br><br>
        <a href="${pageContext.request.contextPath}/CommandeServlet?action=retourEtape2">← Retour étape 2</a>
    </c:when>

    <%-- ============== ÉTAPE 4 ============== --%>
    <c:when test="${sessionScope.etape == 4}">
        <h2>Étape 4 : Livraison</h2>
        <form action="${pageContext.request.contextPath}/CommandeServlet" method="post">
            <label>Date de livraison prévue :
                <input type="datetime-local" name="dateLivraison" value="${sessionScope.dateLivraison}" required>
            </label><br><br>
            <label>Frais de livraison (Ar) :
                <input type="number" name="frais" min="3000" step="100"
                       value="${sessionScope.frais}" required>
            </label><br><br>

            <h3>Récapitulatif complet</h3>
            <p>Client : <c:out value="${sessionScope.clientSelectionne.nom}"/></p>
            <p>Lieu : <c:out value="${sessionScope.lieu}"/></p>
            <p>Date commande : <c:out value="${sessionScope.date}"/></p>
            <p>Statut : <c:out value="${sessionScope.statut}"/></p>
            <p>Total avec frais : <c:out value="${sessionScope.totalAvecFrais}"/> Ar</p>
            <p>Nb détails : ${sessionScope.details.size()}</p>
            <table border="1">
                <thead><tr><th>#</th><th>Couleur</th><th>Taille</th><th>Marque</th><th>Nombre</th></tr></thead>
                <tbody>
                <c:forEach var="d" items="${sessionScope.details}">
                    <tr>
                        <td><c:out value="${d.key}"/></td>
                        <td><c:out value="${d.value[0]}"/></td>
                        <td><c:out value="${d.value[1]}"/></td>
                        <td><c:out value="${d.value[2]}"/></td>
                        <td><c:out value="${d.value[3]}"/></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
            <br>
            <button type="submit" name="action" value="validerCommande">✅ Valider la commande</button>
        </form>
        <br>
        <a href="${pageContext.request.contextPath}/CommandeServlet?action=retourEtape3">← Retour étape 3</a>
    </c:when>

</c:choose>

<script>
function loadTailles() {
    var couleur = document.getElementById('couleurSelect').value;
    var sel = document.getElementById('tailleSelect');
    sel.innerHTML = '<option value="">-- Chargement --</option>';
    if (!couleur) { sel.innerHTML = '<option value="">-- Choisir une couleur --</option>'; return; }
    fetch('${pageContext.request.contextPath}/CommandeServlet?action=apiTailles&couleur=' + encodeURIComponent(couleur))
        .then(r => r.json())
        .then(tailles => {
            sel.innerHTML = '';
            if (!tailles || tailles.length === 0) { sel.innerHTML = '<option value="">Aucune taille</option>'; return; }
            tailles.forEach(t => { var o = document.createElement('option'); o.value = t; o.textContent = t; sel.appendChild(o); });
        });
}
</script>

</body>
</html>