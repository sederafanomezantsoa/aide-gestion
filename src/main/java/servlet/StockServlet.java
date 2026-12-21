package servlet;
import java.util.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Marque;
import model.Stock;
import model.User;
import service.ServiceStock;
import service.ServiceStockException;

import java.io.IOException;

@WebServlet("/StockServlet")
public class StockServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final ServiceStock serviceStock = new ServiceStock();

    /* ---------- Sécurité ---------- */
    private boolean estAutorise(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession s = req.getSession(false);
        Object o = (s == null) ? null : s.getAttribute("userConnecte");
        if (!(o instanceof User)) {
            resp.sendRedirect(req.getContextPath() + "/LoginServlet");
            return false;
        }
        String role = ((User) o).getRole();
        if (!"admin".equals(role) && !"assistant".equals(role)) {
            resp.sendRedirect(req.getContextPath() + "/LoginServlet");
            return false;
        }
        return true;
    }

    private void flash(HttpServletRequest req, String key, String value) {
        req.getSession().setAttribute(key, value);
    }

    /* ---------- GET ---------- */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!estAutorise(req, resp)) return;

        try {
            /* ---- Filtres ---- */
            String fc = req.getParameter("filtreCouleur");
            String ft = req.getParameter("filtreTaille");
            if (fc == null || fc.isBlank()) fc = "all";
            if (ft == null || ft.isBlank()) ft = "all";

            List<Stock> allStocks = serviceStock.getTousStocks();

            List<Stock> stocks;
            if ("all".equals(fc) && "all".equals(ft)) {
                stocks = allStocks;
            } else {
                stocks = serviceStock.getStocksFiltres(fc, ft);
            }

            req.setAttribute("stocks",        stocks);
            req.setAttribute("totalStocks",   allStocks.size());
            req.setAttribute("couleurs",      serviceStock.getToutesCouleurs());
            req.setAttribute("marques",       serviceStock.getMarquesDispo());
            req.setAttribute("tailles",       ServiceStock.TAILLES);
            req.setAttribute("stats",         serviceStock.getStatistiquesStock());
            req.setAttribute("filtreCouleur", fc);
            req.setAttribute("filtreTaille",  ft);

        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("erreur", "Erreur chargement : " + e.getMessage());
        }
        req.getRequestDispatcher("/stock.jsp").forward(req, resp);
    }
    /* ---------- POST ---------- */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!estAutorise(req, resp)) return;
        req.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");
        if (action == null) {
            resp.sendRedirect(req.getContextPath() + "/StockServlet");
            return;
        }

        switch (action) {

            /* ---------- Ajouter un stock ---------- */
            case "ajouterStock": {
                try {
                    String couleur = req.getParameter("couleur");
                    String taille  = req.getParameter("taille");
                    int nombre     = Integer.parseInt(req.getParameter("nombre"));
                    int prix       = Integer.parseInt(req.getParameter("prixUnitaire"));

                    Stock s = new Stock();
                    s.setCouleur(couleur.trim());
                    s.setTaille(taille);
                    s.setNombre(nombre);
                    s.setPrixUnitaire(prix);

                    serviceStock.ajouterStock(s);
                    flash(req, "flash", "Stock ajouté : " + couleur + " / " + taille);
                } catch (ServiceStockException | NumberFormatException e) {
                    flash(req, "flashErreur", "Erreur ajout stock : " + e.getMessage());
                } catch (Exception e) {
                    e.printStackTrace();
                    flash(req, "flashErreur", "Erreur ajout stock.");
                }
                resp.sendRedirect(req.getContextPath() + "/StockServlet");
                break;
            }

            /* ---------- Ajouter une marque ---------- */
            case "ajouterMarque": {
                try {
                    String libelle = req.getParameter("marque");
                    Marque m = new Marque(libelle.trim());
                    serviceStock.ajouterMarque(m);
                    flash(req, "flash", "Marque ajoutée : " + libelle);
                } catch (ServiceStockException e) {
                    flash(req, "flashErreur", "Erreur ajout marque : " + e.getMessage());
                } catch (Exception e) {
                    e.printStackTrace();
                    flash(req, "flashErreur", "Erreur ajout marque.");
                }
                resp.sendRedirect(req.getContextPath() + "/StockServlet");
                break;
            }

            /* ---------- Modifier nombre d'un stock ---------- */
            case "modifierNombre": {
                try {
                    int idStock = Integer.parseInt(req.getParameter("idStock"));
                    int nombre  = Integer.parseInt(req.getParameter("nombre"));

                    Stock s = serviceStock.getStockById(idStock);
                    if (s == null) {
                        flash(req, "flashErreur", "Stock introuvable.");
                    } else {
                        s.setNombre(nombre);
                        serviceStock.updateStock(s);
                        flash(req, "flash", "Stock #" + idStock + " ajusté à " + nombre);
                    }
                } catch (ServiceStockException | NumberFormatException e) {
                    flash(req, "flashErreur", "Erreur : " + e.getMessage());
                } catch (Exception e) {
                    e.printStackTrace();
                    flash(req, "flashErreur", "Erreur modification.");
                }
                resp.sendRedirect(req.getContextPath() + "/StockServlet");
                break;
            }

            /* ---------- Supprimer un stock ---------- */
            case "supprimerStock": {
                try {
                    int idStock = Integer.parseInt(req.getParameter("idStock"));
                    serviceStock.supprimerStock(idStock);
                    flash(req, "flash", "Stock #" + idStock + " supprimé.");
                } catch (ServiceStockException | NumberFormatException e) {
                    flash(req, "flashErreur", "Erreur : " + e.getMessage());
                } catch (Exception e) {
                    e.printStackTrace();
                    flash(req, "flashErreur", "Erreur suppression.");
                }
                resp.sendRedirect(req.getContextPath() + "/StockServlet");
                break;
            }

            /* ---------- Supprimer une marque ---------- */
            case "supprimerMarque": {
                try {
                    int idMarque = Integer.parseInt(req.getParameter("idMarque"));
                    serviceStock.supprimerMarque(idMarque);
                    flash(req, "flash", "Marque #" + idMarque + " supprimée.");
                } catch (ServiceStockException | NumberFormatException e) {
                    flash(req, "flashErreur", "Erreur : " + e.getMessage());
                } catch (Exception e) {
                    e.printStackTrace();
                    flash(req, "flashErreur", "Erreur suppression.");
                }
                resp.sendRedirect(req.getContextPath() + "/StockServlet");
                break;
            }

            default:
                resp.sendRedirect(req.getContextPath() + "/StockServlet");
        }
    }
}