package com.example.jobportal.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController @RequestMapping("/api/ai")
public class AiStatusController {
    private final boolean enabled;
    public AiStatusController(@Value("${app.ai.enabled:false}") boolean enabled){this.enabled=enabled;}
    @GetMapping("/status") public Map<String,Boolean> status(){return Map.of("enabled",enabled);}
}
