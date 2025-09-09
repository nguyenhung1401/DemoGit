/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dal.ThreadDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import model.Thread;

/**
 *
 * @author ADMIN
 */
@WebServlet(name = "DeleteThread", urlPatterns = {"/deletethread"})
public class DeleteThread extends HttpServlet {

	/**
	 * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
	 * methods.
	 *
	 * @param request servlet request
	 * @param response servlet response
	 * @throws ServletException if a servlet-specific error occurs
	 * @throws IOException if an I/O error occurs
	 */
	protected void processRequest(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		response.setContentType("text/html;charset=UTF-8");
		try (PrintWriter out = response.getWriter()) {
			/* TODO output your page here. You may use following sample code. */
			out.println("<!DOCTYPE html>");
			out.println("<html>");
			out.println("<head>");
			out.println("<title>Servlet AddSev</title>");
			out.println("</head>");
			out.println("<body>");
			out.println("nat");
			out.println("</body>");
			out.println("</html>");
		}
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String id_raw = request.getParameter("id");
		int id;
		try {
			id = Integer.parseInt(id_raw);
			ThreadDAO d = new ThreadDAO();
			Thread t = d.getOne(id);
			if (t == null) {
				response.sendError(HttpServletResponse.SC_NOT_FOUND, "Thread not found");
				return;
			}

			Integer parentID = t.getParentID();
			if (parentID == null) {
				response.sendRedirect(request.getContextPath() + "/home");
			} else {
				response.sendRedirect(request.getContextPath() + "/home");
			}

			d.delete(id);
			response.sendRedirect(request.getContextPath() + "/thread?id=" + t.getParentID());
		} catch (Exception e) {
			System.out.println(e);
		}
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		processRequest(request, response);
	}

	@Override
	public String getServletInfo() {
		return "Short description";
	}// </editor-fold>

}
