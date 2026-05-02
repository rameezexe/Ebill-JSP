package com.ebill.servlet;

import com.ebill.dao.CustomerDAO;
import com.ebill.exception.EmailAlreadyExistException;
import com.ebill.model.Customer;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Random;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.getRequestDispatcher("/register.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            // Generate random 13-digit consumer ID
            Random rand = new Random();
            long consumerId = 1000000000000L + (long)(rand.nextDouble() * 9000000000000L);
            int billNumber = Integer.parseInt(req.getParameter("billNumber"));
            String title = req.getParameter("title");
            String customerName = req.getParameter("customerName");
            String email = req.getParameter("email");
            String countryCode = req.getParameter("countryCode");
            String mobileNumber = req.getParameter("mobileNumber");
            String userId = req.getParameter("userId");
            String password = req.getParameter("password");

            Customer customer = new Customer(consumerId, billNumber, title, customerName, email, mobileNumber, userId, password);
            CustomerDAO dao = new CustomerDAO();
            dao.insertCustomer(customer);

            req.setAttribute("customerId", consumerId);
            req.setAttribute("customerName", customerName);
            req.setAttribute("email", email);
            req.getRequestDispatcher("/register-success.jsp").forward(req, res);

        } catch (EmailAlreadyExistException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/register.jsp").forward(req, res);
        } catch (Exception e) {
            req.setAttribute("error", "Registration failed: " + e.getMessage());
            req.getRequestDispatcher("/register.jsp").forward(req, res);
        }
    }
}
