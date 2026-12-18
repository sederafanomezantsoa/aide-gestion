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
    <header id="index-header"></header>
    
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