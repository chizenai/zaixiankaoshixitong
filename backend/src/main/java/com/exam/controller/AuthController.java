package com.exam.controller;

import com.exam.common.Result;
import com.exam.dto.LoginDTO;
import com.exam.entity.User;
import com.exam.security.UserPrincipal;
import com.exam.service.AuthService;
import com.exam.vo.LoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        return authService.login(loginDTO);
    }
    
    @GetMapping("/info")
    public Result<User> getUserInfo(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        if (userPrincipal == null) {
            return Result.error(401, "未登录");
        }
        return authService.getUserInfo(userPrincipal.getUserId());
    }
    
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }
}
