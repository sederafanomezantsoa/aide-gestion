package servlet;

import dao.Connector;
import dao.StockDAO;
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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/DetailsServlet")
public class DetailsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final ServiceComptable serviceComptable = new ServiceComptable();
    private final ServiceUtilisateur userService  = new ServiceUtilisateur();
    private final ServiceStock serviceStock       = new ServiceStock();

    public DetailsServlet() { super(); }

    /* ---------- GET ---------- */
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "modificationActive": {
                String idDetailsStr = request.getParameter("idDetails");
                if (idDetailsStr == null) idDetailsStr = request.getParameter("idDetailsStr");
                if (idDetailsStr == null) break;
                try {
                    Details details = serviceComptable.trouverDetail(Integer.parseInt(idDetailsStr));
                    List<String> couleurDispo = serviceStock.getCouleurDispo();
                    request.setAttribute("idDetailsActif", Integer.parseInt(idDetailsStr));
                    request.setAttribute("couleurDispo", couleurDispo);
                    request.getRequestDispatcher(
                        "/CommandeServlet?action=modifier&idCommande=" + details.getIdCommande()
                        + "&idDetailsActif=" + idDetailsStr + "&etape=1"
                    ).forward(request, response);
                } catch (NumberFormatException | SQLException | DetailsException | ServiceStockException e) {
                    e.printStackTrace();
                }
                break;
            }
            default: break;
        }
    }

    /* ---------- POST ---------- */
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        if (action == null) action = "rien";

        switch (action) {

            case "modifierCouleur": {
                String idDetailsStr = request.getParameter("idDetails");
                String couleur = request.getParameter("nouveauCouleur");
                if (idDetailsStr == null || couleur == null) {
                    response.sendRedirect(request.getContextPath() + "/CommandeServlet");
                    return;
                }
                try {
                    Details detail = serviceComptable.trouverDetail(Integer.parseInt(idDetailsStr));
                    detail.setCouleur(couleur);
                    detail.setPrixUnitaire(2000); // contourne le bug de DetailsDAO.map()
                    serviceComptable.modifierDetail(detail);
                    response.sendRedirect(request.getContextPath()
                        + "/CommandeServlet?action=modifier"
                        + "&idCommande=" + detail.getIdCommande()
                        + "&idDetailsActif=" + idDetailsStr
                        + "&etape=2");
                } catch (Exception e) { e.printStackTrace(); }
                break;
            }

            case "modifierTaille": {
                String idDetailsStr = request.getParameter("idDetailsActif");
                String taille = request.getParameter("nouveauTaille");
                if (taille == null || idDetailsStr == null) break;
                try {
                    int idDetailsActif = Integer.parseInt(idDetailsStr);
                    Details detail = serviceComptable.trouverDetail(idDetailsActif);
                    detail.setTaille(taille);
                    detail.setPrixUnitaire(2000);
                    serviceComptable.modifierDetail(detail); // ← FIX : était absent
                    response.sendRedirect(request.getContextPath()
                        + "/CommandeServlet?action=modifier"
                        + "&idCommande=" + detail.getIdCommande()
                        + "&idDetailsActif=" + idDetailsStr
                        + "&etape=3");
                } catch (Exception e) { e.printStackTrace(); }
                break;
            }

            case "modifierMarque": {
                String idDetailsStr = request.getParameter("idDetailsActif");
                String marque = request.getParameter("nouveauMarque");
                if (marque == null || idDetailsStr == null) break;
                try {
                    int idDetailsActif = Integer.parseInt(idDetailsStr);
                    Details detail = serviceComptable.trouverDetail(idDetailsActif);
                    detail.setMarque(marque);
                    detail.setPrixUnitaire(2000);
                    serviceComptable.modifierDetail(detail);
                    response.sendRedirect(request.getContextPath()
                        + "/CommandeServlet?action=modifier"
                        + "&idCommande=" + detail.getIdCommande()
                        + "&idDetailsActif=" + idDetailsStr
                        + "&etape=4");
                } catch (Exception e) { e.printStackTrace(); }
                break;
            }

            case "modifierNombre": {
                String idDetailsStr = request.getParameter("idDetailsActif");
                String nombreStr  = request.getParameter("nombre");
                if (nombreStr == null || idDetailsStr == null) break;
                try {
                    int idDetailsActif = Integer.parseInt(idDetailsStr);
                    int nouveauNombre  = Integer.parseInt(nombreStr);
                    if (nouveauNombre <= 0) break;

                    Details detail = serviceComptable.trouverDetail(idDetailsActif);
                    int ancienNombre = detail.getNombre();
                    int diff = nouveauNombre - ancienNombre;

                    // Ajustement stock si le nombre augmente
                    if (diff > 0) {
                        List<Stock> stocks = serviceStock.getStock(
                            detail.getCouleur(), detail.getTaille(), diff);
                        if (stocks == null || stocks.isEmpty()) {
                            response.sendRedirect(request.getContextPath()
                                + "/CommandeServlet?action=modifier"
                                + "&idCommande=" + detail.getIdCommande()
                                + "&idDetailsActif=" + idDetailsStr
                                + "&etape=4&erreur=stock");
                            return;
                        }
                        Stock s = stocks.get(0);
                        new StockDAO().decrementer(s.getIdStock(), diff);
                    } else if (diff < 0) {
                        // Restauration stock si le nombre diminue
                        List<Stock> stocks = serviceStock.getStock(
                            detail.getCouleur(), detail.getTaille(), 0);
                        if (!stocks.isEmpty()) {
                            Stock s = stocks.get(0);
                            try {
                                s.setNombre(s.getNombre() + (-diff));
                                serviceStock.updateStock(s);
                            } catch (Exception ignored) {}
                        }
                    }

                    detail.setNombre(nouveauNombre);
                    detail.setPrixUnitaire(2000);
                    serviceComptable.modifierDetail(detail); // ← FIX : était absent
                    response.sendRedirect(request.getContextPath()
                        + "/CommandeServlet?action=modifier"
                        + "&idCommande=" + detail.getIdCommande()
                        + "&idDetailsActif=" + idDetailsStr
                        + "&etape=5");
                } catch (Exception e) { e.printStackTrace(); }
                break;
            }

            case "supprimer": {
                String idDetailsStr  = request.getParameter("idDetails");
                String idCommandeStr = request.getParameter("idCommande");
                if (idDetailsStr == null || idCommandeStr == null) break;
                try {
                    int idDetails  = Integer.parseInt(idDetailsStr);
                    int idCommande = Integer.parseInt(idCommandeStr);
                    Details detail = serviceComptable.trouverDetail(idDetails);

                    // Restaurer le stock
                    List<Stock> stocks = serviceStock.getStock(
                        detail.getCouleur(), detail.getTaille(), 0);
                    if (!stocks.isEmpty()) {
                        Stock s = stocks.get(0);
                        try {
                            s.setNombre(s.getNombre() + detail.getNombre());
                            serviceStock.updateStock(s);
                        } catch (Exception ignored) {}
                    }

                    // Supprimer le détail (via SQL direct pour éviter bug DAO)
                    try (Connection conn = Connector.getConnection();
                         PreparedStatement ps = conn.prepareStatement(
                             "DELETE FROM details_commande WHERE id_detail = ?")) {
                        ps.setInt(1, idDetails);
                        ps.executeUpdate();
                    }

                    response.sendRedirect(request.getContextPath()
                        + "/CommandeServlet?action=modifier&idCommande=" + idCommande);
                } catch (Exception e) { e.printStackTrace(); }
                break;
            }

            case "ajouterDetail": {
                String idCommandeStr = request.getParameter("idCommande");
                String couleur = request.getParameter("couleur");
                String taille  = request.getParameter("taille");
                String marque  = request.getParameter("marque");
                String nombreStr = request.getParameter("nombre");
                if (idCommandeStr == null || couleur == null || taille == null
                        || marque == null || nombreStr == null) break;

                int idCommande = Integer.parseInt(idCommandeStr);
                int nombre     = Integer.parseInt(nombreStr);

                try {
                    List<Stock> stocks = serviceStock.getStock(couleur, taille, nombre);
                    if (stocks == null || stocks.isEmpty()) {
                        response.sendRedirect(request.getContextPath()
                            + "/CommandeServlet?action=modifier&idCommande=" + idCommande
                            + "&erreur=stock");
                        return;
                    }
                    Stock stock = stocks.get(0);

                    // INSERT via SQL direct (contourne le bug id_stock de DetailsDAO.ajouter)
                    try (Connection conn = Connector.getConnection();
                         PreparedStatement ps = conn.prepareStatement(
                             "INSERT INTO details_commande "
                             + "(couleur, taille, nombre, marque, id_commande, prix_unitaire) "
                             + "VALUES (?, ?, ?, ?, ?, ?)")) {
                        ps.setString(1, couleur);
                        ps.setString(2, taille);
                        ps.setInt(3, nombre);
                        ps.setString(4, marque);
                        ps.setInt(5, idCommande);
                        ps.setInt(6, 2000);
                        ps.executeUpdate();
                    }

                    // Décrémenter le stock
                    new StockDAO().decrementer(stock.getIdStock(), nombre);

                    response.sendRedirect(request.getContextPath()
                        + "/CommandeServlet?action=modifier&idCommande=" + idCommande);
                } catch (Exception e) {
                    e.printStackTrace();
                    response.sendRedirect(request.getContextPath()
                        + "/CommandeServlet?action=modifier&idCommande=" + idCommande
                        + "&erreur=add");
                }
                break;
            }

            case "plusDetails": {
                String couleur = request.getParameter("couleur");
                String taille  = request.getParameter("taille");
                String marque  = request.getParameter("marque");
                String nombre  = request.getParameter("nombre");
                if (couleur != null && taille != null && marque != null && nombre != null) {
                    response.sendRedirect(request.getContextPath()
                        + "/CommandeServlet?action=plusDetails"
                        + "&couleur=" + couleur
                        + "&taille=" + taille
                        + "&marque=" + marque
                        + "&nombre=" + nombre);
                }
                break;
            }

            default: break;
        }
    }
}