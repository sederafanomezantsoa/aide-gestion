package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;
import service.ServiceLivraison;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/LivraisonServlet")
public class LivraisonServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final ServiceLivraison serviceLivraison = new ServiceLivraison();

    private boolean estAutorise(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession s = req.getSession(false);
        Object o = (s == null) ? null : s.getAttribute("userConnecte");
        if (!(o instanceof User)) { resp.sendRedirect(req.getContextPath() + "/LoginServlet"); return false; }
        String role = ((User) o).getRole();
        if (!"admin".equals(role) && !"assistant".equals(role)) { resp.sendRedirect(req.getContextPath() + "/LoginServlet"); return false; }
        return true;
    }

    /* ---------- GET ---------- */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!estAutorise(req, resp)) return;
        try {
            List<Map<String, String>> livs = serviceLivraison.trouverTousAvecCommande();
            int nbAttente = 0, nbAutres = 0;
            for (Map<String, String> m : livs) {
                if ("attente".equals(m.get("statut"))) nbAttente++;
                else nbAutres++;
            }
            req.setAttribute("livraisons", livs);
            req.setAttribute("nbAttente", nbAttente);
            req.setAttribute("nbAutres", nbAutres);
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("erreur", "Erreur chargement livraisons : " + e.getMessage());
        }
        req.getRequestDispatcher("/livraison.jsp").forward(req, resp);
    }

    /* ---------- POST ---------- */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!estAutorise(req, resp)) return;
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        if (action == null) { resp.sendRedirect(req.getContextPath() + "/LivraisonServlet"); return; }

        switch (action) {

            /* 📅 Modifier la date de livraison */
            case "modifierDate": {
                try {
                    int idLiv = Integer.parseInt(req.getParameter("idLivraison"));
                    String dateLiv = req.getParameter("dateLivraison");
                    if (dateLiv != null && !dateLiv.isBlank()) {
                        serviceLivraison.updateDateLivraison(idLiv, dateLiv);
                    }
                } catch (Exception e) { e.printStackTrace(); }
                resp.sendRedirect(req.getContextPath() + "/LivraisonServlet");
                break;
            }

            /* ✏️ Modifier les frais */
            case "modifierFrais": {
                try {
                    int idLiv = Integer.parseInt(req.getParameter("idLivraison"));
                    int frais = Integer.parseInt(req.getParameter("frais"));
                    if (frais >= 3000) serviceLivraison.updateFraisLivraison(idLiv, frais);
                } catch (Exception e) { e.printStackTrace(); }
                resp.sendRedirect(req.getContextPath() + "/LivraisonServlet");
                break;
            }

            /* ✅ Livrée → commande statut = "Ok" */
            case "marquerOk": {
                try {
                    int idLiv = Integer.parseInt(req.getParameter("idLivraison"));
                    serviceLivraison.changerStatutCommande(idLiv, "Ok");
                } catch (Exception e) { e.printStackTrace(); }
                resp.sendRedirect(req.getContextPath() + "/LivraisonServlet");
                break;
            }

            /* ❌ Annulée → commande statut = "annulé" */
            case "annuler": {
                try {
                    int idLiv = Integer.parseInt(req.getParameter("idLivraison"));
                    serviceLivraison.changerStatutCommande(idLiv, "annulé");
                } catch (Exception e) { e.printStackTrace(); }
                resp.sendRedirect(req.getContextPath() + "/LivraisonServlet");
                break;
            }

            /* ⏳ Remettre en attente */
            case "remettreAttente": {
                try {
                    int idLiv = Integer.parseInt(req.getParameter("idLivraison"));
                    serviceLivraison.changerStatutCommande(idLiv, "attente");
                } catch (Exception e) { e.printStackTrace(); }
                resp.sendRedirect(req.getContextPath() + "/LivraisonServlet");
                break;
            }

            default:
                resp.sendRedirect(req.getContextPath() + "/LivraisonServlet");
        }
    }
}