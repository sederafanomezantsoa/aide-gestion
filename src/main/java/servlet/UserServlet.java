package servlet;

import model.User;
import model.UserException;
import service.ServiceUtilisateur;
import service.ServiceUtilisateurException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;



@WebServlet("/UserServlet")
public class UserServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private ServiceUtilisateur userService = new ServiceUtilisateur();
       
    public UserServlet() {
        super();
    }

    @Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	String action = request.getParameter("action");
    	if(action==null) {
    		action="rien";
    	}
		try {
			switch (action) {
			
				case "modifier":{
					if(request.getParameter("id") != null) {
						int id = Integer.parseInt(request.getParameter("id"));
	                    User u = userService.trouverParId(id);
	                    if (u == null) {
	                        response.sendRedirect(request.getContextPath() + "/UserServlet");
	                        return;
	                    }
	                    request.setAttribute("user", u);
	                    request.getRequestDispatcher("/modifierUser.jsp").forward(request, response);
	                    break;
//				case "list":
//                	Map<User,Integer> usersAvecNbCommande = userService.trouverTousAvecNombreCommande();
//                	request.setAttribute("usersAvecNbCommande", usersAvecNbCommande);
//                    request.getRequestDispatcher("/user.jsp").forward(request, response);
//                    break;
					}
				}
				 case "rechercher":{
			        	try {
			        		
			    			String mot = request.getParameter("motRecherche");
			    			if((mot != null )&& !mot.isBlank()){
				    			List<User> users = userService.findUser(mot);
				    			request.setAttribute("usersTrouver", users);
				    			request.getRequestDispatcher("/user.jsp").forward(request, response);
			    			}
			    			else {
			    				response.sendRedirect(request.getContextPath() + "/UserServlet");
			    			}
			    			
			    		} catch (UserException e) {			
			    			e.printStackTrace();
						} catch (ClassNotFoundException e) {
							e.printStackTrace();
						} catch (SQLException e) {
						
							e.printStackTrace();
						}
			        	break;
				 }
				case "rien":
                default:
                	Map<User,Integer> usersAvecNbCommande = userService.trouverTousAvecNombreCommande();
                	request.setAttribute("usersAvecNbCommande", usersAvecNbCommande);
                    request.getRequestDispatcher("/user.jsp").forward(request, response);
                    break;
			}
		} catch (SQLException e) {
		    throw new ServletException(e);
		} catch (UserException e) {
			e.printStackTrace();
		} 	
	}
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	request.setCharacterEncoding("UTF-8");
    	String action = request.getParameter("action");
        if (action == null){
            response.sendRedirect(request.getContextPath() + "/UserServlet");
            return;
        }
        switch(action){
	        case "modifier":
	        {
	        	int idUser =Integer.parseInt(request.getParameter("idUser"));
	            try {
	    			User u = userService.trouverParId(idUser);
	    			String newRole = request.getParameter("role");
	    			String newStatus = request.getParameter("status");
	    			String nom = request.getParameter("nom");
	    			String email = request.getParameter("email");
	    			String contact = request.getParameter("contact");
	    			if(newStatus !=null || newRole != null || nom != null || email != null) {
	    				u.setRole(newRole);
		    			u.setStatus(newStatus);
		    			u.setContact(contact);
		    			u.setEmail(email);
		    			u.setNom(nom);
		    			userService.updateUser(u);
		    			response.sendRedirect(request.getContextPath() + "/UserServlet");
	    			}
	    			else {
	    				throw new UserServletException("erreur dans la modification servlet");
	    			}
	    			
	    		} catch (SQLException | UserException e) {			
	    			e.printStackTrace();
	    		} catch (UserServletException e) {
					e.printStackTrace();
				} catch (ServiceUtilisateurException e) {
					e.printStackTrace();
				}
	            break;
	        }
	        case "supprimer":{
	        	int idUser = Integer.parseInt(request.getParameter("idUser"));
	        	try {
					userService.deleteUser(idUser);
					response.sendRedirect(request.getContextPath() + "/UserServlet");
				} catch (ClassNotFoundException | ServiceUtilisateurException e) {
					e.printStackTrace();
				}
	        	break;
	        	       
			}
	        case "rechercher":{
	    			String mot = request.getParameter("motRecherche");
	    			if((mot != null) && !mot.isBlank()){
		    			response.sendRedirect(request.getContextPath()+"/UserServlet?action=rechercher&motRecherche="+mot);
	    			}
	    			else {
	    				response.sendRedirect(request.getContextPath() + "/UserServlet");
	    			}
	        	break;
	        }
	        case "ajouter":{
	        	try {
	        		
	    			String newRole = request.getParameter("role");
	    			String newStatus = request.getParameter("status");
	    			String nom = request.getParameter("nom");
	    			String email = request.getParameter("email");
	    			String contact = request.getParameter("contact");
	    			User u = new User(nom,contact);
	    			if(newStatus !=null || newRole != null || nom != null || email != null) {
	    				u.setRole(newRole);
		    			u.setStatus(newStatus);
		    			u.setContact(contact);
		    			u.setEmail(email);
		    			u.setNom(nom);
		    			userService.addUser(u);
		    			response.sendRedirect(request.getContextPath() + "/UserServlet");
	    			}
	    			else {
	    				throw new UserServletException("erreur dans la ajouter servlet");
	    			}
	    			
	    		} catch (UserException e) {			
	    			e.printStackTrace();
	    		} catch (UserServletException e) {
					e.printStackTrace();
				} catch (ServiceUtilisateurException e) {
					e.printStackTrace();
				} catch (ClassNotFoundException e) {
					e.printStackTrace();
				} catch (SQLException e) {
				
					e.printStackTrace();
				}
	            break;
	        }
	        default:{
	        	int idUser=0;
	        	if(request.getParameter("idUser") != null) {
		        	idUser = Integer.parseInt(request.getParameter("idUser"));
		            try {
		    			User u = userService.trouverParId(idUser);
		    			String newRole = request.getParameter("role");
		    			String activeOrInactive = request.getParameter("status");
		    			u.setRole(newRole);
		    			u.setStatus(activeOrInactive);
		    			response.sendRedirect(request.getContextPath() + "/UserServlet");
		    		} catch (SQLException | UserException e) {			
		    			e.printStackTrace();
		    		}
	        	}else {
	        		response.sendRedirect(request.getContextPath() + "/UserServlet");
	        	}
	            
	        }
    	}
    }
}
