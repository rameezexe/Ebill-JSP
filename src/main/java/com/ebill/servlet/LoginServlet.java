package com.ebill.servlet;

import com.ebill.dao.CustomerDAO;
import com.ebill.dao.ServiceRepDAO;
import com.ebill.model.Customer;
import com.ebill.model.ServiceRep;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.getRequestDispatcher("/login.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String userId = req.getParameter("userId");
        String password = req.getParameter("password");
        String role = req.getParameter("role"); // customer or rep

        try {
            if ("rep".equals(role)) {
                ServiceRepDAO repDAO = new ServiceRepDAO();
                ServiceRep rep = repDAO.authenticate(userId, password);
                if (rep != null) {
                    HttpSession session = req.getSession();
                    session.setAttribute("rep", rep);
                    session.setAttribute("repName", rep.getRepName());
                    res.sendRedirect(req.getContextPath() + "/rep-home");
                } else {
                    req.setAttribute("error", "Invalid credentials for Service Representative.");
                    req.setAttribute("role", "rep");
                    req.getRequestDispatcher("/login.jsp").forward(req, res);
                }
            } else {
                CustomerDAO customerDAO = new CustomerDAO();
                Customer customer = customerDAO.authenticateCustomer(userId, password);
                if (customer != null) {
                    HttpSession session = req.getSession();
                    session.setAttribute("customer", customer);
                    session.setAttribute("customerName", customer.getCustomerName());
                    session.setAttribute("consumerId", customer.getConsumerId());
                    res.sendRedirect(req.getContextPath() + "/home");
                } else {
                    req.setAttribute("error", "Invalid User ID or Password.");
                    req.getRequestDispatcher("/login.jsp").forward(req, res);
                }
            }
        } catch (Exception e) {
            req.setAttribute("error", "System error: " + e.getMessage());
            req.getRequestDispatcher("/login.jsp").forward(req, res);
        }
    }
}
