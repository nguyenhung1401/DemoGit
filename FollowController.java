package controller;

import dal.FollowsDAO;
import dal.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.Follow;
import model.User;

public class FollowController extends HttpServlet {

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		if (session == null) {
			// if session is null (not logged in) then redirect to /login
			response.sendRedirect("login");
			return;
		}

		User user = (User) session.getAttribute("session_login");
		if (user == null) {
			// if user is null (not logged in) then redirect to /login
			response.sendRedirect("login");
			return;
		}

		// ensure getting latest data from database
		user = new UserDAO().getOne(user.getId());

		// user is logged in --> current user
		String id = request.getParameter("id");
		if (id != null && !id.isEmpty()) {
			// if there's userid provided --> other user, not current user
			try {
				int userID = Integer.parseInt(id);
				user = new UserDAO().getOne(userID);
			} catch (NumberFormatException e) {
				response.sendRedirect("home");
				return;
			}
		}

		String selectedTab = request.getParameter("selectedTab");
		if (selectedTab == null) {	// follower tab
			processFollowerTab(request, response, user.getId());
		} else {
			if (selectedTab.equals("follower")) {    // follower tab
				processFollowerTab(request, response, user.getId());
			} else if (selectedTab.equals("following")) {     // following tab
				processFollowingTab(request, response, user.getId());
			}
		}
		request.setAttribute("user", user);
		request.getRequestDispatcher("Follower-Following.jsp").forward(request, response);
	}

	protected void processFollowerTab(HttpServletRequest request, HttpServletResponse response, int userID) throws ServletException, IOException {
		// followers
		List<Follow> followers = new FollowsDAO().getFollowers(userID);
		List<User> users = new ArrayList<>();
		for (Follow follow : followers) {
			users.add(new UserDAO().getOne(follow.getFollowerId()));
		}

		request.setAttribute("followers", followers);
		request.setAttribute("users", users);
	}
	
	protected void processFollowingTab(HttpServletRequest request, HttpServletResponse response, int userID) throws ServletException, IOException {
		// followers
		List<Follow> followings = new FollowsDAO().getFollowings(userID);
		List<User> users = new ArrayList<>();
		for (Follow follow : followings) {
			users.add(new UserDAO().getOne(follow.getFollowingId()));
		}

		request.setAttribute("followings", followings);
		request.setAttribute("users", users);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		if (session == null) {
			// if session is null (not logged in) then redirect to /login
			response.sendRedirect("login");
			return;
		}

		User currentUser = (User) session.getAttribute("session_login");
		if (currentUser == null) {
			// if user is null (not logged in) then redirect to /login
			response.sendRedirect("login");
			return;
		}

		// Get the target user ID from the request
		String targetUserIdStr = request.getParameter("targetUserId");
		String action = request.getParameter("action"); // "follow" or "unfollow"
		
		if (targetUserIdStr == null || targetUserIdStr.isEmpty()) {
			response.sendRedirect("home");
			return;
		}
		
		try {
			int targetUserId = Integer.parseInt(targetUserIdStr);
			int currentUserId = currentUser.getId();
			
			// Don't allow users to follow themselves
			if (targetUserId == currentUserId) {
				response.sendRedirect("user?id=" + targetUserId);
				return;
			}
			
			FollowsDAO followsDAO = new FollowsDAO();
			UserDAO userDAO = new UserDAO();
			User targetUser = userDAO.getOne(targetUserId);
			
			// Check if target user exists
			if (targetUser == null) {
				response.sendRedirect("home");
				return;
			}
			
			// Check current follow status
			Follow existingFollow = followsDAO.getFollowStatus(currentUserId, targetUserId);
			
			if ("unfollow".equals(action)) {
				// Remove the follow relationship if it exists
				if (existingFollow != null) {
					followsDAO.unfollow(currentUserId, targetUserId);
				}
			} else {
				// Only create a new follow relationship if it doesn't exist
				if (existingFollow == null) {
					// Determine status based on target user's privacy setting
					String status = targetUser.isIsPrivate() ? "PENDING" : "ACCEPTED";
					followsDAO.follow(currentUserId, targetUserId, status);
				} else if ("REJECT".equals(existingFollow.getStatus())) {
					// If previously rejected, update to pending or accepted
					String status = targetUser.isIsPrivate() ? "PENDING" : "ACCEPTED";
					followsDAO.updateFollowStatus(currentUserId, targetUserId, status);
				}
			}
			
			// Redirect back to the user's profile page
			String referer = request.getHeader("Referer");
			if (referer != null && !referer.isEmpty()) {
				response.sendRedirect(referer);
			} else {
				response.sendRedirect("user?id=" + targetUserId);
			}
			
		} catch (NumberFormatException e) {
			response.sendRedirect("home");
		}
	}
}
