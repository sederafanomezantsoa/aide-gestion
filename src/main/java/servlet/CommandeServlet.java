package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.*;
import service.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/CommandeServlet")
public class CommandeServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final ServiceComptable serviceComptable = new ServiceComptable();
    private final ServiceUtilisateur userService    = new ServiceUtilisateur();
    private final ServiceStock serviceStock         = new ServiceStock();
    private final ServiceLivraison serviceLivraison = new ServiceLivraison();
    private Map<Integer, Map<String, String>> commandeAvecUser;

    public CommandeServlet() { super(); }

    private boolean estAutorise(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession s = req.getSession(false);
        Object o = (s == null) ? null : s.getAttribute("userConnecte");
        if (!(o instanceof User)) { resp.sendRedirect(req.getContextPath() + "/LoginServlet"); return false; }
        String role = ((User) o).getRole();
        if (!"admin".equals(role) && !"assistant".equals(role)) { resp.sendRedirect(req.getContextPath() + "/LoginServlet"); return false; }
        return true;
    }

    private void clearWizardSession(HttpSession s) {
        s.removeAttribute("etape");
        s.removeAttribute("details");
        s.removeAttribute("lieu");
        s.removeAttribute("date");
        s.removeAttribute("statut");
        s.removeAttribute("totalAvecFrais");
        s.removeAttribute("dateLivraison");
        s.removeAttribute("frais");
        s.removeAttribute("clientSelectionne");
        s.removeAttribute("contextSelection");
    }

    private void displayWizard(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession s = req.getSession();
        Integer etape = (Integer) s.getAttribute("etape");
        if (etape == null) { resp.sendRedirect(req.getContextPath() + "/CommandeServlet"); return; }
        if (etape == 1) {
            try {
                req.setAttribute("couleurDispo", serviceStock.getCouleurDispo());
                req.setAttribute("marqueDispo",  serviceStock.getMarquesDispo());
            } catch (Exception e) { e.printStackTrace(); }
        }
        req.getRequestDispatcher("/commande.jsp").forward(req, resp);
    }

    /* ---------- GET ---------- */
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!estAutorise(req, resp)) return;
        this.setCommandeAvecUser();
        String action = req.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "nouveau": {
                clearWizardSession(req.getSession());
                req.getSession().setAttribute("etape", 1);
                displayWizard(req, resp);
                break;
            }
            case "wizard": { displayWizard(req, resp); break; }

            case "supprimerDetail": {
                String numeroStr = req.getParameter("numero");
                if (numeroStr != null) {
                    int numero = Integer.parseInt(numeroStr);
                    @SuppressWarnings("unchecked")
                    Map<Integer, List<String>> details =
                        (Map<Integer, List<String>>) req.getSession().getAttribute("details");
                    if (details != null) {
                        details.remove(numero);
                        Map<Integer, List<String>> reindexed = new LinkedHashMap<>();
                        int i = 1;
                        for (List<String> d : details.values()) reindexed.put(i++, d);
                        req.getSession().setAttribute("details", reindexed);
                    }
                }
                displayWizard(req, resp);
                break;
            }

            case "passerEtape2": {
                HttpSession s = req.getSession();
                @SuppressWarnings("unchecked")
                Map<Integer, List<String>> details =
                    (Map<Integer, List<String>>) s.getAttribute("details");
                if (details == null || details.isEmpty()) {
                    req.setAttribute("erreur", "Ajoutez au moins un détail.");
                    displayWizard(req, resp);
                    break;
                }
                try {
                    if (!validateAllDetailsStock(details)) {
                        req.setAttribute("erreur", "Stock insuffisant pour un des détails.");
                        displayWizard(req, resp);
                        break;
                    }
                } catch (Exception e) {
                    req.setAttribute("erreur", "Erreur validation stock : " + e.getMessage());
                    displayWizard(req, resp);
                    break;
                }
                s.setAttribute("etape", 2);
                displayWizard(req, resp);
                break;
            }

            case "passerEtape4": {
                HttpSession s = req.getSession();
                User client = (User) s.getAttribute("clientSelectionne");
                if (client == null) {
                    req.setAttribute("erreur", "Sélectionnez un client avant de continuer.");
                    displayWizard(req, resp);
                    break;
                }
                s.setAttribute("etape", 4);
                displayWizard(req, resp);
                break;
            }

            case "choisirClient": {
                req.getSession().setAttribute("contextSelection", "client");
                resp.sendRedirect(req.getContextPath() + "/UserServlet");
                break;
            }

            case "selectionner": {
                int id = Integer.parseInt(req.getParameter("id"));
                try {
                    User u = userService.trouverParId(id);
                    req.getSession().setAttribute("clientSelectionne", u);
                    req.getSession().removeAttribute("contextSelection");
                    displayWizard(req, resp);
                } catch (Exception e) { e.printStackTrace(); }
                break;
            }

            case "retourEtape1": { req.getSession().setAttribute("etape", 1); displayWizard(req, resp); break; }
            case "retourEtape2": { req.getSession().setAttribute("etape", 2); displayWizard(req, resp); break; }
            case "retourEtape3": { req.getSession().setAttribute("etape", 3); displayWizard(req, resp); break; }

            case "apiTailles": {
                String couleur = req.getParameter("couleur");
                resp.setContentType("application/json;charset=UTF-8");
                if (couleur == null || couleur.isBlank()) { resp.getWriter().write("[]"); break; }
                try {
                    List<String> tailles = serviceStock.getTailleDispoPourCouleur(couleur);
                    StringBuilder sb = new StringBuilder("[");
                    for (int i = 0; i < tailles.size(); i++) {
                        if (i > 0) sb.append(",");
                        sb.append("\"").append(tailles.get(i)).append("\"");
                    }
                    sb.append("]");
                    resp.getWriter().write(sb.toString());
                } catch (Exception e) { resp.getWriter().write("[]"); }
                break;
            }

            case "modifier": {
                List<String> tailleDispoPourCeCouleur = new ArrayList<>();
                int idCommande = Integer.parseInt(req.getParameter("idCommande"));
                String etapeStr = req.getParameter("etape");
                int etape = (etapeStr == null) ? 0 : Integer.parseInt(etapeStr);
                Map<String, String> commande = commandeAvecUser.get(idCommande);
                int idUser = Integer.parseInt(commande.get("idUser"));
                try {
                    Commande com = serviceComptable.trouverCommandeParId(idCommande);
                    User user = userService.trouverParId(idUser);
                    List<Details> details = serviceComptable.trouverDetaisDuCommande(idCommande);
                    int idDetailsActif = 0;
                    if (req.getParameter("idDetailsActif") != null) {
                        idDetailsActif = Integer.parseInt(req.getParameter("idDetailsActif"));
                        Details detail = serviceComptable.trouverDetail(idDetailsActif);
                        tailleDispoPourCeCouleur = serviceStock.getTailleDispoPourCouleur(detail.getCouleur());
                        List<Stock> stockDispo = serviceStock.getStock(detail.getCouleur(), detail.getTaille(), 1);
                        req.setAttribute("stockDispo", stockDispo.isEmpty() ? 0 : stockDispo.getFirst().getNombre());
                    }
                    req.setAttribute("tailleDispoPourCeCouleur", tailleDispoPourCeCouleur);
                    req.setAttribute("etape", etape);
                    req.setAttribute("user", user);
                    req.setAttribute("commande", com);
                    req.setAttribute("details", details);
                    req.setAttribute("idDetailsActif", idDetailsActif);
                    req.setAttribute("marqueDispo", serviceStock.getMarquesDispo());
                    req.setAttribute("couleurDispo", serviceStock.getCouleurDispo());
                    String erreur = req.getParameter("erreur");
                    if ("stock".equals(erreur)) req.setAttribute("erreur", "Stock insuffisant.");
                    else if ("add".equals(erreur)) req.setAttribute("erreur", "Erreur ajout détail.");
                    else if ("modif".equals(erreur)) req.setAttribute("erreur", "Erreur modification.");
                    req.getRequestDispatcher("/modifierCommande.jsp").forward(req, resp);
                } catch (Exception e) { e.printStackTrace(); }
                break;
            }

            case "details": {
                int idCommande = Integer.parseInt(req.getParameter("idCommande"));
                req.setAttribute("commande", commandeAvecUser.get(idCommande));
                req.getRequestDispatcher("/details.jsp").forward(req, resp);
                break;
            }

            case "list":
            default: {
                clearWizardSession(req.getSession());
                req.setAttribute("commandeAvecUser", commandeAvecUser);
                req.getRequestDispatcher("/commande.jsp").forward(req, resp);
                break;
            }
        }
    }

    /* ---------- POST ---------- */
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!estAutorise(req, resp)) return;
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        if (action == null) action = "rien";

        switch (action) {

            case "plusDetails": {
                String couleur = req.getParameter("couleur");
                String taille  = req.getParameter("taille");
                String marque  = req.getParameter("marque");
                String nombreStr = req.getParameter("nombre");
                HttpSession s = req.getSession();
                @SuppressWarnings("unchecked")
                Map<Integer, List<String>> details =
                    (Map<Integer, List<String>>) s.getAttribute("details");
                if (details == null) { details = new LinkedHashMap<>(); s.setAttribute("details", details); }
                if (couleur == null || couleur.isBlank() || taille == null || taille.isBlank()
                    || marque == null || marque.isBlank() || nombreStr == null || nombreStr.isBlank()) {
                    req.setAttribute("erreur", "Tous les champs sont obligatoires.");
                    displayWizard(req, resp); break;
                }
                try {
                    int nombre = Integer.parseInt(nombreStr);
                    if (nombre <= 0) { req.setAttribute("erreur", "Le nombre doit être > 0."); displayWizard(req, resp); break; }
                    List<Stock> stocks = serviceStock.getStock(couleur, taille, nombre);
                    if (stocks == null || stocks.isEmpty()) {
                        req.setAttribute("erreur", "Stock insuffisant pour " + couleur + " / " + taille + " (demandé : " + nombre + ")");
                        displayWizard(req, resp); break;
                    }
                    int numero = details.size() + 1;
                    List<String> detail = new ArrayList<>();
                    detail.add(couleur); detail.add(taille); detail.add(marque); detail.add(nombreStr);
                    details.put(numero, detail);
                    s.setAttribute("details", details);
                    resp.sendRedirect(req.getContextPath() + "/CommandeServlet?action=wizard");
                } catch (NumberFormatException e) { req.setAttribute("erreur", "Nombre invalide."); displayWizard(req, resp); }
                catch (Exception e) { req.setAttribute("erreur", "Erreur : " + e.getMessage()); displayWizard(req, resp); }
                break;
            }

            case "enregistrerEtape2": {
                String lieu     = req.getParameter("lieu");
                String date     = req.getParameter("date");
                String statut   = req.getParameter("statut");
                String totalStr = req.getParameter("totalAvecFrais");
                if (lieu == null || lieu.isBlank() || date == null || date.isBlank()) {
                    req.setAttribute("erreur", "Lieu et date sont obligatoires.");
                    displayWizard(req, resp); break;
                }
                if (totalStr == null || totalStr.isBlank()) {
                    req.setAttribute("erreur", "Le total est obligatoire.");
                    displayWizard(req, resp); break;
                }
                int total;
                try { total = Integer.parseInt(totalStr); if (total <= 0) throw new NumberFormatException(); }
                catch (NumberFormatException e) { req.setAttribute("erreur", "Total invalide (> 0 attendu)."); displayWizard(req, resp); break; }
                if (statut == null || statut.isBlank()) statut = "attente";
                HttpSession s = req.getSession();
                s.setAttribute("lieu", lieu);
                s.setAttribute("date", date);
                s.setAttribute("statut", statut);
                s.setAttribute("totalAvecFrais", total);
                s.setAttribute("etape", 3);
                displayWizard(req, resp);
                break;
            }

            case "validerCommande": {
                HttpSession s = req.getSession();
                User client = (User) s.getAttribute("clientSelectionne");
                @SuppressWarnings("unchecked")
                Map<Integer, List<String>> detailsMap =
                    (Map<Integer, List<String>>) s.getAttribute("details");
                String lieu            = (String) s.getAttribute("lieu");
                String date            = (String) s.getAttribute("date");
                String statut          = (String) s.getAttribute("statut");
                Integer totalAvecFrais = (Integer) s.getAttribute("totalAvecFrais");
                String dateLivraison   = req.getParameter("dateLivraison");
                String fraisStr        = req.getParameter("frais");

                if (client == null)             { req.setAttribute("erreur", "Sélectionnez un client."); displayWizard(req, resp); break; }
                if (detailsMap == null || detailsMap.isEmpty()) { req.setAttribute("erreur", "Aucun détail."); displayWizard(req, resp); break; }
                if (lieu == null || date == null) { req.setAttribute("erreur", "Lieu/date manquants."); displayWizard(req, resp); break; }
                if (totalAvecFrais == null || totalAvecFrais <= 0) { req.setAttribute("erreur", "Total manquant."); displayWizard(req, resp); break; }
                if (dateLivraison == null || dateLivraison.isBlank()) { req.setAttribute("erreur", "Date de livraison obligatoire."); displayWizard(req, resp); break; }
                if (fraisStr == null || fraisStr.isBlank()) { req.setAttribute("erreur", "Frais obligatoires."); displayWizard(req, resp); break; }

                int frais;
                try { frais = Integer.parseInt(fraisStr); if (frais < 3000) throw new NumberFormatException(); }
                catch (NumberFormatException e) { req.setAttribute("erreur", "Frais invalides (minimum 3000 Ar)."); displayWizard(req, resp); break; }

                try {
                    String dateForm = date.replace("T", " ");
                    if (dateForm.length() == 16) dateForm += ":00";

                    String dateLivForm = dateLivraison.replace("T", " ");
                    if (dateLivForm.length() == 16) dateLivForm += ":00";

                    if (dateForm.equals(dateLivForm)) {
                        req.setAttribute("erreur", "La date de livraison doit être différente de la date de commande.");
                        displayWizard(req, resp); break;
                    }

                    List<Details> detailsList = new ArrayList<>();
                    for (List<String> d : detailsMap.values()) {
                        int nb = Integer.parseInt(d.get(3));
                        detailsList.add(new Details(d.get(0), d.get(1), nb, d.get(2), 0));
                    }

                    Commande commande = new Commande(lieu, dateForm, totalAvecFrais, client.getIdUser());
                    if (statut != null && !"attente".equals(statut)) commande.setStatut(statut);

                    serviceComptable.ajouterCommande(commande, detailsList);

                    /* Compléter la livraison créée par le service */
                    try {
                        Commande derniere = new dao.CommandeDAO().trouverDernierAjouter();
                        if (derniere != null) {
                            List<Livraison> livs = serviceLivraison.trouverParCommande(derniere.getIdCommande());
                            if (livs != null && !livs.isEmpty()) {
                                Livraison liv = livs.get(0);
                                liv.setFrais(frais);
                                liv.setDateLivraison(dateLivForm);
                                serviceLivraison.updateLivraison(liv);
                            }
                        }
                    } catch (Exception ex) { ex.printStackTrace(); }

                    clearWizardSession(s);
                    resp.sendRedirect(req.getContextPath() + "/CommandeServlet");

                } catch (Exception e) {
                    e.printStackTrace();
                    req.setAttribute("erreur", "Erreur validation : " + e.getMessage());
                    displayWizard(req, resp);
                }
                break;
            }

            case "modifierCoordonnees": {
                int idCommande = Integer.parseInt(req.getParameter("idCommande"));
                String nom     = req.getParameter("nomUser");
                String email   = req.getParameter("emailUser");
                String contact = req.getParameter("contactUser");
                String lieu    = req.getParameter("lieu");
                try {
                    Commande com = serviceComptable.trouverCommandeParId(idCommande);
                    User user = userService.trouverParId(com.getIdUser());
                    user.setNom(nom);
                    user.setEmail(email);
                    user.setContact(contact);
                    userService.updateUser(user);
                    com.setLieu(lieu);
                    serviceComptable.modifierCommande(com);
                    resp.sendRedirect(req.getContextPath() + "/CommandeServlet?action=modifier&idCommande=" + idCommande);
                } catch (Exception e) {
                    e.printStackTrace();
                    resp.sendRedirect(req.getContextPath() + "/CommandeServlet?action=modifier&idCommande=" + idCommande + "&erreur=modif");
                }
                break;
            }

            case "modifierCommande": {
                int idCommande = Integer.parseInt(req.getParameter("idCommande"));
                String statut  = req.getParameter("statut");
                int total      = Integer.parseInt(req.getParameter("totalAvecFrais"));
                try {
                    Commande com = serviceComptable.trouverCommandeParId(idCommande);
                    com.setStatut(statut);
                    com.setTotal(total);
                    serviceComptable.modifierCommande(com);
                    resp.sendRedirect(req.getContextPath() + "/CommandeServlet?action=modifier&idCommande=" + idCommande);
                } catch (Exception e) {
                    e.printStackTrace();
                    resp.sendRedirect(req.getContextPath() + "/CommandeServlet?action=modifier&idCommande=" + idCommande + "&erreur=modif");
                }
                break;
            }

            default:
                resp.sendRedirect(req.getContextPath() + "/CommandeServlet");
        }
    }

    private boolean validateAllDetailsStock(Map<Integer, List<String>> details) throws Exception {
        Map<String, Integer> cumul = new HashMap<>();
        for (List<String> d : details.values()) {
            String key = d.get(0) + "|" + d.get(1);
            cumul.merge(key, Integer.parseInt(d.get(3)), Integer::sum);
        }
        for (Map.Entry<String, Integer> e : cumul.entrySet()) {
            String[] parts = e.getKey().split("\\|");
            List<Stock> stocks = serviceStock.getStock(parts[0], parts[1], e.getValue());
            if (stocks == null || stocks.isEmpty()) return false;
        }
        return true;
    }

    public void setCommandeAvecUser() {
        Map<Integer, Map<String, String>> m = new HashMap<>();
        try { m = serviceComptable.trouverTous(); }
        catch (SQLException | CommandeException | UserException e) { e.printStackTrace(); }
        this.commandeAvecUser = m;
    }
}