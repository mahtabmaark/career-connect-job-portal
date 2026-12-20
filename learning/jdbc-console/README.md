# JDBC console module

1. `database/schema.sql` se MySQL database aur tables banao.
2. `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` set karo.
3. Eclipse mein `learning/jdbc-console` ko Existing Maven Project ke roop mein import karo.
4. `com.example.learning.JobJdbcDemo` ko Java Application ke roop mein run karo; terminal alternative: `mvn compile exec:java -Dexec.mainClass=com.example.learning.JobJdbcDemo`.

`DriverManager` connection banata hai; `PreparedStatement` parameterized query chalata hai; `ResultSet` rows padhta hai; try-with-resources resources close karta hai.
