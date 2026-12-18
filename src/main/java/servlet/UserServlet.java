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
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@WebServlet("/UserServlet")
public class UserServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private ServiceUtilisateur userService = new ServiceUtilisateur();

    public UserServlet() { super(); }

    /* ---------- Helpers rôle ---------- */
    private User getCurrentUser(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) return null;
        Object o = s.getAttribute("userConnecte");
        return (o instanceof User) ? (User) o : null;
    }

    private boolean estAdmin(HttpServletRequest req) {
        User u = getCurrentUser(req);
        return u != null && "admin".equals(u.getRole());
    }

    private boolean estConnecteAutorise(HttpServletRequest req) {
        User u = getCurrentUser(req);
        return u != null && ("admin".equals(u.getRole()) || "assistant".equals(u.getRole()));
    }

    /* ---------- GET ---------- */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!estConnecteAutorise(request)) {
            response.sendRedirect(request.getContextPath() + "/LoginServlet");
            return;
        }

        String action = request.getParameter("action");
        if (action == null) action = "rien";

        try {
            switch (action) {
                case "modifier": {
                    String idStr = request.getParameter("id");
                    if (idStr == null || idStr.isBlank()) {
                        response.sendRedirect(request.getContextPath() + "/UserServlet");
                        return;
                    }
                    int id = Integer.parseInt(idStr);
                    User u = userService.trouverParId(id);
                    if (u == null) {
                        response.sendRedirect(request.getContextPath() + "/UserServlet");
                        return;
                    }
                    request.setAttribute("user", u);
                    request.getRequestDispatcher("/modifierUser.jsp").forward(request, response);
                    break;
                }

                case "rechercher": {
                    String mot = request.getParameter("motRecherche");
                    if (mot != null && !mot.isBlank()) {
                        List<User> users = userService.findUser(mot);
                        request.setAttribute("usersTrouver", users);
                    }
                    // On charge aussi la liste complète pour l'afficher en bas de page
                    Map<User, Integer> usersAvecNbCommande =
                        userService.trouverTousAvecNombreCommande();
                    request.setAttribute("usersAvecNbCommande", usersAvecNbCommande);
                    request.getRequestDispatcher("/user.jsp").forward(request, response);
                    break;
                }

                case "rien":
                default: {
                    Map<User, Integer> usersAvecNbCommande =
                        userService.trouverTousAvecNombreCommande();
                    request.setAttribute("usersAvecNbCommande", usersAvecNbCommande);
                    request.getRequestDispatcher("/user.jsp").forward(request, response);
                    break;
                }
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        } catch (UserException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {

			e.printStackTrace();
		}
    }

    /* ---------- POST ---------- */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!estConnecteAutorise(request)) {
            response.sendRedirect(request.getContextPath() + "/LoginServlet");
            return;
        }

        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        if (action == null) {
            response.sendRedirect(request.getContextPath() + "/UserServlet");
            return;
        }

        switch (action) {

            /* ---------- MODIFIER ---------- */
            case "modifier": {
                try {
                    int idUser = Integer.parseInt(request.getParameter("idUser"));
                    User existing = userService.trouverParId(idUser);
                    if (existing == null) {
                        response.sendRedirect(request.getContextPath() + "/UserServlet");
                        return;
                    }

                    // Champs modifiables par admin ET assistant
                    String nom     = request.getParameter("nom");
                    String email   = request.getParameter("email");
                    String contact = request.getParameter("contact");

                    if (nom != null && !nom.isBlank())         existing.setNom(nom);
                    if (email != null && !email.isBlank())     existing.setEmail(email);
                    if (contact != null && !contact.isBlank()) existing.setContact(contact);

                    // Champs réservés à l'admin : role et status
                    if (estAdmin(request)) {
                        String newRole   = request.getParameter("role");
                        String newStatus = request.getParameter("status");
                        if (newRole != null && !newRole.isBlank())     existing.setRole(newRole);
                        if (newStatus != null && !newStatus.isBlank()) existing.setStatus(newStatus);
                    }

                    userService.updateUser(existing);
                    response.sendRedirect(request.getContextPath() + "/UserServlet");
                } catch (Exception e) {
                    e.printStackTrace();
                    response.sendRedirect(request.getContextPath() + "/UserServlet");
                }
                break;
            }

            /* ---------- SUPPRIMER ---------- */
            case "supprimer": {
                if (!estAdmin(request)) {
                    response.sendRedirect(request.getContextPath() + "/UserServlet");
                    return;
                }
                try {
                    int idUser = Integer.parseInt(request.getParameter("idUser"));
                    // Empêcher l'admin de se supprimer lui-même
                    User current = getCurrentUser(request);
                    if (current != null && current.getIdUser() == idUser) {
                        response.sendRedirect(request.getContextPath() + "/UserServlet");
                        return;
                    }
                    userService.deleteUser(idUser);
                } catch (ClassNotFoundException | ServiceUtilisateurException | NumberFormatException e) {
                    e.printStackTrace();
                }
                response.sendRedirect(request.getContextPath() + "/UserServlet");
                break;
            }

            /* ---------- RECHERCHER ---------- */
            case "rechercher": {
                String mot = request.getParameter("motRecherche");
                if (mot != null && !mot.isBlank()) {
                    response.sendRedirect(request.getContextPath()
                        + "/UserServlet?action=rechercher&motRecherche=" + mot);
                } else {
                    response.sendRedirect(request.getContextPath() + "/UserServlet");
                }
                break;
            }

            /* ---------- AJOUTER ---------- */
            case "ajouter": {
                try {
                    String nom     = request.getParameter("nom");
                    String email   = request.getParameter("email");
                    String contact = request.getParameter("contact");

                    User u = new User(nom, contact);
                    u.setEmail(email);

                    if (estAdmin(request)) {
                        // Admin : peut choisir role et status
                        String newRole   = request.getParameter("role");
                        String newStatus = request.getParameter("status");
                        u.setRole(newRole != null && !newRole.isBlank() ? newRole : "client");
                        u.setStatus(newStatus != null && !newStatus.isBlank() ? newStatus : "active");
                    } else {
                        // Assistant : nouveau user forcé en client actif
                        u.setRole("client");
                        u.setStatus("active");
                    }

                    userService.addUser(u);
                    response.sendRedirect(request.getContextPath() + "/UserServlet");
                } catch (Exception e) {
                    e.printStackTrace();
                    response.sendRedirect(request.getContextPath() + "/UserServlet");
                }
                break;
            }

            default:
                response.sendRedirect(request.getContextPath() + "/UserServlet");
        }
    }
}