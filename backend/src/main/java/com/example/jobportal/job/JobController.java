package com.example.jobportal.job;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import java.sql.Statement;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Map;

@RestController @RequestMapping("/api/jobs")
public class JobController {
    private final JdbcTemplate db;
    public JobController(JdbcTemplate db) { this.db=db; }
    @GetMapping public List<Map<String,Object>> list(@RequestParam(required=false) String search) {
        String q="%"+(search==null?"":search.trim())+"%";
        return db.query("SELECT id,title,company,location,description,created_at FROM jobs WHERE is_active=1 AND (UPPER(title) LIKE UPPER(?) OR UPPER(company) LIKE UPPER(?) OR UPPER(location) LIKE UPPER(?)) ORDER BY created_at DESC",(rs,n)->jobRow(rs),q,q,q);
    }
    @GetMapping("/mine") public List<Map<String,Object>> mine(HttpSession session) {
        if(!"RECRUITER".equals(session.getAttribute("role"))) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return db.query("SELECT id,title,company,location,description,created_at FROM jobs WHERE recruiter_id=? AND is_active=1 ORDER BY created_at DESC",(rs,n)->jobRow(rs),session.getAttribute("userId"));
    }
    @GetMapping("/{id}") public Map<String,Object> get(@PathVariable long id) { return db.query("SELECT id,title,company,location,description,created_at FROM jobs WHERE id=? AND is_active=1",rs->{if(!rs.next()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);return jobRow(rs);},id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> create(@Valid @RequestBody JobInput input,HttpSession session) {
        long recruiter=(Long)session.getAttribute("userId");
        KeyHolder keys=new GeneratedKeyHolder();
        db.update(connection->{var ps=connection.prepareStatement("INSERT INTO jobs(recruiter_id,title,company,location,description) VALUES(?,?,?,?,?)",Statement.RETURN_GENERATED_KEYS);ps.setLong(1,recruiter);ps.setString(2,input.title().trim());ps.setString(3,input.company().trim());ps.setString(4,input.location().trim());ps.setString(5,input.description().trim());return ps;},keys);
        Number id=keys.getKey();
        if(id==null) throw new IllegalStateException("Database did not return the new job ID");
        return db.query("SELECT id,title,company,location,description,created_at FROM jobs WHERE id=?",rs->{rs.next();return jobRow(rs);},id.longValue());
    }
    @PutMapping("/{id}") public Map<String,Object> update(@PathVariable long id,@Valid @RequestBody JobInput input,HttpSession session) {
        long recruiter=(Long)session.getAttribute("userId");
        Long owned=db.queryForObject("SELECT COUNT(*) FROM jobs WHERE id=? AND recruiter_id=? AND is_active=1",Long.class,id,recruiter);
        if(owned==null || owned==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Job not found or not yours");
        db.update("UPDATE jobs SET title=?,company=?,location=?,description=? WHERE id=? AND recruiter_id=?",input.title().trim(),input.company().trim(),input.location().trim(),input.description().trim(),id,recruiter);
        return db.query("SELECT id,title,company,location,description,created_at FROM jobs WHERE id=?",rs->{rs.next();return jobRow(rs);},id);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void close(@PathVariable long id,HttpSession session) {
        long recruiter=(Long)session.getAttribute("userId");
        if(db.update("UPDATE jobs SET is_active=0 WHERE id=? AND recruiter_id=?",id,recruiter)==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
    private Map<String,Object> jobRow(java.sql.ResultSet rs) throws java.sql.SQLException { Map<String,Object> row=new java.util.LinkedHashMap<>(); row.put("id",rs.getLong("id"));row.put("title",rs.getString("title"));row.put("company",rs.getString("company"));row.put("location",rs.getString("location"));row.put("description",rs.getString("description"));row.put("createdAt",rs.getTimestamp("created_at").toInstant().toString());return row; }
    public record JobInput(@NotBlank @Size(max=150) String title,@NotBlank @Size(max=150) String company,@NotBlank @Size(max=120) String location,@NotBlank @Size(max=10000) String description) {}
}
