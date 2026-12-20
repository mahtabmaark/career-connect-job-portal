package com.example.jobportal.admin;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/admin")
public class AdminController {
    private final JdbcTemplate db; public AdminController(JdbcTemplate db){this.db=db;}
    @GetMapping("/summary") public Map<String,Object> summary(){
        return Map.of("users",db.queryForObject("SELECT COUNT(*) FROM users",Long.class),"jobs",db.queryForObject("SELECT COUNT(*) FROM jobs",Long.class),"applications",db.queryForObject("SELECT COUNT(*) FROM applications",Long.class));
    }
}
