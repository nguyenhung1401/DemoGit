/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package controller;

import dal.ReportDAO;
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
import model.Report;
import model.Save;
import model.User;
import util.Validator;

/**
 *
 * @author ADMIN
 */
@WebServlet(name="ReportThread", urlPatterns={"/reportthread"})
public class ReportThread extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        // Phần xử lý có thể bổ sung nếu cần
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        ReportDAO reportDAO = new ReportDAO();
        
        // Lấy tất cả threads từ ReportDAO
        List<model.Thread> threadList = reportDAO.getRootThreads(); // Nếu cần userID, bạn cần truyền userID từ session
        
        // Lấy threadID từ parameter của request
        String id_raw = request.getParameter("threadid");
        
        // Lấy thông tin user từ session
        User user = Validator.getLoggedInUser(request, response);
        
        if (user == null) {
            response.sendRedirect("login.jsp"); // Redirect nếu user chưa đăng nhập
            return;
        }

        // Set dữ liệu threads vào request để truyền sang JSP
        request.setAttribute("threads", threadList);
        
        int threadID;
        try {
            // Chuyển id_raw sang integer (threadID)
            threadID = Integer.parseInt(id_raw);

            // Lấy thông tin user từ session
            HttpSession session = request.getSession();
            user = (User) session.getAttribute("session_login");
            
            // Insert báo cáo thread
            reportDAO.insertReport(new Report(user.getId(), threadID));

            // Redirect về trang chủ sau khi báo cáo thành công
            response.sendRedirect(request.getContextPath() + "/");

        } catch (Exception e) {
            e.printStackTrace();
            // Xử lý lỗi nếu có
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error processing report");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Servlet for reporting threads";
    }
}
