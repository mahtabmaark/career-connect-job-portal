package com.example.jobportal.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final AuthInterceptor auth; private final String frontendOrigin;
    public WebConfig(AuthInterceptor auth,@Value("${app.frontend-origin:http://localhost:5173}") String frontendOrigin) { this.auth=auth; this.frontendOrigin=frontendOrigin; }
    @Override public void addInterceptors(InterceptorRegistry registry) { registry.addInterceptor(auth).addPathPatterns("/api/**"); }
    @Override public void addCorsMappings(CorsRegistry registry) { registry.addMapping("/api/**").allowedOrigins(frontendOrigin).allowedMethods("GET","POST","PUT","PATCH","DELETE","OPTIONS").allowCredentials(true).allowedHeaders("Content-Type","X-CSRF-TOKEN"); }
}
