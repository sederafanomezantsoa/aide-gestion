<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
      <%@	taglib prefix="c" uri= "jakarta.tags.core" %>
    
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>modifier</title>
</head>
<body>
	<h1>Modifier ce commande</h1>
	<form action="${pageContext.request.contextPath}/CommandeServlet">
		<label for=""></label>
		<label for=""></label>
		<label for=""></label>
		<label for=""></label>
		<label for=""></label>
		<label for=""></label>
		<label for=""></label>
		<label for=""></label>
		<label for=""></label>
		<label for=""></label>
	
	<p><c:out value="${user.getIdUser()}"></c:out></p>
		<p><c:out value="${commande.getIdCommande()}"></c:out></p>
	</form>
</body>
</html>