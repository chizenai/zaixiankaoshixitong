package com.exam.service;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.captcha.generator.RandomGenerator;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class CaptchaService {
    
    private static final ConcurrentHashMap<String, CaptchaEntry> captchaStore = new ConcurrentHashMap<>();
    
    private static final int CAPTCHA_EXPIRE_MINUTES = 5;
    
    @PostConstruct
    public void init() {
    }
    
    @Scheduled(fixedRate = 60000)
    public void cleanExpiredCaptchas() {
        long now = System.currentTimeMillis();
        captchaStore.entrySet().removeIf(entry -> 
            entry.getValue().expireTime < now
        );
    }
    
    public Map<String, Object> generateCaptcha() {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(120, 40, 4, 20);
        captcha.setGenerator(new RandomGenerator("0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ", 4));
        
        String code = captcha.getCode();
        long expireTime = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(CAPTCHA_EXPIRE_MINUTES);
        
        captchaStore.put(uuid, new CaptchaEntry(code.toLowerCase(), expireTime));
        
        byte[] imageBytes = captcha.getImageBytes();
        String base64Image = "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);
        
        Map<String, Object> result = new HashMap<>();
        result.put("uuid", uuid);
        result.put("image", base64Image);
        
        return result;
    }
    
    public boolean validateCaptcha(String uuid, String code) {
        if (uuid == null || code == null || code.trim().isEmpty()) {
            return false;
        }
        
        CaptchaEntry entry = captchaStore.remove(uuid);
        
        if (entry == null) {
            return false;
        }
        
        if (entry.expireTime < System.currentTimeMillis()) {
            return false;
        }
        
        return entry.code.equals(code.toLowerCase());
    }
    
    public boolean isCaptchaRequired(String username) {
        return LoginAttemptService.isCaptchaRequired(username);
    }
    
    public void recordLoginFailure(String username) {
        LoginAttemptService.recordLoginFailure(username);
    }
    
    public void resetLoginAttempts(String username) {
        LoginAttemptService.resetLoginAttempts(username);
    }
    
    @lombok.Data
    @lombok.AllArgsConstructor
    private static class CaptchaEntry {
        private String code;
        private long expireTime;
    }
}
