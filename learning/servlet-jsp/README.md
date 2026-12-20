# Servlet + JSP module (Tomcat 10.1)

1. MySQL `database/schema.sql` run karo aur backend wale DB environment variables set karo.
2. Eclipse > Import > Existing Maven Project > `learning/servlet-jsp`.
3. Module folder se `mvn package` chalao; WAR `target/servlet-jsp-demo.war` mein banti hai.
4. WAR ko Tomcat 10.1 mein deploy karo; `http://localhost:8080/servlet-jsp-demo/jobs` kholo.

`JobListServlet` GET request handle karke JDBC se rows laata hai. `request.setAttribute` list JSP ko deta hai; `forward` same request JSP tak bhejta hai; JSTL `<c:forEach>` markup banata hai aur `<c:out>` text escape karta hai.
