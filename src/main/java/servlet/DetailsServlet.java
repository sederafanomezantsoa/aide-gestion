package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.*;
import model.DetailsException;
import service.ServiceComptable;
import service.ServiceStock;
import service.ServiceStockException;
import service.ServiceUtilisateur;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/DetailsServlet")
public class DetailsServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private final ServiceComptable serviceComptable = new ServiceComptable();
	private final ServiceUtilisateur userService = new ServiceUtilisateur();
	private final ServiceStock serviceStock = new ServiceStock();
       
    public DetailsServlet() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String action = request.getParameter("action");
		if(action==null) {
			action = "list";
		}
		switch (action) {
			case "list":
			
			case "modificationActive":{
				String idDetailsStr= request.getParameter("idDetails");
				if(idDetailsStr==null) {
					request.getRequestDispatcher("/CommandeServlet");
				}
				try {
					Details details = serviceComptable.trouverDetail(Integer.parseInt(idDetailsStr));	
					List<String>couleurDispo= serviceStock.getCouleurDispo();
					request.setAttribute("idDetailsActif",Integer.parseInt(idDetailsStr));
					request.setAttribute("couleurDispo", couleurDispo);
					request.setAttribute("etape",1);
					request.getRequestDispatcher("/CommandeServlet?action=modifier&idCommande="+details.getIdCommande()).forward(request, response);
				} catch (NumberFormatException | SQLException | DetailsException e) {
					e.printStackTrace();					
				} catch (ServiceStockException e) {
					e.printStackTrace();
				}
				
			}
		}
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String action = request.getParameter("action");
		if(action==null) {
			action = "rien";
		}
		switch (action){
			case "rien":
			case "modifierCouleur" :{
				String idDetailsStr = request.getParameter("idDetails");
				String couleur = request.getParameter("nouveauCouleur");
				if(idDetailsStr==null||couleur==null) {
					response.sendRedirect(request.getContextPath() + "/CommandeServlet");
	                return;
				}
				try {
					Details detail = serviceComptable.trouverDetail(Integer.parseInt(idDetailsStr));

					response.sendRedirect(request.getContextPath()
					    + "/CommandeServlet?action=modifier"
					    + "&idCommande=" + detail.getIdCommande()
					    + "&idDetails=" + idDetailsStr
					    + "&etape=2"
					    + "&couleur=" + couleur);
					return;
					
				} catch (SQLException e) {
					e.printStackTrace();
				} catch (NumberFormatException e) {
					e.printStackTrace();
				} catch (DetailsException e) {
					e.printStackTrace();
				}
				break;
			}
			default:{
				
			}
		}
	}

}
