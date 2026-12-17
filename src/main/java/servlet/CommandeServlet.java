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
				HttpSession session = request.getSession();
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
					if(request.getParameter("idDetailsActif") != null) {
						idDetailsActif =  Integer.parseInt(request.getParameter("idDetailsActif"));
					}
					Details detail = serviceComptable.trouverDetail(idDetailsActif);
					tailleDispoPourCeCouleur = serviceStock.getTailleDispoPourCouleur(detail.getCouleur());
					List<Marque> marqueDispo = serviceStock.getMarquesDispo();
					List<Stock>stockDispo = serviceStock.getStock(detail.getCouleur(),detail.getTaille(), 1);
					request.setAttribute("tailleDispoPourCeCouleur", tailleDispoPourCeCouleur);
					request.setAttribute("etape",etape);
					request.setAttribute("user", user);
					request.setAttribute("commande", com);
					request.setAttribute("details", details);
					request.setAttribute("idDetailsActif", idDetailsActif);
					request.setAttribute("marqueDispo",marqueDispo);
					request.setAttribute("stockDispo", stockDispo.getFirst().getNombre());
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
					// TODO Auto-generated catch block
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
			case "list":
			
			default:{
				request.setAttribute("commandeAvecUser", commandeAvecUser);
				request.getRequestDispatcher("/commande.jsp").forward(request,response);	
			}
		}
		
	}
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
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
