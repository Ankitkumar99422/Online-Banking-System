package com.onlinebank.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.UUID;

@WebFilter(urlPatterns = {"/*"})
public class CSRFFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        if ("GET".equalsIgnoreCase(req.getMethod())) {
            if (session != null && session.getAttribute("csrfToken") == null) {
                session.setAttribute("csrfToken", UUID.randomUUID().toString());
            }
            chain.doFilter(request, response);
            return;
        }

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String requestURI = req.getRequestURI();

            if (requestURI.endsWith("/login") || requestURI.endsWith("/register")) {
                chain.doFilter(request, response);
                return;
            }

            if (session == null) {
                resp.sendRedirect(req.getContextPath() + "/login.jsp");
                return;
            }

            String sessionToken = (String) session.getAttribute("csrfToken");
            String requestToken = req.getParameter("csrfToken");

            if (sessionToken == null || !sessionToken.equals(requestToken)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void destroy() {}
}