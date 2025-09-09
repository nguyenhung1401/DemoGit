package controller;

import dal.LikesDAO;
import dal.ThreadDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import model.Thread;
import model.User;
import util.ModelWrapper;
import util.Validator;

public class ThreadController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String param = request.getParameter("id");
		User user = Validator.getLoggedInUser(request, response);
		
		if (user == null) {
			return;
		}

		// ensure getting latest data from database
                                    int currentUserId = user.getId();
        try {
            int threadID = Integer.parseInt(param);

            // Current thread
            Thread thread = new ThreadDAO().getOne(threadID);

            if (thread.getParentID() != 0) {
                // ReplyThread
                request.setAttribute("threadWrapper", ModelWrapper.wrapReplyThread(thread,currentUserId));
                request.setAttribute("isRootThread", false);
            } else {
                // RootThread - just a wrapper for thread
                request.setAttribute("threadWrapper", ModelWrapper.wrapRootThread(thread,currentUserId));
                request.setAttribute("isRootThread", true);
            }

            request.getRequestDispatcher("thread_details.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect("home");
        }
    }

    
}
