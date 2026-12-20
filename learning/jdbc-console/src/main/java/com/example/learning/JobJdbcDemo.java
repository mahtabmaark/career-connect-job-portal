package com.example.learning;
import java.sql.*;
public class JobJdbcDemo {
 public static void main(String[] args) throws SQLException {
  String url=System.getenv().getOrDefault("DB_URL","jdbc:mysql://localhost:3306/job_portal");
  String user=System.getenv().getOrDefault("DB_USERNAME","root");
  String pass=System.getenv().getOrDefault("DB_PASSWORD","");
  try(Connection c=DriverManager.getConnection(url,user,pass)) {
   String sql="SELECT id,title,company FROM jobs ORDER BY created_at DESC";
   try(PreparedStatement ps=c.prepareStatement(sql); ResultSet rs=ps.executeQuery()) {
    while(rs.next()) System.out.printf("%d | %s | %s%n",rs.getLong("id"),rs.getString("title"),rs.getString("company"));
   }
  }
 }
}
