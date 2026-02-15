import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class Track extends HttpServlet {

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        String query = request.getParameter("query");
        if (query == null || query.trim().isEmpty()) {
            out.println("{\"ok\":false,\"message\":\"Query is required.\"}");
            out.flush();
            return;
        }

        String trimmed = query.trim();
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection con = getConnection();
                 PreparedStatement ps = con.prepareStatement(
                     "select complaint_id, name, email, complaint_type, description, status from complaints where name = ? or email = ? order by complaint_id desc")) {
                ps.setString(1, trimmed);
                ps.setString(2, trimmed);

                try (ResultSet rs = ps.executeQuery()) {
                    StringBuilder json = new StringBuilder();
                    json.append("{\"ok\":true,\"items\":[");

                    boolean first = true;
                    while (rs.next()) {
                        if (!first) {
                            json.append(",");
                        }
                        first = false;

                        int id = rs.getInt("complaint_id");
                        String name = rs.getString("name");
                        String email = rs.getString("email");
                        String category = rs.getString("complaint_type");
                        String description = rs.getString("description");
                        String status = rs.getString("status");

                        json.append("{\"complaintId\":").append(id)
                            .append(",\"name\":\"").append(escapeJson(name)).append("\"")
                            .append(",\"email\":\"").append(escapeJson(email)).append("\"")
                            .append(",\"category\":\"").append(escapeJson(category)).append("\"")
                            .append(",\"description\":\"").append(escapeJson(description)).append("\"")
                            .append(",\"status\":\"").append(escapeJson(status)).append("\"}");
                    }

                    json.append("]}");
                    out.println(json.toString());
                }
            }
        } catch (Exception e) {
            out.println("{\"ok\":false,\"message\":\"" + escapeJson(e.getMessage()) + "\"}");
        }

        out.flush();
    }

    private Connection getConnection() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/spk";
        String username = "root";
        String password = "1234";
        return DriverManager.getConnection(url, username, password);
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r");
    }
}
