package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.CommandeException;
import model.UserException;
import service.ServiceComptable;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;


@WebServlet("/CommandeServlet")
public class CommandeServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private final ServiceComptable serviceComptable = new ServiceComptable();

    public CommandeServlet() {
        super();
    }


	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String action = request.getParameter("action");
		if(action == null) {
				action = "list";
		}
		switch(action){
			case "modifier":{
				int idCommande =Integer.parseInt(request.getParameter("idCommande"));
				
				break;
			}
			case "list":
		
			default:{
				try {
					Map<Integer, Map<String, String>> commandeAvecUser = serviceComptable.trouverTous();
					request.setAttribute("commandeAvecUser", commandeAvecUser);
					request.getRequestDispatcher("/commande.jsp").forward(request,response);	
					
				} catch (SQLException e) {
					e.printStackTrace();
				} catch (CommandeException e) {
					e.printStackTrace();
				} catch (UserException e) {
					e.printStackTrace();
				}
			}
		}
		
	}


	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
	}

}
