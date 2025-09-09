package controller;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import dal.LikesDAO;
import dal.ThreadDAO;
import model.User;
import util.Validator;

public class LikeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private LikesDAO likesDAO;

    @Override
    public void init() throws ServletException {
        likesDAO = new LikesDAO();
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        User user = Validator.getLoggedInUser(request, response);
        if (user == null) {
            out.print("{\"success\": false, \"message\": \"User not logged in\"}");
            return;
        }
         
        
        int userId = user.getId();

        int threadId;
        try {
            threadId = Integer.parseInt(request.getParameter("threadId"));
        } catch (NumberFormatException e) {
            out.print("{\"success\": false, \"message\": \"Invalid thread ID\"}");
            return;
        }

        boolean isLiked = likesDAO.isLiked(userId, threadId);
        boolean actionSuccess = isLiked ? likesDAO.unlike(userId, threadId) : likesDAO.like(userId, threadId);

        if (actionSuccess) {
            int newLikeCount = likesDAO.countLikes(threadId);
            out.print("{\"success\": true, \"isLiked\": " + !isLiked + ", \"newLikeCount\": " + newLikeCount + "}");
        } else {
            out.print("{\"success\": false, \"message\": \"Database operation failed\"}");
        }
        
    }
}
