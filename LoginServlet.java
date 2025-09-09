package controller;

import dal.UserDAO;
import dto.Response;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;
import service.LoginService;


@WebServlet(name = "LoginSeverlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {
    private static int COOKIE_MAX_AGE = 60*60*24;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("login.jsp").forward(request, response);
    }
    

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String emailOrUsername = request.getParameter("username");
        String password = request.getParameter("password");
        UserDAO daosUsers = new UserDAO();
        String error = null;
        User emailUser = null;
        User usernameUser = null;
        
        LoginService loginService = new LoginService();
        Response<User> responUser = loginService.checkLogin(emailOrUsername, password);
        
        emailUser = daosUsers.findUserByEmail(emailOrUsername);
        usernameUser = daosUsers.findUserByUsername(emailOrUsername);
        
        if (responUser.isSucess()) {
            Cookie emailCook = new Cookie("COOKIE_USERNAMEORPASSWORD", emailOrUsername);
            Cookie passwordCook = new Cookie("COOKIE_PASSWORD", password);


            emailCook.setMaxAge(COOKIE_MAX_AGE);
            passwordCook.setMaxAge(COOKIE_MAX_AGE);

            response.addCookie(emailCook);
            response.addCookie(passwordCook);

            HttpSession session = request.getSession();
            
            if (emailUser !=null) {
                session.setAttribute("session_login", emailUser);
                Cookie userID_cookie = new Cookie("userID", String.valueOf(emailUser.getId()));
                userID_cookie.setMaxAge(COOKIE_MAX_AGE);
                response.addCookie(userID_cookie);
            } else {
                session.setAttribute("session_login", usernameUser);
                Cookie userID_cookie = new Cookie("userID", String.valueOf(usernameUser.getId()));
                userID_cookie.setMaxAge(COOKIE_MAX_AGE);
                response.addCookie(userID_cookie);
            }

            //response.sendRedirect("index_logged.jsp");
            response.sendRedirect(request.getContextPath() + "/");
        } else {
            error = "Tai khoan hoặc mật khẩu không đúng";
            request.setAttribute("error",error);
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
   }
}
