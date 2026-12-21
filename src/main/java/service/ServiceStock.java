package service;

import dao.MarqueDAO;
import dao.StockDAO;
import model.Marque;
import model.Stock;


import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ServiceStock {
    public static final String[] TAILLES = { "M", "L", "XL" };

    private final StockDAO stockDao   = new StockDAO();
    private final MarqueDAO marqueDao = new MarqueDAO();

    public ServiceStock() {}



    public List<Stock> getStock(String couleur, String taille, int nombre)
            throws ServiceStockException, SQLException {
        if (couleur == null || couleur.isEmpty() || taille == null || taille.isEmpty()) {
            throw new ServiceStockException("couleur ou taille vide");
        }
        return stockDao.trouverTous(taille, couleur, nombre);
    }

    public Stock getStockById(int idStock) throws ServiceStockException, SQLException {
        if (idStock <= 0) throw new ServiceStockException("id stock invalide");
        return stockDao.trouverParId(idStock);
    }

    public List<Stock> getTousStocks() throws SQLException {
        List<Stock> list = stockDao.trouverTous();
        list.sort((a, b) -> {
            int c = String.valueOf(a.getCouleur()).compareToIgnoreCase(String.valueOf(b.getCouleur()));
            if (c != 0) return c;
            return String.valueOf(a.getTaille()).compareTo(String.valueOf(b.getTaille()));
        });
        return list;
    }

    public void ajouterStock(Stock s) throws SQLException, ServiceStockException {
        if (s == null) throw new ServiceStockException("stock null");
        if (s.getCouleur() == null || s.getCouleur().isBlank())
            throw new ServiceStockException("couleur obligatoire");
        if (s.getCouleur().length() > 10)
            throw new ServiceStockException("couleur > 10 caractères");
        if (s.getTaille() == null || s.getTaille().isBlank())
            throw new ServiceStockException("taille obligatoire");
        if (s.getNombre() < 0)
            throw new ServiceStockException("nombre négatif");
        if (s.getPrixUnitaire() <= 0)
            throw new ServiceStockException("prix unitaire <= 0");

        Stock existant = stockDao.trouverParCouleurTaille(s.getCouleur(), s.getTaille());
        if (existant != null) {
            throw new ServiceStockException(
                "Un stock existe déjà pour " + s.getCouleur() + " / " + s.getTaille());
        }
        stockDao.ajouter(s);
    }

    public void updateStock(Stock s) throws SQLException, ServiceStockException {
        if (s == null || s.getIdStock() <= 0) throw new ServiceStockException("stock invalide");
        if (s.getNombre() < 0) throw new ServiceStockException("nombre négatif");
        if (s.getPrixUnitaire() <= 0) throw new ServiceStockException("prix <= 0");
        stockDao.modifier(s);
    }

    public void supprimerStock(int idStock) throws SQLException, ServiceStockException {
        if (idStock <= 0) throw new ServiceStockException("id stock invalide");
        stockDao.supprimer(idStock);
    }

    public List<String> getCouleurDispo() throws ServiceStockException, SQLException {
        List<String> couleurs = new ArrayList<>();
        // FIX : filtrer nombre >= 1
        for (Stock s : stockDao.trouverTous()) {
            if (s.getNombre() >= 1 && !couleurs.contains(s.getCouleur())) {
                couleurs.add(s.getCouleur());
            }
        }
        return couleurs;
    }

    public List<String> getTailleDispoPourCouleur(String couleur) throws SQLException {
        List<String> tailles = new ArrayList<>();
        for (Stock s : stockDao.trouverTous()) {
            if (s.getNombre() >= 1 && s.getCouleur().equals(couleur)
                    && !tailles.contains(s.getTaille())) {
                tailles.add(s.getTaille());
            }
        }
        return tailles;
    }


    public List<Marque> getMarquesDispo() {
        try { return marqueDao.trouverTous(); }
        catch (SQLException e) { e.printStackTrace(); return new ArrayList<>(); }
    }

    public Marque getMarqueById(int id) throws SQLException {
        return marqueDao.trouverParId(id);
    }

    public void ajouterMarque(Marque m) throws SQLException, ServiceStockException {
        if (m == null || m.getMarque() == null || m.getMarque().isBlank())
            throw new ServiceStockException("libellé marque obligatoire");
        if (m.getMarque().length() > 10)
            throw new ServiceStockException("libellé > 10 caractères");
        if (marqueDao.trouverParMarque(m.getMarque().trim()) != null)
            throw new ServiceStockException("marque déjà existante : " + m.getMarque());
        m.setMarque(m.getMarque().trim());
        marqueDao.inserer(m);
    }

    public void supprimerMarque(int idMarque) throws SQLException, ServiceStockException {
        if (idMarque <= 0) throw new ServiceStockException("id marque invalide");
        marqueDao.supprimer(idMarque);
    }

    /** Statistiques agrégées : valeur, pièces, ruptures, stocks faibles. */
    public java.util.Map<String, Integer> getStatistiquesStock() throws SQLException {
        java.util.List<Stock> stocks = stockDao.trouverTous();
        int valeurStock = 0;
        int piecesStock = 0;
        int nbRuptures  = 0;
        int nbFaibles   = 0;
        for (Stock s : stocks) {
            valeurStock += s.getNombre() * s.getPrixUnitaire();
            piecesStock += s.getNombre();
            if (s.getNombre() == 0) nbRuptures++;
            else if (s.getNombre() < 5) nbFaibles++;
        }
        java.util.Map<String, Integer> stats = new java.util.HashMap<>();
        stats.put("valeurStock", valeurStock);
        stats.put("piecesStock", piecesStock);
        stats.put("nbRuptures",  nbRuptures);
        stats.put("nbFaibles",   nbFaibles);
        return stats;
    }
    /** Liste filtrée par couleur et/ou taille. "all" = pas de filtre. */
    public List<Stock> getStocksFiltres(String couleur, String taille) throws SQLException {
        String c = (couleur == null || couleur.isBlank()) ? "all" : couleur;
        String t = (taille  == null || taille.isBlank())  ? "all" : taille;

        // Le DAO attend (taille, couleur, nombre)
        List<Stock> list = stockDao.trouverTous(t, c, 0);

        // Même tri que getTousStocks()
        list.sort((a, b) -> {
            int cmp = String.valueOf(a.getCouleur())
                           .compareToIgnoreCase(String.valueOf(b.getCouleur()));
            if (cmp != 0) return cmp;
            return String.valueOf(a.getTaille()).compareTo(String.valueOf(b.getTaille()));
        });
        return list;
    }

    /** Toutes les couleurs existantes (y compris celles à stock 0), pour le filtre. */
    public List<String> getToutesCouleurs() throws SQLException {
        java.util.Set<String> set = new java.util.TreeSet<>();
        for (Stock s : stockDao.trouverTous()) {
            if (s.getCouleur() != null && !s.getCouleur().isBlank()) {
                set.add(s.getCouleur());
            }
        }
        return new ArrayList<>(set);
    }
}