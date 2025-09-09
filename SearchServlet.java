package controller;

import dal.ThreadDAO;
import dal.UserDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import model.User;

/**
 *
 * @author ADMIN
 */
@WebServlet(name="SearchServlet", urlPatterns={"/search"})
public class SearchServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        String searchingContent= request.getParameter("searchingContent");
        try{
            //searching User
            UserDAO ud= new UserDAO();
            List<User> uList = ud.getUserByText(searchingContent);
//            System.out.println("printing data ...");
//            for (User u : uList) {
//                System.out.println(u.getUsername());
//            }
            request.setAttribute("data", uList);
            request.getRequestDispatcher("search.jsp").forward(request, response);
            
            //searching Thread
            ThreadDAO td= new ThreadDAO();
        }
        catch(Exception e){
            System.out.println(e);
        }
    } 

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        String searchingContent= request.getParameter("searchingContent");
        try{
            //searching User
            UserDAO ud= new UserDAO();
            List<User> uList = ud.getUserByText(searchingContent);
            request.setAttribute("data", uList);
            request.getRequestDispatcher("header__search_logged.jsp").forward(request, response);
            
            //searching Thread
            ThreadDAO td= new ThreadDAO();
        }
        catch(Exception e){
            System.out.println(e);
        }
    }

}
