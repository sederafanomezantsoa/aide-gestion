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
			case "modifierCouleur" :{
				String idDetailsStr = request.getParameter("idDetails");
				if(idDetailsStr==null) {
					request.getRequestDispatcher("/CommandeServlet");
				}
				
				try {
					Details details = serviceComptable.trouverDetail(Integer.parseInt(idDetailsStr));
					List<Stock> stockDispo = serviceStock.getStock(details.getCouleur(),"all", 1);
					request.setAttribute("stockDispo", stockDispo);
					request.setAttribute("etape",2);
					request.getRequestDispatcher("/CommandeServlet?action=modifier&idCommande"+details.getIdCommande()).forward(request, response);
					
				} catch (ServiceStockException | SQLException e) {
					e.printStackTrace();
				} catch (NumberFormatException | DetailsException e) {
					e.printStackTrace();
				}
				break;
			}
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
		doGet(request, response);
	}

}
