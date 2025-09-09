package controller;

import dal.UserDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import model.User;


@WebServlet(name = "RegisterSeverlet", urlPatterns = {"/RegisterSeverlet"})
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("register.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String cpassword = request.getParameter("cpassword");
        UserDAO daosUsers = new UserDAO();
        
        String msg = null;
        
        if (!password.equals(cpassword)) {
            return;
        }
        
        if (!IsValidEmail(email)) {
            msg = "Email format is invalied";
            request.setAttribute("resError", msg);
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }
        
        UserDAO daosUser = new UserDAO();
        
        boolean isAdd =  daosUser.AddUser(username,email,password);
        if (isAdd) {
            User emailUser = daosUsers.findUserByEmail(email);
            HttpSession session = request.getSession();
            session.setAttribute("session_login", emailUser);

            response.sendRedirect("login");
            return;
        } else { 
            msg = "That account is already excited";
            request.setAttribute("resError", msg);
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }
    }
    
        
    private boolean IsValidEmail(String email)
    {
        String regex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }
}
