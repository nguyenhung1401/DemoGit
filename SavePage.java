/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dto.RootThread;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.Save;
import model.User;
import util.ModelWrapper;

/**
 *
 * @author ADMIN
 */
@WebServlet(name = "SavePage", urlPatterns = {"/savepage"})
public class SavePage extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user;
        List<Save> list = new ArrayList<>();
        try {
            HttpSession session = request.getSession();
            user = (User) session.getAttribute("session_login");
            request.setAttribute("rootThreads", ModelWrapper.getSaveThread(user.getId()));
            List<RootThread> ad= ModelWrapper.getSaveThread(user.getId());
            request.getRequestDispatcher("save-thread.jsp").forward(request, response);

        } catch (Exception e) {
            System.out.println(e);
        }
        
    } 

	

}
