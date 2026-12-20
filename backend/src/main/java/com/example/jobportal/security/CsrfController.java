package com.example.jobportal.security;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;

@RestController @RequestMapping("/api/auth")
public class CsrfController {
    private static final SecureRandom RANDOM=new SecureRandom();
    @GetMapping("/csrf") public Map<String,String> token(HttpSession session) {
        String token=(String)session.getAttribute("csrfToken");
        if(token==null) { byte[] bytes=new byte[32];RANDOM.nextBytes(bytes);token=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);session.setAttribute("csrfToken",token); }
        return Map.of("token",token);
    }
}
