<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Connexion — Back-office</title>
<style>
    body { font-family: sans-serif; background:#f4f4f4; }
    .login-box {
        width: 340px; margin: 80px auto; padding: 25px;
        background: #fff; border: 1px solid #ccc; border-radius: 6px;
        box-shadow: 0 2px 6px rgba(0,0,0,.1);
    }
    .login-box h1 { text-align:center; margin-top:0; font-size:20px; }
    .login-box .sub { text-align:center; color:#666; font-size:13px; margin-bottom:15px; }
    .login-box label { display:block; margin-top:10px; font-weight:bold; }
    .login-box input { width:100%; padding:8px; margin-top:4px; box-sizing:border-box; }
    .login-box button {
        width:100%; padding:10px; margin-top:18px;
        background:#2563eb; color:#fff; border:none; border-radius:4px;
        cursor:pointer; font-size:15px;
    }
    .login-box button:hover { background:#1e4fc4; }
    .erreur { color:#c00; text-align:center; font-weight:bold; margin-bottom:10px; }
</style>
</head>
<body>

<div class="login-box">
    <h1>Back-office</h1>
    <p class="sub">Réservé aux administrateurs et assistants</p>

    <c:if test="${not empty erreur}">
        <p class="erreur"><c:out value="${erreur}"/></p>
        <c:remove var="erreur" scope="request"/>
    </c:if>

    <form action="${pageContext.request.contextPath}/LoginServlet" method="post">
        <label for="email">Email</label>
        <input type="email" id="email" name="email" required autofocus autocomplete="username">

        <label for="pass">Mot de passe</label>
        <input type="password" id="pass" name="pass" required autocomplete="current-password">

        <button type="submit">Se connecter</button>
    </form>
</div>

</body>
</html>