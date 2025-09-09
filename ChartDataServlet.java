package controller;

import dal.DBContext;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class ChartDataServlet extends HttpServlet {

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");

		JSONObject jsonResponse = new JSONObject();
		String startDate = (String) request.getSession().getAttribute("startDate");
		String endDate = (String) request.getSession().getAttribute("endDate");

		if (startDate == null || endDate == null) {
			startDate = "2025-02-28";
			endDate = "2025-03-24";
		}
		try (Connection conn = new DBHelper().getConnection()) {
			JSONArray users = getChartData(conn, "SELECT CONVERT(DATE, CreatedAt) AS date, COUNT(*) AS total FROM Users WHERE CreatedAt BETWEEN ? AND ? GROUP BY CONVERT(DATE, CreatedAt) ORDER BY date", startDate, endDate);
			JSONArray threads = getChartData(conn, "SELECT CONVERT(DATE, CreatedAt) AS date, COUNT(*) AS total FROM Threads WHERE CreatedAt BETWEEN ? AND ? GROUP BY CONVERT(DATE, CreatedAt) ORDER BY date", startDate, endDate);
			JSONArray likes = getChartData(conn, "SELECT CONVERT(DATE, CreatedAt) AS date, COUNT(*) AS total FROM Likes WHERE CreatedAt BETWEEN ? AND ? GROUP BY CONVERT(DATE, CreatedAt) ORDER BY date", startDate, endDate);
			JSONArray comments = getChartData(conn, "SELECT CONVERT(DATE, CreatedAt) AS date, COUNT(*) AS total FROM Threads WHERE ParentID IS NOT NULL AND CreatedAt BETWEEN ? AND ? GROUP BY CONVERT(DATE, CreatedAt) ORDER BY date", startDate, endDate);
			JSONArray userStatus = getUserStatusData(conn);

			jsonResponse.put("users", users);
			jsonResponse.put("threads", threads);
			jsonResponse.put("likes", likes);
			jsonResponse.put("comments", comments);
			jsonResponse.put("userStatus", userStatus);
		} catch (Exception e) {
			e.printStackTrace();
		}

		PrintWriter out = response.getWriter();
		out.print(jsonResponse);
		out.flush();
	}

	private JSONArray getChartData(Connection conn, String sql, String startDate, String endDate) throws Exception {
		JSONArray dataArray = new JSONArray();
		Map<String, Integer> dateMap = new LinkedHashMap<>();
		LocalDate start = LocalDate.parse(startDate);
		LocalDate end = LocalDate.parse(endDate);
		while (!start.isAfter(end)) {
			dateMap.put(start.toString(), 0);
			start = start.plusDays(1);
		}

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, startDate);
			ps.setString(2, endDate);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				dateMap.put(rs.getString("date"), rs.getInt("total"));
			}
		}

		for (Map.Entry<String, Integer> entry : dateMap.entrySet()) {
			JSONObject data = new JSONObject();
			data.put("date", entry.getKey());
			data.put("total", entry.getValue());
			dataArray.put(data);
		}

		return dataArray;
	}

	private JSONArray getUserStatusData(Connection conn) throws Exception {
		JSONArray dataArray = new JSONArray();
		String sql = "SELECT Status, COUNT(*) AS Count FROM Users GROUP BY Status";

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				JSONObject data = new JSONObject();
				data.put("status", rs.getString("Status"));
				data.put("count", rs.getInt("Count"));
				dataArray.put(data);
			}
		}
		return dataArray;
	}

	public class DBHelper extends DBContext {

		public Connection getConnection() {
			return super.connection;
		}
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String startDate = request.getParameter("startDate");
		String endDate = request.getParameter("endDate");

		if (startDate != null && endDate != null) {
			request.getSession().setAttribute("startDate", startDate);
			request.getSession().setAttribute("endDate", endDate);
		}

		response.sendRedirect("admin");  // Load lại trang để cập nhật biểu đồ
	}
}


