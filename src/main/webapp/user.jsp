<%@page import="model.User"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@page import="model.Commande" %>
<%@page import="model.Details"  %>

<%@page import="service.*"%>

<%@page import="java.util.List" %>
<%@page import="java.util.ArrayList"%>
<% 
ServiceUtilisateur servUtilisateur = new ServiceUtilisateur();
List<User> users = servUtilisateur.listAllUser();
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Livraison</title>
</head>
<body>
	<h1>Liste des utilisateurs</h1>
	<table>
		<thead>
			<tr>
				<td>Nom & email</td>
				<td>Status</td>
				<td>Nombre des commandes</td>
				<td>Profit total</td>
				<td>Actions</td>
			</tr>
		</thead>
		<tbody>
		<%for(User u:users){
			if(u.getRole().equals("client")){%>
				<tr>
					<td><%=u.getNom()%><br><%=u.getEmail() %> </td>
					<td><%=u.getStatus()%> </td>
					<td>0</td>
					<td>0</td>
					<td><a>🖊️</a></td>
				</tr>
			<%}%>
		<%}%>
		</tbody>
	</table>
</body>
</html>