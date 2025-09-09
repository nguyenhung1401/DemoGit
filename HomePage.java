package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import model.User;
import util.ModelWrapper;
import util.Validator;

public class HomePage extends HttpServlet {
   
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
		User user = Validator.getLoggedInUser(request, response);
		
		if (user == null) {
			return;
		}
		int currentUserId = user.getId();
		
		request.setAttribute("rootThreads", ModelWrapper.getRootThreads(currentUserId));
		request.getRequestDispatcher("home.jsp").forward(request, response);
    } 

}
