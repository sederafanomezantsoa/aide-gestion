package service;

import dao.CommandeDAO;
import dao.LivraisonDAO;
import dao.UserDAO;
import model.Commande;
import model.CommandeException;
import model.Livraison;
import model.LivraisonException;
import model.User;

import java.sql.SQLException;
import java.util.*;

public class ServiceLivraison {
    private final LivraisonDAO livDao = new LivraisonDAO();
    private final CommandeDAO  comDao = new CommandeDAO();
    private final UserDAO      userDao = new UserDAO();

    /* ---------- CRUD de base ---------- */
    public void ajouterLivraison(Livraison liv)
            throws ClassNotFoundException, ServiceLivraisonException, SQLException {
        if (liv.getFrais() < 3000 || liv.getIdCommande() <= 0) {
            throw new ServiceLivraisonException("frais < 3000 ou id commande invalide");
        }
        livDao.ajouter(liv);
    }

    public List<Livraison> trouverTousLivraison() throws SQLException {
        return livDao.trouverTous();
    }

    public List<Livraison> trouverParCommande(int idCommande) throws SQLException {
        return livDao.trouverParCommande(idCommande);
    }

    public Livraison trouverParId(int idLivraison) throws SQLException {
        return livDao.trouverParId(idLivraison).orElse(null);
    }

    public Livraison trouverDernierAjouter() throws SQLException, LivraisonException {
        return livDao.trouverDernierAjouter();
    }

    public void updateLivraison(Livraison L) throws ServiceLivraisonException {
        try { livDao.modifier(L); }
        catch (SQLException e) {
            e.printStackTrace();
            throw new ServiceLivraisonException("modification livraison failed");
        }
    }

    public void deleteLivraison(int idLivraison) throws ServiceLivraisonException {
        try { livDao.supprimer(idLivraison); }
        catch (SQLException e) {
            e.printStackTrace();
            throw new ServiceLivraisonException("suppression livraison failed");
        }
    }

    /* ---------- Mise à jour ciblée (date + frais) ---------- */
    public void updateDateLivraison(int idLivraison, String dateStr)
            throws ServiceLivraisonException, SQLException {
        Livraison l = trouverParId(idLivraison);
        if (l == null) throw new ServiceLivraisonException("livraison introuvable");
        try { l.setDateLivraison(normalize(dateStr)); }
        catch (LivraisonException e) { throw new ServiceLivraisonException("date invalide"); }
        updateLivraison(l);
    }

    public void updateFraisLivraison(int idLivraison, int frais)
            throws ServiceLivraisonException, SQLException {
        if (frais < 3000) throw new ServiceLivraisonException("frais < 3000");
        Livraison l = trouverParId(idLivraison);
        if (l == null) throw new ServiceLivraisonException("livraison introuvable");
        try { l.setFrais(frais); }
        catch (LivraisonException e) { throw new ServiceLivraisonException("frais invalide"); }
        updateLivraison(l);
    }

    /* ---------- Vue enrichie pour livraison.jsp ---------- */
    /**
     * Renvoie toutes les livraisons :
     *  - statut "attente" EN HAUT, triées par date_livraison ASC (la plus proche d'abord)
     *  - autres (Ok, annulé) EN BAS, triées par date_commande DESC
     */
    public List<Map<String, String>> trouverTousAvecCommande() throws SQLException {
        List<Map<String, String>> attente = new ArrayList<>();
        List<Map<String, String>> autres  = new ArrayList<>();

        for (Livraison l : livDao.trouverTous()) {
            Commande c = null;
            try { c = comDao.trouverParId(l.getIdCommande()); }
            catch (Exception ignored) {}
            if (c == null) continue;

            User u = null;
            try { u = userDao.trouverParId(c.getIdUser()); }
            catch (Exception ignored) {}

            Map<String, String> m = new HashMap<>();
            m.put("idLivraison",        String.valueOf(l.getIdLivraison()));
            m.put("frais",              String.valueOf(l.getFrais()));
            m.put("dateLivraison",      l.getDateLivraison() != null ? l.getDateLivraison() : "");
            m.put("dateLivraisonLocal", toDateTimeLocal(l.getDateLivraison()));
            m.put("idCommande",         String.valueOf(c.getIdCommande()));
            m.put("lieu",               c.getLieu() != null ? c.getLieu() : "");
            m.put("dateCommande",       c.getDate() != null ? c.getDate() : "");
            m.put("total",              String.valueOf(c.getTotalAvecFrais()));
            m.put("statut",             c.getStatut() != null ? c.getStatut() : "attente");
            m.put("nomClient",          u != null ? u.getNom() : "—");
            m.put("emailClient",        u != null ? u.getEmail() : "—");
            m.put("contactClient",      u != null ? u.getContact() : "—");

            if ("attente".equals(c.getStatut())) attente.add(m);
            else autres.add(m);
        }

        // attente : date_livraison ASC (la plus proche d'abord), null → en dernier
        attente.sort((a, b) -> {
            String d1 = a.get("dateLivraison");
            String d2 = b.get("dateLivraison");
            if (d1 == null || d1.isBlank()) d1 = "9999-12-31 23:59:59";
            if (d2 == null || d2.isBlank()) d2 = "9999-12-31 23:59:59";
            int cmp = d1.compareTo(d2);
            return cmp != 0 ? cmp : a.get("idLivraison").compareTo(b.get("idLivraison"));
        });

        // autres : date_commande DESC
        autres.sort((a, b) -> {
            String d1 = a.get("dateCommande");
            String d2 = b.get("dateCommande");
            if (d1 == null) d1 = "";
            if (d2 == null) d2 = "";
            int cmp = d2.compareTo(d1);
            return cmp != 0 ? cmp : b.get("idLivraison").compareTo(a.get("idLivraison"));
        });

        List<Map<String, String>> result = new ArrayList<>();
        result.addAll(attente);
        result.addAll(autres);
        return result;
    }

    /* ---------- Changer statut de la commande liée à une livraison ---------- */
    public void changerStatutCommande(int idLivraison, String nouveauStatut)
            throws SQLException, ServiceLivraisonException, CommandeException {
        Livraison l = livDao.trouverParId(idLivraison).orElse(null);
        if (l == null) throw new ServiceLivraisonException("livraison introuvable");
        Commande c = comDao.trouverParId(l.getIdCommande());
        if (c == null) throw new ServiceLivraisonException("commande introuvable");
        try { c.setStatut(nouveauStatut); }
        catch (Exception e) { throw new ServiceLivraisonException("statut invalide : " + nouveauStatut); }
        comDao.modifier(c);
    }

    /* ---------- Helpers ---------- */
    private String toDateTimeLocal(String d) {
        if (d == null || d.isBlank()) return "";
        String s = d.replace(" ", "T");
        if (s.length() > 16) s = s.substring(0, 16);
        return s;
    }
    private String normalize(String d) {
        if (d == null || d.isBlank()) return null;
        if (d.contains("T")) d = d.replace("T", " ");
        if (d.length() == 16) d += ":00";
        return d;
    }
}