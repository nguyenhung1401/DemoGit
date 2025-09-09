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
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.Map;
import model.Thread;
import model.User;
import util.Validator;

@WebServlet(name = "InsertReply", urlPatterns = {"/insertreply"})
@MultipartConfig(maxFileSize = 10 * 1024 * 1024) // 10MB
public class InsertReply extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String content = request.getParameter("user-report");
        String parent_raw = request.getParameter("parentID");
        HttpSession session = request.getSession();
        ThreadDAO d = new ThreadDAO();
        User user = (User) session.getAttribute("session_login");
        int parentID;
        try {
            parentID = Integer.parseInt(parent_raw);

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/");  
            return;
        }
        if (!request.getContentType().toLowerCase().startsWith("multipart/")) {
            response.sendRedirect(request.getContextPath() + "/thread?id=" + parentID);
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
                response.sendRedirect(request.getContextPath() + "/thread?id=" + parentID);
                return;
            }
        }
        Thread t = new Thread(content, user.getId(), imageUrl);
        d.insertReply(t, parentID);
        response.sendRedirect(request.getContextPath() + "/thread?id=" + parentID);

    }

}
