import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

import java.sql.*;

public class Hello extends HttpServlet {



    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException{
        response.getWriter().println("GET request received. Please use POST method.");
    }
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException{

        System.out.println("POST request received");
        Connection con = null;
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("Driver loaded");

            String url = "jdbc:mysql://localhost:3306/spk";
            String username = "root";
            String password = "1234";

            con = DriverManager.getConnection(url, username, password);
            System.out.println("Database connected: " + con.getCatalog());

            String name=request.getParameter("name");
            String email=request.getParameter("email");
            String password1=request.getParameter("password");
            String category=request.getParameter("category");
            String description=request.getParameter("complaint_description");
            System.out.println("Parameters: "+name+","+email+","+password1+","+category+","+description);
            
            PreparedStatement ps = con.prepareStatement("insert into complaints (name, email, complaint_type, description, status) values(?,?,?,?,?)");
            ps.setString(1,name);
            ps.setString(2,email);
            ps.setString(3, category);
            ps.setString(4, description);
            ps.setString(5, "pending");
            
            ps.executeUpdate();
            con.commit();
            System.out.println("Data inserted successfully");

            out.println("<html><body><h1>Hello "+name+"!</h1><br><br><h2>Complaint registered successfully!</h2></body></html>");
            out.flush();
            
            ps.close();
            con.close();
        } catch (ClassNotFoundException e) {
            System.out.println("Driver not found!");
            e.printStackTrace();
            out.println("<html><body><h1>Error: Database driver not found</h1></body></html>");
            out.flush();
        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
            e.printStackTrace();
            out.println("<html><body><h1>Error: Database connection failed</h1></body></html>");
            out.flush();
        }
    }
}