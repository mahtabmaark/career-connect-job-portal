package com.example.learning;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.*;
@WebServlet("/jobs")
public class JobListServlet extends HttpServlet {
 @Override protected void doGet(HttpServletRequest request,HttpServletResponse response) throws ServletException,IOException {
  String url=System.getenv().getOrDefault("DB_URL","jdbc:mysql://localhost:3306/job_portal");
  String user=System.getenv().getOrDefault("DB_USERNAME","root");
  String pass=System.getenv().getOrDefault("DB_PASSWORD","");
  List<JobRow> jobs=new ArrayList<>();
  try(Connection c=DriverManager.getConnection(url,user,pass); PreparedStatement ps=c.prepareStatement("SELECT title,company,location FROM jobs WHERE is_active=1 ORDER BY created_at DESC"); ResultSet rs=ps.executeQuery()) {
   while(rs.next()) jobs.add(new JobRow(rs.getString("title"),rs.getString("company"),rs.getString("location")));
  } catch(SQLException ex) { throw new ServletException("Could not load jobs",ex); }
  request.setAttribute("jobs",jobs);
  request.getRequestDispatcher("/WEB-INF/jobs.jsp").forward(request,response);
 }
 public static class JobRow {
  private final String title,company,location;
  public JobRow(String title,String company,String location){this.title=title;this.company=company;this.location=location;}
  public String getTitle(){return title;}
  public String getCompany(){return company;}
  public String getLocation(){return location;}
 }
}
