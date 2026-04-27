package com.exam.service;

import jakarta.annotation.PostConstruct;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class LoginAttemptService {
    
    private static final ConcurrentHashMap<String, LoginAttemptEntry> loginAttemptStore = new ConcurrentHashMap<>();
    
    private static final int MAX_ATTEMPTS = 3;
    private static final int LOCK_MINUTES = 15;
    
    @PostConstruct
    public void init() {
    }
    
    @Scheduled(fixedRate = 60000)
    public void cleanExpiredAttempts() {
        long now = System.currentTimeMillis();
        loginAttemptStore.entrySet().removeIf(entry -> 
            entry.getValue().lastAttemptTime < now - TimeUnit.MINUTES.toMillis(LOCK_MINUTES)
        );
    }
    
    public static void recordLoginFailure(String username) {
        if (username == null || username.trim().isEmpty()) {
            return;
        }
        
        LoginAttemptEntry entry = loginAttemptStore.get(username);
        if (entry == null) {
            entry = new LoginAttemptEntry(0, System.currentTimeMillis());
        }
        
        entry.attemptCount++;
        entry.lastAttemptTime = System.currentTimeMillis();
        loginAttemptStore.put(username, entry);
    }
    
    public static void resetLoginAttempts(String username) {
        if (username != null) {
            loginAttemptStore.remove(username);
        }
    }
    
    public static boolean isCaptchaRequired(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        
        LoginAttemptEntry entry = loginAttemptStore.get(username);
        if (entry == null) {
            return false;
        }
        
        long lockExpireTime = entry.lastAttemptTime + TimeUnit.MINUTES.toMillis(LOCK_MINUTES);
        if (System.currentTimeMillis() > lockExpireTime) {
            loginAttemptStore.remove(username);
            return false;
        }
        
        return entry.attemptCount >= MAX_ATTEMPTS;
    }
    
    public static int getRemainingAttempts(String username) {
        if (username == null || username.trim().isEmpty()) {
            return MAX_ATTEMPTS;
        }
        
        LoginAttemptEntry entry = loginAttemptStore.get(username);
        if (entry == null) {
            return MAX_ATTEMPTS;
        }
        
        return Math.max(0, MAX_ATTEMPTS - entry.attemptCount);
    }
    
    @lombok.Data
    @lombok.AllArgsConstructor
    private static class LoginAttemptEntry {
        private int attemptCount;
        private long lastAttemptTime;
    }
}
