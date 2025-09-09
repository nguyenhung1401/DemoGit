package controller;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
import dal.LikesDAO;
import dal.ThreadDAO;
import dal.UserDAO;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import model.User;
import util.Validator;

/**
 *
 * @author Asus
 */
public class AdminController extends HttpServlet {

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		User user = Validator.getLoggedInUser(request, response);
		if (user == null) {
			response.sendRedirect("login");
			return;
		}

		try {
			UserDAO userDAO = new UserDAO();
			ThreadDAO threadDAO = new ThreadDAO();
			LikesDAO likesDAO = new LikesDAO();
			if ("USER".equals(user.getRole())) {
				response.sendRedirect("home");
			}
			

			List<User> listOfUser = userDAO.getAllUsers();

			int userCount = userDAO.countUsers();
			int threadCount = threadDAO.countThreads();
			int likeCount = likesDAO.countLikes();
			LocalDateTime latestUser = userDAO.getLatestUserCreatedAt();
			LocalDateTime latestThread = threadDAO.getLatestThreadCreatedAt();
			LocalDateTime latestLike = likesDAO.getLatestLikeCreatedAt();

			request.setAttribute("listOfUser", listOfUser);
			request.setAttribute("userCount", userCount);
			request.setAttribute("threadCount", threadCount);
			request.setAttribute("likeCount", likeCount);
			request.setAttribute("interactionRate", String.format("%.2f", threadCount > 0 ? (double) likeCount / threadCount : 0));
			request.setAttribute("activityLevel", String.format("%.2f", userCount > 0 ? (double) threadCount / userCount : 0));
			request.setAttribute("userInteractionRate", String.format("%.2f", userCount > 0 ? (double) likeCount / userCount : 0));
			request.setAttribute("latestUser", latestUser);
			request.setAttribute("latestThread", latestThread);
			request.setAttribute("latestLike", latestLike);

			RequestDispatcher dispatcher = request.getRequestDispatcher("adminUI.jsp");
			dispatcher.forward(request, response);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	@Override
	
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
	String userIdRaw = request.getParameter("userId");
        
        if (userIdRaw == null || userIdRaw.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "User ID is required");
            return;
        }

        try {
            int userId = Integer.parseInt(userIdRaw);
            
            // Tạo đối tượng UserDAO để thao tác với cơ sở dữ liệu
            UserDAO userDAO = new UserDAO();
            
            // Gọi hàm toggleBanUser từ UserDAO để thay đổi trạng thái của user
            boolean success = userDAO.toggleBanUser(userId);
            
            // Kiểm tra kết quả và gửi phản hồi thích hợp
            if (success) {
		response.sendRedirect("admin");
				
            } else {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to update user status.");
            }
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid User ID format.");
        }
	}
}
