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
<link rel="stylesheet" href="css/commande.css">
</head>
<body>

<c:if test="${not empty erreur}">
    <div class="flash-err"><c:out value="${erreur}"/></div>
    <c:remove var="erreur" scope="request"/>
</c:if>

<!-- ============ EN-TÊTE ============ -->
<div class="topbar">
    Connecté : <strong><c:out value="${sessionScope.userConnecte.nom}"/></strong>
    (<c:out value="${sessionScope.userConnecte.role}"/>)
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/CommandeServlet" class="active">Commandes</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/UserServlet">Utilisateurs</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/LivraisonServlet">Livraisons</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/StockServlet">Stock</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/LogoutServlet">Déconnexion</a>
</div>

<!-- ============ SYNTHÈSE ============ -->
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

<div class="summary-strip">
    <div class="summary-card total">
        <div class="label">Commandes</div>
        <div class="value">${nbCmd}</div>
    </div>
    <div class="summary-card attente">
        <div class="label">En attente</div>
        <div class="value">${nbAttente}</div>
        <div class="sub">${caAttente} Ar</div>
    </div>
    <div class="summary-card valide">
        <div class="label">Validées (Ok)</div>
        <div class="value">${nbOk}</div>
    </div>
    <div class="summary-card annule">
        <div class="label">Annulées</div>
        <div class="value">${nbAnnule}</div>
    </div>
</div>

<c:choose>

    <%-- ============== MODE LISTE ============== --%>
    <c:when test="${empty sessionScope.etape}">
        <h1>Liste des commandes</h1>
        <p>
            <a href="${pageContext.request.contextPath}/CommandeServlet?action=nouveau"
               class="btn-link">➕ Nouvelle commande</a>
        </p>
        <div class="card-box">
            <table>
                <thead>
                    <tr>
                        <th>N°</th><th>Client</th><th>Lieu</th><th>Date</th>
                        <th>Statut</th><th>Total</th><th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                <c:forEach var="c" items="${commandeAvecUser}">
                    <tr>
                        <td><c:out value="${c.key}"/></td>
                        <td><c:out value="${c.value['nom']}"/></td>
                        <td><c:out value="${c.value['lieu']}"/></td>
                        <td><c:out value="${c.value['date']}"/></td>
                        <td>
                            <span class="badge badge-${c.value['statut'] == 'Ok' ? 'Ok' : (c.value['statut'] == 'annulé' ? 'annule' : 'attente')}">
                                <c:out value="${c.value['statut']}"/>
                            </span>
                        </td>
                        <td><c:out value="${c.value['totalAvecFrais']}"/> Ar</td>
                        <td>
                            <a href="${pageContext.request.contextPath}/CommandeServlet?action=modifier&idCommande=${c.key}">🖊️</a>
                            &nbsp;
                            <a href="${pageContext.request.contextPath}/CommandeServlet?action=details&idCommande=${c.key}">👁️</a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty commandeAvecUser}">
                    <tr><td colspan="7">Aucune commande enregistrée.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </c:when>

    <%-- ============== ÉTAPE 1 ============== --%>
    <c:when test="${sessionScope.etape == 1}">
        <h1>Nouvelle commande — Étape 1</h1>
        <div class="card-box">
            <h2>Détails de la commande</h2>
            <table>
                <thead>
                    <tr>
                        <th>#</th><th>Couleur</th><th>Taille</th>
                        <th>Marque</th><th>Nombre</th><th>Suppr</th>
                    </tr>
                </thead>
                <tbody>
                <c:forEach var="d" items="${sessionScope.details}">
                    <tr>
                        <td><c:out value="${d.key}"/></td>
                        <td><c:out value="${d.value[0]}"/></td>
                        <td><c:out value="${d.value[1]}"/></td>
                        <td><c:out value="${d.value[2]}"/></td>
                        <td><c:out value="${d.value[3]}"/></td>
                        <td>
                            <a href="${pageContext.request.contextPath}/CommandeServlet?action=supprimerDetail&numero=${d.key}">❌</a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty sessionScope.details}">
                    <tr><td colspan="6">Aucun détail pour l'instant.</td></tr>
                </c:if>
                </tbody>
            </table>

            <h3>Ajouter un détail</h3>
            <form action="${pageContext.request.contextPath}/CommandeServlet" method="post">
                <div class="form-row">
                    <label>Couleur :
                        <select name="couleur" id="couleurSelect" onchange="loadTailles()" required>
                            <option value="">--</option>
                            <c:forEach var="c" items="${couleurDispo}">
                                <option value="${c}">${c}</option>
                            </c:forEach>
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
                            <c:forEach var="m" items="${marqueDispo}">
                                <option value="${m.marque}">${m.marque}</option>
                            </c:forEach>
                        </select>
                    </label>
                    <label>Nombre :
                        <input type="number" name="nombre" min="1" value="1" required>
                    </label>
                </div>
                <button type="submit" name="action" value="plusDetails">Ajouter le détail</button>
            </form>

            <div class="wizard-actions">
                <a href="${pageContext.request.contextPath}/CommandeServlet?action=passerEtape2"
                   class="btn-link">Suivant → Étape 2</a>
                <a href="${pageContext.request.contextPath}/CommandeServlet"
                   class="btn-link">← Annuler</a>
            </div>
        </div>
    </c:when>

    <%-- ============== ÉTAPE 2 ============== --%>
    <c:when test="${sessionScope.etape == 2}">
        <h1>Nouvelle commande — Étape 2</h1>
        <div class="card-box">
            <h2>Lieu, statut, date et total</h2>
            <form action="${pageContext.request.contextPath}/CommandeServlet" method="post">
                <div class="form-row">
                    <label>Lieu :
                        <input type="text" name="lieu" value="${sessionScope.lieu}" required>
                    </label>
                </div>
                <div class="form-row">
                    <label>Statut :
                        <select name="statut">
                            <option value="attente" <c:if test="${sessionScope.statut == 'attente' or empty sessionScope.statut}">selected</c:if>>En attente</option>
                            <option value="Ok"      <c:if test="${sessionScope.statut == 'Ok'}">selected</c:if>>Validée (Ok)</option>
                            <option value="annulé"  <c:if test="${sessionScope.statut == 'annulé'}">selected</c:if>>Annulée</option>
                        </select>
                    </label>
                </div>
                <div class="form-row">
                    <label>Date commande :
                        <input type="datetime-local" name="date" value="${sessionScope.date}" required>
                    </label>
                </div>
                <div class="form-row">
                    <label>Total avec frais (Ar) :
                        <input type="number" name="totalAvecFrais"
                               value="${sessionScope.totalAvecFrais}" min="1" required>
                    </label>
                </div>
                <button type="submit" name="action" value="enregistrerEtape2">Suivant → Étape 3</button>
            </form>

            <div class="wizard-actions">
                <a href="${pageContext.request.contextPath}/CommandeServlet?action=retourEtape1"
                   class="btn-link">← Retour étape 1</a>
            </div>
        </div>
    </c:when>

    <%-- ============== ÉTAPE 3 ============== --%>
    <c:when test="${sessionScope.etape == 3}">
        <h1>Nouvelle commande — Étape 3</h1>
        <div class="card-box">
            <h2>Client</h2>
            <c:choose>
                <c:when test="${empty sessionScope.clientSelectionne}">
                    <p>Aucun client sélectionné.</p>
                </c:when>
                <c:otherwise>
                    <p>Client : <strong><c:out value="${sessionScope.clientSelectionne.nom}"/></strong>
                       (<c:out value="${sessionScope.clientSelectionne.email}"/>)</p>
                </c:otherwise>
            </c:choose>
            <p>
                <a href="${pageContext.request.contextPath}/CommandeServlet?action=choisirClient"
                   class="btn-link">Choisir / créer un client</a>
            </p>

            <h3>Récapitulatif partiel</h3>
            <div class="recap">
                <p>Lieu : <c:out value="${sessionScope.lieu}"/></p>
                <p>Statut : <c:out value="${sessionScope.statut}"/></p>
                <p>Date commande : <c:out value="${sessionScope.date}"/></p>
                <p>Total avec frais : <c:out value="${sessionScope.totalAvecFrais}"/> Ar</p>
                <p>Nb détails : ${sessionScope.details.size()}</p>
            </div>

            <div class="wizard-actions">
                <c:choose>
                    <c:when test="${empty sessionScope.clientSelectionne}">
                        <button type="button" disabled>Suivant → Étape 4 (Livraison)</button>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/CommandeServlet?action=passerEtape4"
                           class="btn-link">Suivant → Étape 4 (Livraison)</a>
                    </c:otherwise>
                </c:choose>
                <a href="${pageContext.request.contextPath}/CommandeServlet?action=retourEtape2"
                   class="btn-link">← Retour étape 2</a>
            </div>
        </div>
    </c:when>

    <%-- ============== ÉTAPE 4 ============== --%>
    <c:when test="${sessionScope.etape == 4}">
        <h1>Nouvelle commande — Étape 4</h1>
        <div class="card-box">
            <h2>Livraison</h2>
            <form action="${pageContext.request.contextPath}/CommandeServlet" method="post">
                <div class="form-row">
                    <label>Date de livraison prévue :
                        <input type="datetime-local" name="dateLivraison"
                               value="${sessionScope.dateLivraison}" required>
                    </label>
                </div>
                <div class="form-row">
                    <label>Frais de livraison (Ar) :
                        <input type="number" name="frais" min="3000" step="100"
                               value="${sessionScope.frais}" required>
                    </label>
                </div>

                <h3>Récapitulatif complet</h3>
                <div class="recap">
                    <p>Client : <c:out value="${sessionScope.clientSelectionne.nom}"/></p>
                    <p>Lieu : <c:out value="${sessionScope.lieu}"/></p>
                    <p>Date commande : <c:out value="${sessionScope.date}"/></p>
                    <p>Statut : <c:out value="${sessionScope.statut}"/></p>
                    <p>Total avec frais : <c:out value="${sessionScope.totalAvecFrais}"/> Ar</p>
                    <p>Nb détails : ${sessionScope.details.size()}</p>
                </div>

                <table>
                    <thead>
                        <tr>
                            <th>#</th><th>Couleur</th><th>Taille</th>
                            <th>Marque</th><th>Nombre</th>
                        </tr>
                    </thead>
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

                <div class="wizard-actions">
                    <button type="submit" name="action" value="validerCommande"
                            class="btn-ok">✅ Valider la commande</button>
                    <a href="${pageContext.request.contextPath}/CommandeServlet?action=retourEtape3"
                       class="btn-link">← Retour étape 3</a>
                </div>
            </form>
        </div>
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