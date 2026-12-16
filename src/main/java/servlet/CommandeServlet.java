package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Commande;
import model.CommandeException;
import model.Details;
import model.DetailsException;
import model.User;
import model.UserException;
import service.ServiceComptable;
import service.ServiceComptableException;
import service.ServiceStock;
import service.ServiceUtilisateur;

import java.io.IOException;
import java.sql.SQLException;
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
				int idCommande =Integer.parseInt(request.getParameter("idCommande"));
				String etape = request.getParameter("etape");
				Map<String, String> commande = commandeAvecUser.get(idCommande);
				int idUser = Integer.parseInt(commande.get("idUser"));
				try {
					Commande com = serviceComptable.trouverCommandeParId(idCommande);
					User user = userService.trouverParId(idUser);
					List<Details> details = serviceComptable.trouverDetaisDuCommande(idCommande);
					request.setAttribute("user", user);
					request.setAttribute("commande", com);
					request.setAttribute("details", details);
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
