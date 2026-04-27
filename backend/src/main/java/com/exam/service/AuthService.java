package com.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.common.Result;
import com.exam.dto.LoginDTO;
import com.exam.entity.User;
import com.exam.mapper.UserMapper;
import com.exam.util.JwtUtil;
import com.exam.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final CaptchaService captchaService;
    
    public Result<LoginVO> login(LoginDTO loginDTO) {
        String username = loginDTO.getUsername();
        
        boolean captchaProvided = loginDTO.getCaptchaUuid() != null && !loginDTO.getCaptchaUuid().trim().isEmpty()
                && loginDTO.getCaptcha() != null && !loginDTO.getCaptcha().trim().isEmpty();
        
        if (captchaProvided || LoginAttemptService.isCaptchaRequired(username)) {
            if (loginDTO.getCaptcha() == null || loginDTO.getCaptcha().trim().isEmpty()) {
                return Result.error(1004, "需要验证码");
            }
            
            if (!captchaService.validateCaptcha(loginDTO.getCaptchaUuid(), loginDTO.getCaptcha())) {
                return Result.error(1005, "验证码错误");
            }
        }
        
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username)
        );
        
        if (user == null) {
            LoginAttemptService.recordLoginFailure(username);
            return Result.error(1002, "用户不存在");
        }
        
        if (user.getStatus() != 1) {
            LoginAttemptService.recordLoginFailure(username);
            return Result.error(1003, "用户已被禁用");
        }
        
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            LoginAttemptService.recordLoginFailure(username);
            int remaining = LoginAttemptService.getRemainingAttempts(username);
            if (remaining > 0) {
                return Result.error(1001, "用户名或密码错误，剩余 " + remaining + " 次机会");
            } else {
                return Result.error(1001, "用户名或密码错误，请输入验证码");
            }
        }
        
        LoginAttemptService.resetLoginAttempts(username);
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        LoginVO loginVO = LoginVO.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .role(user.getRole())
                .token(token)
                .build();
        
        return Result.success(loginVO, "登录成功");
    }
    
    public Result<Map<String, Object>> checkCaptchaRequired(String username) {
        Map<String, Object> result = new HashMap<>();
        result.put("captchaRequired", LoginAttemptService.isCaptchaRequired(username));
        result.put("remainingAttempts", LoginAttemptService.getRemainingAttempts(username));
        return Result.success(result);
    }
    
    public Result<User> getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }
}
