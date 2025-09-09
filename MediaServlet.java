package controller;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import dal.UserDAO;
import dal.ThreadDAO;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

@WebServlet(name = "MediaServlet", urlPatterns = {"/upload"})
@MultipartConfig(maxFileSize = 10 * 1024 * 1024) // 10MB
public class MediaServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Kiểm tra định dạng request
        if (!request.getContentType().toLowerCase().startsWith("multipart/")) {
            request.setAttribute("error", "Request must be multipart/form-data");
            request.getRequestDispatcher("testupload.jsp").forward(request, response);
            return;
        }

        Part filePart = request.getPart("file");

        // Kiểm tra xem file có được chọn hay không
        if (filePart == null || filePart.getSize() == 0) {
            request.setAttribute("error", "Please select an image");
            request.getRequestDispatcher("testupload.jsp").forward(request, response);
            return;
        }

        String fileType = request.getParameter("type"); // avatar hoặc thread_media
        String threadID = request.getParameter("threadID");

        // Lấy User ID từ Cookie
        String userID = getUserIdFromCookie(request);
        if (userID == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        try (InputStream fileStream = filePart.getInputStream();
             ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {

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

            // Upload file lên Cloudinary
            Map<String, Object> uploadResult = cloudinary.uploader().upload(fileBytes, ObjectUtils.asMap("resource_type", "image"));
            String imageUrl = uploadResult.get("secure_url").toString();

            // Lưu URL vào database
            if ("avatar".equals(fileType)) {
                new UserDAO().updateAvatarURL(Integer.parseInt(userID), imageUrl);
            } else if ("thread_media".equals(fileType) && threadID != null) {
                new ThreadDAO().insertThreadMedia(Integer.parseInt(threadID), imageUrl);
            }

            // Redirect về trang profile hoặc trang thread
            if ("avatar".equals(fileType)) {
   
            } else {

            }

        } catch (Exception e) {
            request.setAttribute("error", "Upload failed: " + e.getMessage());
            request.getRequestDispatcher("testupload.jsp").forward(request, response);
        }
    }

    private String getUserIdFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if (c.getName().equals("userID")) {
                    return c.getValue();
                }
            }
        }
        return null;
    }
}
