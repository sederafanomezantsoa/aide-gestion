<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Bienvenue chez vesti' hommes et minis</title>
    <link rel="stylesheet" href="css/style.css">
    <link rel="stylesheet" href="css/header.css">
    <link rel="stylesheet" href="css/footer.css">
    <link rel="stylesheet" href="css/dashboard.css">
</head>
<body>
    <header id="index-header">
    	<div class="admin-container big-screen">
            <div class="administration">
                <nav id="nav-0">
                    <a href="<%= request.getContextPath() %>/CommandeServlet" class="sing-in-client" id="sing-in-client-1">Se connecter</a>
                </nav>
            </div>
        </div>  
        <div class="container">
            <div class="container-1">
                <img src="img/logo_vesti_hommes_minis.png" alt="" class="mini-logo">
                <h2 class="big-screen">Vesti' Hommes et Minis</h2>
                <h3 class="small-screen">Vesti' Hommes et Minis</h3>
            </div>
            <nav class="big-screen" id="nav-1">
                <a href="#index-main">Accueil</a>
                <a href="#collection">Collections</a>
                <a href="#index-footer">A propos</a>
                <a href="#index-footer">Contact</a>
                <a href=""><img src="img/pannier.png" alt="" style="height: 30px;"></a>
            </nav>
            <div class="small-screen">
                <table class="icone-menu">
                    <tr><td><div class="full-separator accent" style="width: 20px"></div></td></tr>
                    <tr><td><div class="full-separator accent" style="width: 20px"></div></td></tr>
                    <tr><td><div class="full-separator accent" style="width: 20px"></div></td></tr>
                </table>
            </div>
        </div>
        <div class="full-separator"></div>
    
    </header>
    
    <main id="index-main">
        <section id="index-accueil">
            <div class="container" id="container-presentation">
                <div id="presentation">
                    <table>
                        <tr>
                            <td><div class="full-separator accent" style="width: 20px"></div></td>
                            <td><p style="color: white;">Bienvenue chez</p></td>
                        </tr>
                    </table>
                    <br><br>
                    <h1 style="color: white;">VESTI' HOMMES <br>ET <br>MINIS</h1>
                    <br>
                    <h1 style="color: #e6c822;">Le style masculin simple et élégant</h1>
                    <br><br>
                    <h3 style="color: white;">Des vetements pensés pour votre quotidien,<br>conçue avec soin et passion.</h3>
                    <br>
                    <br>
                    <table class="big-link">
                        <tr>
                            <td><div class="full-separator accent" style="width: 20px"></div></td>
                            <td><a href="#collection" class="voir-colection lien-claire big-link" >Decouvrir notre collection</a></td>
                            <td><div class="full-separator accent" style="width: 20px"></div></td>
                        </tr>
                    </table>
                </div>
            </div>
        <div class="full-separator"></div>
        </section>
        <section id="collection">
            <br>
                <div id="container-collection" style="position: relative;">
                    </div>
                        <!--place pour les collections-->
                    </div>
                </div>
        </section> 
        <section id="pannier">
            
        </section>       
    </main>    
    
    
    <footer id="index-footer"></footer>
    <script src="js/script.js"></script>
    <script>
		window.CTX = '${pageContext.request.contextPath}';
	</script>
<script src="js/header.js"></script>
</body>
</html> 