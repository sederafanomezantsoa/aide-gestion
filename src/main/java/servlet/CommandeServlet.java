package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Commande;
import model.CommandeException;
import model.Details;
import model.DetailsException;
import model.Marque;
import model.Stock;
import model.User;
import model.UserException;
import service.ServiceComptable;
import service.ServiceComptableException;
import service.ServiceStock;
import service.ServiceStockException;
import service.ServiceUtilisateur;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@WebServlet("/CommandeServlet")
public class CommandeServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private final ServiceComptable serviceComptable = new ServiceComptable();
	private final ServiceUtilisateur userService = new ServiceUtilisateur();
	private final ServiceStock serviceStock = new ServiceStock();
	private Map<Integer, Map<String, String>> commandeAvecUser ;

    public CommandeServlet() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		this.setCommandeAvecUser();
		String action = request.getParameter("action");
		if(action == null) {
				action = "list";
		}
		switch(action){
			case "modifier":{
				List<String>tailleDispoPourCeCouleur = new ArrayList<>();
				int idCommande =Integer.parseInt(request.getParameter("idCommande"));
				String etapeStr = request.getParameter("etape");
				int etape;
				if(etapeStr == null) {
					etape =0; 
				}else {
					etape = Integer.parseInt(etapeStr);
				}
				Map<String, String> commande = commandeAvecUser.get(idCommande);
				int idUser = Integer.parseInt(commande.get("idUser"));
				try {
					Commande com = serviceComptable.trouverCommandeParId(idCommande);
					User user = userService.trouverParId(idUser);
					List<Details> details = serviceComptable.trouverDetaisDuCommande(idCommande);
					int idDetailsActif=0;
					List<Stock>stockDispo=null;
					Details detail=null;
					if(request.getParameter("idDetailsActif") != null) {
						idDetailsActif =  Integer.parseInt(request.getParameter("idDetailsActif"));
						detail = serviceComptable.trouverDetail(idDetailsActif);
						tailleDispoPourCeCouleur = serviceStock.getTailleDispoPourCouleur(detail.getCouleur());
						stockDispo = serviceStock.getStock(detail.getCouleur(),detail.getTaille(), 1);
						request.setAttribute("stockDispo", stockDispo.getFirst().getNombre());
						
					}
					
				
					
					List<Marque> marqueDispo = serviceStock.getMarquesDispo();
					
					request.setAttribute("tailleDispoPourCeCouleur", tailleDispoPourCeCouleur);
					request.setAttribute("etape",etape);
					request.setAttribute("user", user);
					request.setAttribute("commande", com);
					request.setAttribute("details", details);
					request.setAttribute("idDetailsActif", idDetailsActif);
					request.setAttribute("marqueDispo",marqueDispo);
					
					request.getRequestDispatcher("/modifierCommande.jsp").forward(request, response);
				} catch (ServiceComptableException e) {
					e.printStackTrace();
				} catch (SQLException e) {
					e.printStackTrace();
				} catch (CommandeException e) {
					e.printStackTrace();
				} catch (UserException e) {
					e.printStackTrace();
				} catch (DetailsException e) {
					e.printStackTrace();
				} catch (ServiceStockException e) {
					e.printStackTrace();
				}
				break;
			}
			case "details":{
				int idCommande =Integer.parseInt(request.getParameter("idCommande"));
				Map<String, String> commande = commandeAvecUser.get(idCommande);
				request.setAttribute("commande", commande);
				request.getRequestDispatcher("/details.jsp").forward(request, response);
				break;
			}
			case "selectionner":{
				int idClient = 0;
				if(request.getParameter("id") != null) {
					idClient=Integer.parseInt(request.getParameter("id")); 
					try {
						User u = userService.trouverParId(idClient);
						request.setAttribute("etape", 2);						
						request.setAttribute("userICommande", u);
						request.setAttribute("userSelectione", "ok");
						request.getRequestDispatcher("/commande.jsp").forward(request, response);
					} catch (SQLException | UserException e) {
						e.printStackTrace();
					}
				}
				break;
			}
			case "plusDetails": {
			    HttpSession session = request.getSession();
			    @SuppressWarnings("unchecked")
				Map<Integer, List<String>> details = 
			        (Map<Integer, List<String>>) session.getAttribute("details");
			    if (details == null) {
			        details = new HashMap<>();
			        session.setAttribute("details", details);
			    }

			    String couleur = request.getParameter("couleur");
			    String taille  = request.getParameter("taille");
			    String marque  = request.getParameter("marque");
			    String nombre  = request.getParameter("nombre");

			    if (couleur != null && taille != null && marque != null && nombre != null
			            && !couleur.isBlank() && !taille.isBlank() 
			            && !marque.isBlank() && !nombre.isBlank()) {

			        int numero = details.size() + 1;

			        List<String> detail = new ArrayList<>();
			        detail.add(couleur);
			        detail.add(taille);
			        detail.add(marque);
			        detail.add(nombre);

			        details.put(numero, detail);
			        session.setAttribute("details", details);
			    }

			    request.getRequestDispatcher("/commande.jsp").forward(request, response);
			    break;
			}
			case "list":
			
			default:{
				request.setAttribute("nombreDetails", 1);
				request.setAttribute("commandeAvecUser", commandeAvecUser);
				request.getRequestDispatcher("/commande.jsp").forward(request,response);	
			}
		}
		
		
	}
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String action = request.getParameter("action");
		if(action == null) {
			action="rien";
		}
		switch (action) {
		case "rien":
		case "ajouterCommande":{
			
		}
		
		default:
		}
	}
	public void setCommandeAvecUser() {
		Map<Integer, Map<String, String>> commandeAvecUser = new HashMap<>();
		try {
			commandeAvecUser = serviceComptable.trouverTous();
		} catch (SQLException e) {
			e.printStackTrace();
		} catch (CommandeException e) {
		} catch (UserException e) {
			e.printStackTrace();
		}
		this.commandeAvecUser = commandeAvecUser;
	}

}
