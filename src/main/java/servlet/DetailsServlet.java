package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.*;
import model.DetailsException;
import service.ServiceComptable;
import service.ServiceStock;
import service.ServiceStockException;
import service.ServiceUtilisateur;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
					idDetailsStr = request.getParameter("idDetailsStr");
					if(idDetailsStr==null) {
						break;
					}
				}
				try {
					Details details = serviceComptable.trouverDetail(Integer.parseInt(idDetailsStr));	
					List<String>couleurDispo= serviceStock.getCouleurDispo();
					request.setAttribute("idDetailsActif",Integer.parseInt(idDetailsStr));
					request.setAttribute("couleurDispo", couleurDispo);
					request.getRequestDispatcher("/CommandeServlet?action=modifier&idCommande="+details.getIdCommande()+"&idDetailsActif="+idDetailsStr+"&etape=1").forward(request, response);
				} catch (NumberFormatException | SQLException | DetailsException e) {
					e.printStackTrace();					
				} catch (ServiceStockException e) {
					e.printStackTrace();
				}
				
			}
		}
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession(); 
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
					detail.setCouleur(couleur);
					serviceComptable.modifierDetail(detail);
					response.sendRedirect(request.getContextPath()
					    + "/CommandeServlet?action=modifier"
					    + "&idCommande=" + detail.getIdCommande()
					    + "&idDetailsActif=" + idDetailsStr
					    + "&etape=2");
						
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
			case "modifierTaille":{
				String idDetailsStr = request.getParameter("idDetailsActif");
				String taille = request.getParameter("nouveauTaille");
				if((taille != null) && idDetailsStr != null) {
					int idDetailsActif = Integer.parseInt(idDetailsStr);					
					try {
						Details detail = serviceComptable.trouverDetail(idDetailsActif);
						detail.setTaille(taille);
						response.sendRedirect(request.getContextPath()
							    + "/CommandeServlet?action=modifier"
							    + "&idCommande=" + detail.getIdCommande()
							    + "&idDetailsActif=" + idDetailsStr
							    + "&etape=3");
					} catch (SQLException | DetailsException e) {
						e.printStackTrace();
					}
					
				}
				break;
				
			}
			case "modifierMarque":{
				String idDetailsStr = request.getParameter("idDetailsActif");
				String marque = request.getParameter("nouveauMarque");
				if((marque != null) && idDetailsStr != null) {
					int idDetailsActif = Integer.parseInt(idDetailsStr);					
					try {
						Details detail = serviceComptable.trouverDetail(idDetailsActif);
						detail.setMarque(marque);
						serviceComptable.modifierDetail(detail);
						response.sendRedirect(request.getContextPath()
							    + "/CommandeServlet?action=modifier"
							    + "&idCommande=" + detail.getIdCommande()
							    + "&idDetailsActif=" + idDetailsStr
							    + "&etape=4");
					} catch (SQLException | DetailsException e) {
						e.printStackTrace();
					}
					
				}
				break;
			}
			case "modifierNombre":{
				String idDetailsStr = request.getParameter("idDetailsActif");
				String nombre = request.getParameter("nombre");
				if((nombre != null) && idDetailsStr != null) {
					int idDetailsActif = Integer.parseInt(idDetailsStr);					
					try {
						Details detail = serviceComptable.trouverDetail(idDetailsActif);
						detail.setNombre(Integer.parseInt(nombre));
						response.sendRedirect(request.getContextPath()
							    + "/CommandeServlet?action=modifier"
							    + "&idCommande=" + detail.getIdCommande()
							    + "&idDetailsActif=" + idDetailsStr
							    + "&etape=5");
					} catch (SQLException | DetailsException e) {
						e.printStackTrace();
					}
					
				}
				break;
			}
			case "plusDetails":{
				String couleur = request.getParameter("couleur");
				String taille = request.getParameter("taille");
				String marque = request.getParameter("marque");
				String nombre = request.getParameter("nombre");
				if((couleur != null)&&(taille != null)&&(marque != null)&&(nombre != null)) {

					response.sendRedirect(request.getContextPath()
							+"/CommandeServlet?action=plusDetails"
							+"&couleur="+couleur
							+"&taille="+taille
							+"&marque="+marque
							+"&nombre="+nombre
							);
				}
				break;
			}
			default:{
				
			}
		}
	}

}
