package controller;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import dal.ThreadDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.IOException;
import model.Thread;
import model.User;
import util.Validator;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Map;

@WebServlet(name = "InsertThread", urlPatterns = {"/insert"})
@MultipartConfig(maxFileSize = 10 * 1024 * 1024) // 10MB
public class InsertThread extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = Validator.getLoggedInUser(request, response);
        if (user == null) {
            return;
        }
        request.setAttribute("user", user);
        request.getRequestDispatcher("Add_thread.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String content = request.getParameter("content");
        String option = request.getParameter("option");
        HttpSession session = request.getSession();
        ThreadDAO d = new ThreadDAO();
        User user = (User) session.getAttribute("session_login");
        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        if (!request.getContentType().toLowerCase().startsWith("multipart/")) {
            request.setAttribute("error", "Request must be multipart/form-data");
            request.getRequestDispatcher("Add_thread.jsp").forward(request, response);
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
                request.setAttribute("error", "Upload failed: " + e.getMessage());
                request.getRequestDispatcher("Add_thread.jsp").forward(request, response);
                return;
            }
        }

        Thread t = new Thread(content, user.getId(), imageUrl);
        d.insertPost(t);
        if (option.equals("Add post from profile")) {
            response.sendRedirect(request.getContextPath() + "/user");
        } else {
            response.sendRedirect(request.getContextPath() + "/");
        }

    }

}
