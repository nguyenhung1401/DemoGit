/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package controller;

import dal.SaveDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import model.Save;
import model.User;
import util.ModelWrapper;
import util.Validator;

/**
 *
 * @author ADMIN
 */
@WebServlet(name="SaveThread", urlPatterns={"/save"})
public class SaveThread extends HttpServlet {
   
    

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        String id_raw= request.getParameter("threadid");
        User user = Validator.getLoggedInUser(request, response);
		
		if (user == null) {
			return;
		}

		// ensure getting latest data from database
                                    int currentUserId = user.getId();

        int threadID;
        List<Save> list= new ArrayList<>();
        try{
            threadID= Integer.parseInt(id_raw);
            HttpSession session = request.getSession();
            user= (User)session.getAttribute("session_login");
            SaveDAO s= new SaveDAO();
            s.insertSave(new Save(user.getId(),threadID));
            response.sendRedirect(request.getContextPath()+"/");
        }
        catch(Exception e){
            System.out.println(e);
        }
    } 

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
