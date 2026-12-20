package com.example.jobportal.security;

import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.security.MessageDigest;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    @Override public boolean preHandle(HttpServletRequest request,HttpServletResponse response,Object handler) {
        String path=request.getRequestURI(), method=request.getMethod();
        if (method.equals("OPTIONS")) return true;
        boolean readOnly=method.equals("GET")||method.equals("HEAD")||method.equals("OPTIONS");
        if(readOnly && (path.equals("/api/auth/csrf")||path.equals("/api/ai/status")||path.startsWith("/api/jobs"))) return true;
        HttpSession session=request.getSession(false);
        if(!readOnly) {
            Object expected=session==null?null:session.getAttribute("csrfToken");
            String supplied=request.getHeader("X-CSRF-TOKEN");
            if(!(expected instanceof String) || supplied==null || !MessageDigest.isEqual(((String)expected).getBytes(java.nio.charset.StandardCharsets.UTF_8),supplied.getBytes(java.nio.charset.StandardCharsets.UTF_8))) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Invalid CSRF token");
        }
        if(path.startsWith("/api/auth/")) return true;
        Object role=session==null?null:session.getAttribute("role");
        if(role==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Login required");
        if(path.startsWith("/api/admin/") && !role.equals("ADMIN")) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Admin only");
        return true;
    }
}
