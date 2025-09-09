package controller;

import dal.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import model.User;
import util.Validator;


@WebServlet(name="ProfileEdit", urlPatterns={"/profile_edit"})
public class ProfileEdit extends HttpServlet {
   
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        User user = Validator.getLoggedInUser(request, response);
        if (user == null) {
            response.sendRedirect("login");
            return;
        }
        request.setAttribute("user", user);
		request.getRequestDispatcher("Edit_profile.jsp").forward(request, response);
    } 


    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        User user = Validator.getLoggedInUser(request, response);
        if (user == null) {
            response.sendRedirect("login");
            return;
        }

        String nickname = request.getParameter("nickname");
        String bio = request.getParameter("bio");
        boolean isPrivate = request.getParameter("isPrivate") != null; // checkbox value
		String newPassword = request.getParameter("newPassword");

        UserDAO userDAO = new UserDAO();
        boolean success = userDAO.updateUserProfile(user.getId(), nickname, bio, isPrivate);
        
        // Handle password update if provided
        if (newPassword != null && !newPassword.isEmpty() && !newPassword.isBlank()) {
            boolean passwordUpdateSuccess = userDAO.updatePass(newPassword, user.getId());
            if (!passwordUpdateSuccess) {
                success = false; // Mark overall update as failed if password update fails
            }
        }

        if (success) {
            // Update the session user object
            user = userDAO.getOne(user.getId());
            request.getSession().setAttribute("user", user);
            
            response.sendRedirect("user"); // Redirect to profile page with user ID
        } else {
            request.setAttribute("error", "Failed to update profile");
            request.setAttribute("user", user);
            request.getRequestDispatcher("Edit_profile.jsp").forward(request, response);
        }
    }

}
