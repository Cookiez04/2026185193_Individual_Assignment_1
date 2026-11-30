package csc584.profile;

import java.io.IOException;
import java.util.UUID;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(urlPatterns = {"/login", "/profile", "/logout"})
public class ProfileServlet extends HttpServlet {
    private static final String USER_ATTRIBUTE = "signedInUser";
    private static final String LOGOUT_TOKEN = "logoutToken";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        boolean signedIn = session != null && session.getAttribute(USER_ATTRIBUTE) != null;
        switch (request.getServletPath()) {
            case "/login":
                if (signedIn) {
                    redirect(request, response, "/profile");
                } else {
                    showLogin(request, response);
                }
                break;
            case "/profile":
                if (signedIn) {
                    response.setHeader("Cache-Control", "no-store");
                    request.setAttribute(LOGOUT_TOKEN, session.getAttribute(LOGOUT_TOKEN));
                    request.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(request, response);
                } else {
                    redirect(request, response, "/login");
                }
                break;
            default:
                response.setHeader("Allow", "POST");
                response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (request.getServletPath()) {
            case "/login":
                login(request, response);
                break;
            case "/logout":
                HttpSession session = request.getSession(false);
                if (session == null || session.getAttribute(USER_ATTRIBUTE) == null) {
                    redirect(request, response, "/login");
                    break;
                }
                String token = request.getParameter("token");
                if (token == null || !token.equals(session.getAttribute(LOGOUT_TOKEN))) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                    break;
                }
                session.invalidate();
                redirect(request, response, "/login");
                break;
            default:
                response.setHeader("Allow", "GET, HEAD");
                response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    private void login(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            request.setAttribute("error", "Enter both a username and a password.");
            showLogin(request, response);
            return;
        }
        // Fixed credentials for the local coursework demo.
        if (!"student".equals(username.trim()) || !"csc584-demo".equals(password)) {
            request.setAttribute("error", "The username or password is incorrect.");
            showLogin(request, response);
            return;
        }
        HttpSession previousSession = request.getSession(false);
        if (previousSession != null) {
            previousSession.invalidate();
        }
        HttpSession session = request.getSession();
        session.setAttribute(USER_ATTRIBUTE, "student");
        session.setAttribute(LOGOUT_TOKEN, UUID.randomUUID().toString());
        redirect(request, response, "/profile");
    }

    private void showLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    private void redirect(HttpServletRequest request, HttpServletResponse response, String path)
            throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }
}
