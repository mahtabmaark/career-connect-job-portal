package com.example.jobportal.security;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final JdbcTemplate db;
    public AuthController(JdbcTemplate db) { this.db = db; }
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> register(@Valid @RequestBody Register input, HttpServletRequest request) {
        if (!"CANDIDATE".equals(input.role()) && !"RECRUITER".equals(input.role())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid role");
        try { db.update("INSERT INTO users(full_name,email,password_hash,user_role) VALUES(?,?,?,?)", input.name().trim(), input.email().trim().toLowerCase(), PasswordUtil.hash(input.password()), input.role()); }
        catch (DuplicateKeyException e) { throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already registered"); }
        return loginUser(input.email(), input.password(), request);
    }
    @PostMapping("/login") public Map<String,Object> login(@Valid @RequestBody Login input, HttpServletRequest request) { return loginUser(input.email(),input.password(),request); }
    private Map<String,Object> loginUser(String email,String password,HttpServletRequest request) {
        var rows = db.query("SELECT id,full_name,email,password_hash,user_role AS role FROM users WHERE email=?", (rs,n)->Map.of("id",rs.getLong("id"),"name",rs.getString("full_name"),"email",rs.getString("email"),"hash",rs.getString("password_hash"),"role",rs.getString("role")),email.trim().toLowerCase());
        if (rows.isEmpty() || !PasswordUtil.verify(password,(String)rows.get(0).get("hash"))) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password");
        var user=rows.get(0); request.changeSessionId(); HttpSession session=request.getSession(false); session.setAttribute("userId",user.get("id")); session.setAttribute("role",user.get("role"));
        return Map.of("id",user.get("id"),"name",user.get("name"),"email",user.get("email"),"role",user.get("role"));
    }
    @GetMapping("/me") public Map<String,Object> me(HttpSession session) {
        Object id=session.getAttribute("userId"); if(id==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return db.query("SELECT id,full_name,email,user_role FROM users WHERE id=?",rs->{if(!rs.next()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);return Map.of("id",rs.getLong("id"),"name",rs.getString("full_name"),"email",rs.getString("email"),"role",rs.getString("user_role"));},id);
    }
    @PostMapping("/logout") @ResponseStatus(HttpStatus.NO_CONTENT) public void logout(HttpSession session) { session.invalidate(); }
    public record Register(@NotBlank @Size(max=120) String name,@Email @NotBlank String email,@NotBlank @Size(min=10,max=100) String password,@NotBlank @Pattern(regexp="CANDIDATE|RECRUITER") String role) {}
    public record Login(@Email @NotBlank String email,@NotBlank String password) {}
}
