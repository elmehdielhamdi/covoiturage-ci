package fr.univ.covoiturage.servlet.auth;

import fr.univ.covoiturage.model.UserAccount;
import fr.univ.covoiturage.service.AuthException;
import fr.univ.covoiturage.service.AuthService;
import fr.univ.covoiturage.web.CsrfTokens;
import fr.univ.covoiturage.web.HtmlEscaper;
import fr.univ.covoiturage.web.SessionUtils;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(name = "RegisterServlet", urlPatterns = "/register")
public class RegisterServlet extends HttpServlet {
    @EJB
    private AuthService authService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (isConnected(request)) {
            response.sendRedirect(request.getContextPath() + connectedRedirectPath(request));
            return;
        }

        prepareForm(request, null);
        request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!CsrfTokens.isValid(request)) {
            prepareForm(request, "Requête invalide.");
            request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
            return;
        }

        try {
            String[] nameParts = splitFullName(request.getParameter("fullName"));
            UserAccount user = authService.register(
                    nameParts[0],
                    nameParts[1],
                    request.getParameter("email"),
                    request.getParameter("password")
            );
            openSession(request, user);
            response.sendRedirect(request.getContextPath() + "/mode");
        } catch (AuthException exception) {
            prepareForm(request, exception.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
        }
    }

    private boolean isConnected(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("userId") != null;
    }

    private String connectedRedirectPath(HttpServletRequest request) {
        return SessionUtils.currentUserMode(request) == null ? "/mode" : "/home";
    }

    private void openSession(HttpServletRequest request, UserAccount user) {
        HttpSession session = request.getSession();
        request.changeSessionId();
        CsrfTokens.rotate(request);
        SessionUtils.clearUserMode(request);
        session.setAttribute("userId", user.getId());
        session.setAttribute("userFirstName", user.getFirstName());
        session.setAttribute("userEmail", user.getEmail());
    }

    private void prepareForm(HttpServletRequest request, String error) {
        request.setAttribute("csrfToken", CsrfTokens.get(request));
        request.setAttribute("error", HtmlEscaper.escape(error));
        request.setAttribute("fullName", HtmlEscaper.escape(request.getParameter("fullName")));
        request.setAttribute("email", HtmlEscaper.escape(request.getParameter("email")));
    }

    private String[] splitFullName(String fullName) {
        if (fullName == null) {
            return new String[]{"", ""};
        }

        String cleanFullName = fullName.trim().replaceAll("\\s+", " ");
        int spaceIndex = cleanFullName.indexOf(' ');

        if (spaceIndex < 0) {
            return new String[]{cleanFullName, ""};
        }

        return new String[]{
                cleanFullName.substring(0, spaceIndex),
                cleanFullName.substring(spaceIndex + 1)
        };
    }
}
