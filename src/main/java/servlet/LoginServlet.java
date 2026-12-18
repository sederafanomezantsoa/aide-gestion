package servlet;

import dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;
import model.UserException;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String email = req.getParameter("email");
        String pass  = req.getParameter("pass");

        // 1. Champs vides
        if (email == null || email.isBlank() || pass == null || pass.isBlank()) {
            req.setAttribute("erreur", "Email et mot de passe obligatoires.");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        try {
            // 2. Recherche de l'utilisateur par email
            Optional<User> opt = userDAO.trouverParEmail(email.trim());
            if (opt.isEmpty()) {
                req.setAttribute("erreur", "Email ou mot de passe incorrect.");
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
                return;
            }
            User u = opt.get();

            // 3. Vérification du mot de passe (stocké en clair dans votre DAO)
            if (u.getPass() == null || !u.getPass().equals(pass)) {
                req.setAttribute("erreur", "Email ou mot de passe incorrect.");
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
                return;
            }

            // 4. Vérification du statut
            if (!"active".equals(u.getStatus())) {
                req.setAttribute("erreur", "Compte désactivé.");
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
                return;
            }

            // 5. RESTRICTION DE RÔLE : seuls admin et assistant sont acceptés
            String role = u.getRole();
            if (!"admin".equals(role) && !"assistant".equals(role)) {
                req.setAttribute("erreur",
                    "Accès refusé : ce back-office est réservé aux administrateurs et assistants.");
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
                return;
            }

            // 6. Succès → stocker l'utilisateur en session
            HttpSession session = req.getSession(true);
            session.setAttribute("userConnecte", u);

            // 7. Redirection selon le rôle
            if ("admin".equals(role)) {
                resp.sendRedirect(req.getContextPath() + "/UserServlet");
            } else {
                // assistant
                resp.sendRedirect(req.getContextPath() + "/CommandeServlet");
            }

        } catch (SQLException | UserException e) {
            e.printStackTrace();
            req.setAttribute("erreur", "Erreur serveur. Réessayez.");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
        }
    }
}