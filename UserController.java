package controller;

import dal.FollowsDAO;
import dal.LikesDAO;
import dal.ThreadDAO;
import dal.UserDAO;
import dto.ReplyThread;
import dto.RootThread;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import model.Follow;
import model.Thread;
import model.User;
import util.ModelWrapper;
import util.Validator;

@MultipartConfig(
		fileSizeThreshold = 1024 * 1024 * 3, // 3MB
		maxFileSize = 1024 * 1024 * 3, // 3MB
		maxRequestSize = 1024 * 1024 * 10 // 10MB
)
public class UserController extends HttpServlet {

	public static final String UPLOAD_DIR = "uploads";

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		User user = Validator.getLoggedInUser(request, response);
		
		if (user == null) {
			response.sendRedirect("login");
			return;
		}

		// ensure getting latest data from database
		int currentUserId = user.getId();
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
		if (selectedTab == null) {
			LikesDAO likeDAO = new LikesDAO();
			ThreadDAO threadDAO = new ThreadDAO();
			List<Thread> threadsUList = new ThreadDAO().getAllThreadsByUserID(user.getId());
			request.setAttribute("threadsUList", threadsUList);
			List<RootThread> rootThreadsList = new ArrayList<>();

			for (Thread thread : threadsUList) {
				int likeCount = likeDAO.countLikes(thread.getID());
				int replyCount = threadDAO.countReplies(thread.getID());
                                    boolean isLiked = likeDAO.isLiked(currentUserId,thread.getID());
				RootThread rootThread = new RootThread(thread, null, replyCount, likeCount,isLiked, null);
				rootThreadsList.add(rootThread);
			}

			request.setAttribute("rootThreadsList", rootThreadsList);

		} else {
			if (selectedTab.equals("threads")) {    // threads tab
				LikesDAO likeDAO = new LikesDAO();
				ThreadDAO threadDAO = new ThreadDAO();
				List<Thread> threadsUList = new ThreadDAO().getAllThreadsByUserID(user.getId());
				request.setAttribute("threadsUList", threadsUList);
				List<RootThread> rootThreadsList = new ArrayList<>();

				for (Thread thread : threadsUList) {
					int likeCount = likeDAO.countLikes(thread.getID());
					int replyCount = threadDAO.countReplies(thread.getID());
                                                                                          boolean isLiked = likeDAO.isLiked(currentUserId,thread.getID());
					RootThread rootThread = new RootThread(thread, null, replyCount, likeCount,isLiked, null);
					rootThreadsList.add(rootThread);
				}

				request.setAttribute("rootThreadsList", rootThreadsList);

			} else if (selectedTab.equals("replies")) {     // replies tab
				List<Thread> replies = new ThreadDAO().getAllRepliesByUserID(user.getId());
				List<ReplyThread> replyThreads = new ArrayList<>();
				for (Thread reply : replies) {
					replyThreads.add(ModelWrapper.wrapReplyThread(reply,currentUserId));
				}
				request.setAttribute("replyThreads", replyThreads);
				
			} else if (selectedTab.equals("media")) {       // media tab
				
				List<Thread> threadsUList = new ThreadDAO().getAllThreadsByUserID(user.getId());
				request.setAttribute("threadsUList", threadsUList);
				List<RootThread> rootThreadsList = new ArrayList<>();
				for (Thread thread : threadsUList) {                         
					RootThread rootThread = new RootThread(thread, null, 0, 0,false, null);
					rootThreadsList.add(rootThread);
				}

				request.setAttribute("rootThreadsList", rootThreadsList);
			} else if (selectedTab.equals("reposts")) {     // reposts tab

			}
		}
		displayUserProfile(request, response, user);
		return;
	}

//	@Override
//	protected void doPost(HttpServletRequest request, HttpServletResponse response)
//			throws ServletException, IOException {
//		String action = request.getParameter("action");
//		if (action.equals("editAvatar")) {
//			Part filePart = request.getPart("avatar");
//			String username = request.getParameter("username");
//			if (!isImage(filePart)) {
//				return;
//			}
//			saveImageLocally(filePart, username);
//		}
//	}

	private void displayUserProfile(HttpServletRequest request, HttpServletResponse response, User user) throws ServletException, IOException {
        // Get current logged-in user
        User currentUser = (User) request.getSession().getAttribute("session_login");
        
        // Set user profile information
        request.setAttribute("user", user);
        request.setAttribute("numberOfFollower", new FollowsDAO().countFollowers(user.getId()));
        request.setAttribute("numberOfFollowing", new FollowsDAO().countFollowings(user.getId()));
        
        // Set follow status information if viewing another user's profile
        if (currentUser != null && currentUser.getId() != user.getId()) {
            FollowsDAO followsDAO = new FollowsDAO();
            Follow followInfo = followsDAO.getFollowStatus(currentUser.getId(), user.getId());
            
            request.setAttribute("isFollowing", followInfo != null);
            request.setAttribute("followStatus", followInfo != null ? followInfo.getStatus() : "");
        }
        
        request.getRequestDispatcher("profile.jsp").forward(request, response);
    }

//	private boolean isImage(Part filePart) {
//		String contentType = filePart.getContentType();
//		if (!contentType.startsWith("image/")) {
//			return false;
//		}
//		return true;
//	}

	private void saveImageLocally(Part filePart, String fileName) {
		String uploadPath = getServletContext().getRealPath("") + File.separator + UPLOAD_DIR;
		File uploadDir = new File(uploadPath);
		if (!uploadDir.exists()) {
			uploadDir.mkdir();
		}

		// Process uploaded file
		if (fileName != null && !fileName.isEmpty()) {
			String filepath = uploadPath + File.separator + fileName;
			try {
				filePart.write(filepath);   // save file
			} catch (IOException ex) {
				Logger.getLogger(UserController.class.getName()).log(Level.SEVERE, null, ex);
			}
		}
	}
}
