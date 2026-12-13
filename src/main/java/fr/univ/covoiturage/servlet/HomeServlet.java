package fr.univ.covoiturage.servlet;

import fr.univ.covoiturage.web.CsrfTokens;
import fr.univ.covoiturage.web.SessionUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "HomeServlet", urlPatterns = "/home")
public class HomeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long userId = SessionUtils.requireUserId(request, response);

        if (userId == null) {
            return;
        }

        request.setAttribute("csrfToken", CsrfTokens.get(request));
        request.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(request, response);
    }
}
