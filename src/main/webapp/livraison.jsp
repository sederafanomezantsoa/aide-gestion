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
<style>
    table { border-collapse: collapse; width: 100%; margin-top: 10px; }
    th, td { border: 1px solid #ccc; padding: 6px; vertical-align: middle; }
    th { background: #f0f0f0; }
    .btn { padding: 4px 8px; cursor: pointer; border-radius: 3px; }
    .btn-ok { background: #d4edda; border: 1px solid #28a745; }
    .btn-ko { background: #f8d7da; border: 1px solid #dc3545; }
    .btn-wait { background: #fff3cd; border: 1px solid #ffc107; }
    .inline { display: inline-block; margin: 2px 0; }
    tr.attente { background: #fffbea; }
    tr.Ok      { background: #f0fff4; }
    tr.annule  { background: #fdf0f0; color: #888; }
    .badge { padding: 2px 6px; border-radius: 10px; font-size: 12px; }
    .badge-attente { background: #ffc107; color: #333; }
    .badge-Ok      { background: #28a745; color: white; }
    .badge-annule  { background: #6c757d; color: white; }
</style>
</head>
<body>

<div style="text-align:right; padding:5px; border-bottom:1px solid #ccc; margin-bottom:10px;">
    Connecté : <strong><c:out value="${sessionScope.userConnecte.nom}"/></strong>
    (<c:out value="${sessionScope.userConnecte.role}"/>)
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/CommandeServlet">Commandes</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/UserServlet">Utilisateurs</a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/LivraisonServlet"><strong>Livraisons</strong></a>
    &nbsp;|&nbsp;
    <a href="${pageContext.request.contextPath}/LogoutServlet">Déconnexion</a>
</div>

<h1>Livraisons</h1>

<c:if test="${not empty erreur}">
    <p style="color:red;"><c:out value="${erreur}"/></p>
</c:if>

<p>
    <strong>${nbAttente}</strong> en attente |
    <strong>${nbAutres}</strong> traitées |
    Total : <strong>${livraisons.size()}</strong>
</p>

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
                        <small><c:out value="${v['emailClient']}"/></small>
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
                                   value="${v['frais']}" required style="width:80px;">
                            <button type="submit" name="action" value="modifierFrais"
                                    class="btn">💾</button>
                        </form>
                    </td>
                    <td><c:out value="${v['total']}"/> Ar</td>
                    <td><span class="badge badge-${v['statut']}"><c:out value="${v['statut']}"/></span></td>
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

</body>
</html>