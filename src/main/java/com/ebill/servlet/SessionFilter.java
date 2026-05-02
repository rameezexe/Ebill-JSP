package com.ebill.servlet;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * Session filter to protect pages requiring login.
 * Allows access to login.jsp, register.jsp, and static resources without authentication.
 */
@WebFilter("/*")
public class SessionFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String uri = req.getRequestURI();

        // Allow access without login
        boolean isPublic = uri.endsWith("login.jsp") || uri.endsWith("/login") ||
                           uri.endsWith("register.jsp") || uri.endsWith("/register") ||
                           uri.contains("/css/") || uri.contains("/js/") ||
                           uri.contains("/api/") || uri.endsWith("index.html");

        if (isPublic) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        if (session != null && (session.getAttribute("customer") != null || session.getAttribute("rep") != null)) {
            chain.doFilter(request, response);
        } else {
            res.sendRedirect(req.getContextPath() + "/login.jsp");
        }
    }

    @Override
    public void destroy() {}
}
