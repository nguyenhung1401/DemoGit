/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import dal.ThreadDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Map;
import model.Thread;

/**
 *
 * @author ADMIN
 */
@WebServlet(name = "UpdateThread", urlPatterns = {"/updatethread"})
@MultipartConfig(maxFileSize = 10 * 1024 * 1024) // 10MB
public class UpdateThread extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String id = request.getParameter("id");
        ThreadDAO d = new ThreadDAO();
        request.setAttribute("update_content", d.getOne(Integer.parseInt(id)));
        request.setAttribute("post_ID", id);
        request.getRequestDispatcher("Edit_thread.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String content = request.getParameter("content");
        String id_raw = request.getParameter("id");
        int id=0;
        try {

            id = Integer.parseInt(id_raw);

        } catch (Exception e) {
            System.out.println(e);
        }
        
        
        if (!request.getContentType().toLowerCase().startsWith("multipart/")) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }
        Part filePart = request.getPart("post_img");
        String imageUrl = null;

        if (filePart != null && filePart.getSize() > 0) {
            try (InputStream fileStream = filePart.getInputStream(); ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {

                byte[] data = new byte[1024];
                int bytesRead;
                while ((bytesRead = fileStream.read(data, 0, data.length)) != -1) {
                    buffer.write(data, 0, bytesRead);
                }
                byte[] fileBytes = buffer.toByteArray();

                // Kết nối Cloudinary
                Cloudinary cloudinary = new Cloudinary(ObjectUtils.asMap(
                        "cloud_name", "drlgu6lyi",
                        "api_key", "383278298876465",
                        "api_secret", "c5PTYKA8SAYaLyfmDA5q6fyDweA"
                ));

                // Tải lên tệp lên Cloudinary
                Map<String, Object> uploadResult = cloudinary.uploader().upload(fileBytes, ObjectUtils.asMap("resource_type", "image"));
                imageUrl = uploadResult.get("secure_url").toString();

            } catch (Exception e) {
                e.printStackTrace();
                response.sendRedirect(request.getContextPath() + "/");
                return;
            }
        }
        ThreadDAO d = new ThreadDAO();
        d.update(new Thread(id, content, imageUrl));
        response.sendRedirect(request.getContextPath() + "/");
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
