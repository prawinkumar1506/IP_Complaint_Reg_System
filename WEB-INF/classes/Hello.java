import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class Hello extends HttpServlet {
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException{
        String name=request.getParameter("name");

        response.setContentType("text/html");
        
        PrintWriter out=response.getWriter();
        
        out.println("<html><body><h1>Hello "+name+"!</h1></body></html>");
    }
}