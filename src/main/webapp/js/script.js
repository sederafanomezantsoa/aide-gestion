fetch("fichierHtml/header.html")
    .then(reponse => reponse.text())
    .then(html => {
        document.getElementById('index-header').innerHTML=html;
    })
    .catch(error => console.error(error));
fetch("fichierHtml/footer.html")
    .then(reponse => reponse.text())
    .then(html=>{
        document.querySelector("#index-footer").innerHTML=html;
    })
    .catch(error => console.error(error));

/*async function getProducts() {
    const reponse = await fetch("http://localhost:3000/products/allProducts");
    const resultat = await reponse.json();
    return resultat;
};
async function  afficherProducts(){
    const products = await getProducts();
    const containerCollection = document.querySelector("#container-collection");
    console.log(products);
    products.forEach(element => {
        containerCollection.innerHTML += 
        `<div class="item "> 
            <div id="i-${element.id}" class=""> 
                <h1 style="text-align: center;">${element.name}</h3>
                <div class="center">
                    <img src=${element.image} alt="">
                </div>
                <div class="center-betwen details">
                    <div>
                        <p class="stock">12</p>
                        <div class="btn-choix">
                            <p >3K</p>
                            <button class="btn-taille" onclick="getP()">M</button>
                        </div>
                    </div>
                    <div>
                        <p class="stock">15</p>
                        <div class="btn-choix">
                            <p c>3K</p>
                            <button class="btn-taille">L</button>
                        </div>

                    </div>
                    <div>
                        <p class="stock">9</p>
                        <div class="btn-choix">
                            <p >3.3K</p>
                            <button class="btn-taille">XL</button>
                        </div>
                    </div>
                    <div>
                        <p class="stock">5</p>
                        <div class="btn-choix">         
                            <p >3.5K</p>
                            <button class="btn-taille">XXL</button>                                
                        </div> 
                    </div>
                </div>
                <a style="text-align: center;" class="ajouter-pannier btn-details" id="b-${element.id}" onclick="btnDetailClique(this)">Je veux l'acheter</a>
            </div> 
            <form method="GET" class="confirmer" id="c-${element.id}">
                <h3 id="name-${element.id}">model : ${element.name} </h3>
                <input type="hidden" name="name" value="${element.name}">
                <br>
                <h3>voici le STOCK :</h3>
                <br>
                <div class="commande">
                    <div>
                        <p style="margin: 3px;">Taille</p>
                        <p style="margin: 3px;">M</p>
                        <p style="margin: 3px;">L</p>
                        <p style="margin: 3px;">XL</p>
                        <p style="margin: 3px;">XXL</p>
                    </div>
                    <div>
                        <p>Noir</p>
                        <p>20</p>
                        <p>20</p>
                        <p>20</p>
                        <p>20</p>
                    </div>
                    <div>
                        <p>Blanc</p>
                        <p>25</p>
                        <p>25</p>
                        <p>25</p>
                        <p>25</p>
                    </div>
                    <div>
                        <p>Rouile</p>
                        <p>25</p>
                        <p>25</p>
                        <p>25</p>
                        <p>25</p>
                    </div>
                    <div>
                        <p>Gris</p>
                        <p>2</p>
                        <p>25</p>
                        <p>25</p>
                        <p>25</p>
                    </div>
                </div>
                <br>
                <h3>Ajouter les details :</h3>
                <br>
                <div class="commande" id="commande-${element.id}">
                    <div>
                        <p style="margin: 3px;">Taille</p>
                        <p style="margin: 3px;">M</p>
                        <p style="margin: 3px;">L</p>
                        <p style="margin: 3px;">XL</p>
                        <p style="margin: 3px;">XXL</p>
                    </div>
                    <div class="colors">
                        <p>Noir</p>
                        <p><input type="number" ></p>
                        <p><input type="number" ></p>
                        <p><input type="number" ></p>
                        <p><input type="number" ></p>
                    </div>
                    <div class="colors">
                        <p>Blanc</p>
                        <p><input type="number"></p>
                        <p><input type="number"></p>
                        <p><input type="number"></p>
                        <p><input type="number"></p>
                    </div>
                    <div class="colors">
                        <p>Rouile</p>
                        <p><input type="number"></p>
                        <p><input type="number"></p>
                        <p><input type="number"></p>
                        <p><input type="number"></p>
                    </div>
                    <div class="colors">
                        <p>Gris</p>
                        <p><input type="number"></p>
                        <p><input type="number"></p>
                        <p><input type="number"></p>
                        <p><input type="number"></p>
                    </div>
                </div>
                <div style="display:flex">
                    <a style="text-align: center;" class="ajouter-pannier" id="b-${element.id}" onclick="retourDetail(this)">Retour</a>
                    <button  type="submit" style="text-align: center;border:none" class="ajouter-pannier DetailsConfirme" id="Ok-${element.id}">Confirmer</button>
            </form>
        </div>`
    });
    AttachFormListenner();//mila antsoina ato le fonctiom mampiditra le listenner.
    //asynchronne mantsy ty ko
};
afficherProducts();*/

function btnDetailClique(e){
    let id=e.id.slice(2);
    console.log(id);
    const itemID="i-"+id;
    const confirmerID ="c-"+id;
    const item = document.querySelector("#"+itemID);
    const confirmer = document.getElementById(confirmerID);
    if(item)
    {
        item.classList.toggle("inactive");
    }
    if(confirmer){
        confirmer.classList.toggle("active");
    }
}
function retourDetail(e){
    let id=e.id.slice(2);
    console.log(id);
    const itemID="i-"+id;
    const confirmerID ="c-"+id;
    const item = document.querySelector("#"+itemID);
    const confirmer = document.getElementById(confirmerID);
    if(item)
    {
        item.classList.toggle("inactive");
    }
    if(confirmer){
        confirmer.classList.toggle("active");
    }
}

// function AjouterPannier(event){
//     let id = event.id.slice(2);
//     let btnAjouterPannier = document.querySelector("Ok-"+id);
//     btnAjouterPannier.addEventListener("click",()=>{
        
//     });
// }
//const forms = document.getElementsByClassName("confirmer");
//console.log(forms);
// Array.from(forms).forEach(form => {
//     form.addEventListener("submit",(event)=>{
//         event.preventDefault();
//         const formData = new FormData(form);
//         const name = formData.get("name");
        
//         console.log(name);
//         // const name = document.querySelector("[name='name']").value;
//         // console.log(name);
//     });
// });

function AttachFormListenner(){
    const forms = document.getElementsByClassName("confirmer");
    Array.from(forms).forEach(form => {
        form.addEventListener("submit",(event)=>{
            event.preventDefault();//mi-recharge auto vao hadino
            const modelName = form.querySelector('input[name="name"]').value;
            const DivColors = form.querySelectorAll(".colors");
            const sizes = ['M','L','XL','XXL'];
            let commandeItems=[];
            DivColors.forEach(div=>{
                const colorName = div.querySelector("p:first-child").textContent;
                const inputs = div.querySelectorAll("input[type='number']");
                
                inputs.forEach((input,index)=>{
                    if(parseInt(input.value)>0)
                    {
                        commandeItems.push({
                            model:modelName,
                            color:colorName,
                            size:sizes[index],
                            quantity:parseInt(input.value)
                        });
                    }
                });
            });
            console.log(commandeItems);
            if(commandeItems.length == 0){
                alert("ATTENTION, veuillez choisir au moins une taille");
                return;
            }

            envoyerDetails("http://localhost:3000/api/panier/commande",{"commande" : commandeItems})
            .then(reponse=>{
                if(reponse.message ==="OK"){
                    console.log("OKOKOK");
                }
            });
//     const DivColors = form.querySelectorAll(".color");
//     const modelName = formData.get("name");
//     const sizes = ['M','L','XL','XXL'];
//     let result ={};
//     let quantities={};
//     result={modelName,quantities};  
//     colorsDivs.forEach(div=>{
//         const colorName = div.querySelector("p:first-child").textContent.trim();
//         const inputs = div.querySelectorAll("input[type='number']");
//         quantities[colorName]={};
//         inputs.forEach((input,i) =>{
//             const size=sizes[i];
//             const valeur = parseInt(input.value) || 0;
//             quantities[colorName][size] = valeur;
//         });
//     });


//     Object.entries(result.quantities).forEach(([couleur,tailles])=>{
//         Object.entries(tailles).forEach(([taille,quantity])=>{
//             if(quantity>0)
//             {
                
//             }
//         });
//     });
        });
    });
};

// function getDetails(event,idProduct){
//     if (event) event.preventDefault();
//     const form = document.querySelector('#'+idProduct);
//     const modelName=form.querySelector("h3").textContent;
//     const colorsDivs = form.querySelectorAll('.colors');
//     const sizes = ['M','L','XL','XXL'];
//     let result ={};
//     let quantities={};

//     colorsDivs.forEach(div=>{
//         const colorName = div.querySelector("p:first-child").textContent.trim();
//         const inputs = div.querySelectorAll("input[type='number']");
//         quantities[colorName]={};
//         inputs.forEach((input,i) =>{
//             const size=sizes[i];
//             const valeur = parseInt(input.value) || 0;
//             quantities[colorName][size] = valeur;
//         });
//     });
//     let commande={};
//     Object.entries(result.quantities).forEach(([couleur,tailles])=>{
//         Object.entries(tailles).forEach(([taille,quantity])=>{
//                     if(quantity>0)
//                     {
//                         commande ={"model":result.modelName,"couleur":couleur,"taille":taille,"quantité":quantity};
//                         console.log(commande);
//                     }

//                 });
//             });    
//     result={modelName,quantities};   
//     return result;
// };
/*
async function envoyerDetails(link,JSONdata){
    try{
        const reponse = await fetch(link,{
            method:"POST",
            headers:{"content-type":'application/json'},
            body:JSON.stringify(JSONdata)
        });
        const resultat = await reponse.json();
        return resultat;
    }
    catch(err){
        console.error(`erreur lors de l' envoie du fichier : ${err}`)
    }

}
async function getDetailsPannier(){
    const reponse = await fetch("http://localhost:3000/api/panier/afficher",{
        method:"GET",
        credentials:"include"
    });
    const panier = reponse.json();
}*/