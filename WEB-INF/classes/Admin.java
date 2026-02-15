import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.sql.*;

public class Admin extends HttpServlet{
    private static final String ADMIN_NAME = "admin";
    private static final String ADMIN_PASS = "admin123";

    public void doGet (HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException{
        if (!isLoggedIn(request)) {
            response.sendRedirect("admin.html");
            return;
        }
        renderAdminPage(response, "");
    }

    public void doPost (HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException{
        String action = request.getParameter("action");

        if ("update".equals(action)) {
            if (!isLoggedIn(request)) {
                response.sendRedirect("admin.html");
                return;
            }
            handleUpdate(request, response);
            return;
        }

        String aname = request.getParameter("aname");
        String apass = request.getParameter("apass");
        if (ADMIN_NAME.equals(aname) && ADMIN_PASS.equals(apass)) {
            HttpSession session = request.getSession(true);
            session.setAttribute("adminLoggedIn", Boolean.TRUE);
            renderAdminPage(response, "Welcome back, admin.");
        } else {
            renderLoginFailed(response);
        }
    }

    private boolean isLoggedIn(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && Boolean.TRUE.equals(session.getAttribute("adminLoggedIn"));
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String complaintId = request.getParameter("complaint_id");
        String status = request.getParameter("status");

        if (complaintId == null || complaintId.trim().isEmpty()) {
            renderAdminPage(response, "Missing complaint id.");
            return;
        }

        String message = "Status updated.";
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection con = getConnection();
                 PreparedStatement ps = con.prepareStatement(
                     "update complaints set status = ? where complaint_id = ?")) {
                ps.setString(1, status == null ? "pending" : status);
                ps.setInt(2, Integer.parseInt(complaintId));
                ps.executeUpdate();
            }
        } catch (Exception e) {
            message = "Update failed: " + e.getMessage();
        }

        renderAdminPage(response, message);
    }

    private Connection getConnection() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/spk";
        String username = "root";
        String password = "1234";
        return DriverManager.getConnection(url, username, password);
    }

    private void renderLoginFailed(HttpServletResponse response) throws IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        out.println("<html><head><title>Admin</title><link rel=\"stylesheet\" href=\"style.css\"></head>");
        out.println("<body><div class=\"page single\"><section class=\"panel\">");
        out.println("<h1>Admin Login</h1>");
        out.println("<p class=\"error-msg\">Invalid credentials. Please try again.</p>");
        out.println("<a class=\"secondary\" href=\"admin.html\">Back to login</a>");
        out.println("</section></div></body></html>");
        out.flush();
    }

    private void renderAdminPage(HttpServletResponse response, String message) throws IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        out.println("<html><head><title>Admin Dashboard</title><link rel=\"stylesheet\" href=\"style.css\"></head>");
        out.println("<body><div class=\"page single\"><section class=\"panel\">");
        out.println("<h1>Complaint Dashboard</h1>");
        if (message != null && !message.isEmpty()) {
            out.println("<p class=\"muted\">" + escapeHtml(message) + "</p>");
        }
        out.println("<div class=\"table-wrap\">");
        out.println("<table><thead><tr><th>ID</th><th>Name</th><th>Email</th><th>Category</th><th>Description</th><th>Status</th><th>Update</th></tr></thead><tbody>");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection con = getConnection();
                 PreparedStatement ps = con.prepareStatement(
                     "select complaint_id, name, email, complaint_type, description, status from complaints order by complaint_id desc");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("complaint_id");
                    String name = rs.getString("name");
                    String email = rs.getString("email");
                    String category = rs.getString("complaint_type");
                    String description = rs.getString("description");
                    String status = rs.getString("status");

                    out.println("<tr>");
                    out.println("<td>#" + id + "</td>");
                    out.println("<td>" + escapeHtml(name) + "</td>");
                    out.println("<td>" + escapeHtml(email) + "</td>");
                    out.println("<td>" + escapeHtml(category) + "</td>");
                    out.println("<td>" + escapeHtml(description) + "</td>");
                    out.println("<td><span class=\"status " + ("resolved".equalsIgnoreCase(status) ? "resolved" : "pending") + "\">" + escapeHtml(status) + "</span></td>");
                    out.println("<td>");
                    out.println("<form class=\"inline-form\" method=\"post\" action=\"admin\">");
                    out.println("<input type=\"hidden\" name=\"action\" value=\"update\">");
                    out.println("<input type=\"hidden\" name=\"complaint_id\" value=\"" + id + "\">");
                    out.println("<select name=\"status\">");
                    out.println("<option value=\"pending\"" + ("pending".equalsIgnoreCase(status) ? " selected" : "") + ">pending</option>");
                    out.println("<option value=\"resolved\"" + ("resolved".equalsIgnoreCase(status) ? " selected" : "") + ">resolved</option>");
                    out.println("</select>");
                    out.println("<button type=\"submit\" class=\"secondary\">Save</button>");
                    out.println("</form>");
                    out.println("</td>");
                    out.println("</tr>");
                }
            }
        } catch (Exception e) {
            out.println("<tr><td colspan=\"7\">Error loading complaints: " + escapeHtml(e.getMessage()) + "</td></tr>");
        }

        out.println("</tbody></table></div>");
        out.println("</section></div></body></html>");
        out.flush();
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }
}