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
<title>Livraisons</title>
<link rel="stylesheet" href="css/livraison.css">
</head>
<body>

<!-- ============ EN-TÊTE ============ -->
<div class="topbar">
    Connecté : <strong><c:out value="${sessionScope.userConnecte.nom}"/></strong>
    (<c:out value="${sessionScope.userConnecte.role}"/>)
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/CommandeServlet">Commandes</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/UserServlet">Utilisateurs</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/LivraisonServlet" class="active">Livraisons</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/StockServlet">Stock</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/LogoutServlet">Déconnexion</a>
</div>

<h1>Livraisons</h1>

<c:if test="${not empty erreur}">
    <div class="flash-err"><c:out value="${erreur}"/></div>
</c:if>

<!-- ============ SYNTHÈSE ============ -->
<div class="summary-strip">
    <div class="summary-card attente">
        <div class="label">En attente</div>
        <div class="value">${nbAttente}</div>
    </div>
    <div class="summary-card traitee">
        <div class="label">Traitées</div>
        <div class="value">${nbAutres}</div>
    </div>
    <div class="summary-card total">
        <div class="label">Total</div>
        <div class="value">${livraisons.size()}</div>
    </div>
</div>

<!-- ============ TABLE ============ -->
<div class="card-box">
<c:choose>
    <c:when test="${empty livraisons}">
        <p>Aucune livraison enregistrée.</p>
    </c:when>
    <c:otherwise>
        <table>
            <thead>
                <tr>
                    <th>N°</th>
                    <th>Cmd #</th>
                    <th>Client</th>
                    <th>Lieu</th>
                    <th>Date cmd</th>
                    <th>Date livraison</th>
                    <th>Frais</th>
                    <th>Total</th>
                    <th>Statut</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
            <c:forEach var="v" items="${livraisons}">
                <c:set var="cls" value="${v['statut'] == 'attente' ? 'attente' : (v['statut'] == 'Ok' ? 'Ok' : 'annule')}"/>
                <tr class="${cls}">
                    <td><c:out value="${v['idLivraison']}"/></td>
                    <td>#<c:out value="${v['idCommande']}"/></td>
                    <td>
                        <c:out value="${v['nomClient']}"/><br>
                        <small style="color:#6b6b66;"><c:out value="${v['emailClient']}"/></small>
                    </td>
                    <td><c:out value="${v['lieu']}"/></td>
                    <td><c:out value="${v['dateCommande']}"/></td>
                    <td>
                        <form action="${pageContext.request.contextPath}/LivraisonServlet"
                              method="post" class="inline">
                            <input type="hidden" name="idLivraison" value="${v['idLivraison']}">
                            <input type="datetime-local" name="dateLivraison"
                                   value="${v['dateLivraisonLocal']}" required>
                            <button type="submit" name="action" value="modifierDate"
                                    class="btn">📅 Modifier</button>
                        </form>
                    </td>
                    <td>
                        <form action="${pageContext.request.contextPath}/LivraisonServlet"
                              method="post" class="inline">
                            <input type="hidden" name="idLivraison" value="${v['idLivraison']}">
                            <input type="number" name="frais" min="3000" step="100"
                                   value="${v['frais']}" required class="input-num-sm">
                            <button type="submit" name="action" value="modifierFrais"
                                    class="btn">💾</button>
                        </form>
                    </td>
                    <td><c:out value="${v['total']}"/> Ar</td>
                    <td>
                        <span class="badge badge-${cls}">
                            <c:out value="${v['statut']}"/>
                        </span>
                    </td>
                    <td>
                        <form action="${pageContext.request.contextPath}/LivraisonServlet"
                              method="post" class="inline"
                              onsubmit="return confirm('Marquer comme LIVRÉE (statut Ok) ?');">
                            <input type="hidden" name="idLivraison" value="${v['idLivraison']}">
                            <button type="submit" name="action" value="marquerOk"
                                    class="btn btn-ok"
                                    <c:if test="${v['statut'] == 'Ok'}">disabled</c:if>>
                                ✅ Livrée
                            </button>
                        </form>
                        <form action="${pageContext.request.contextPath}/LivraisonServlet"
                              method="post" class="inline"
                              onsubmit="return confirm('ANNULER cette commande ?');">
                            <input type="hidden" name="idLivraison" value="${v['idLivraison']}">
                            <button type="submit" name="action" value="annuler"
                                    class="btn btn-ko"
                                    <c:if test="${v['statut'] == 'annulé'}">disabled</c:if>>
                                ❌ Annulée
                            </button>
                        </form>
                        <c:if test="${v['statut'] != 'attente'}">
                            <form action="${pageContext.request.contextPath}/LivraisonServlet"
                                  method="post" class="inline"
                                  onsubmit="return confirm('Remettre en attente ?');">
                                <input type="hidden" name="idLivraison" value="${v['idLivraison']}">
                                <button type="submit" name="action" value="remettreAttente"
                                        class="btn btn-wait">⏳ Attente</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>
</div>

</body>
</html>