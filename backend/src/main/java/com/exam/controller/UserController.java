package com.exam.controller;

import com.exam.common.Result;
import com.exam.dto.PasswordDTO;
import com.exam.entity.User;
import com.exam.security.UserPrincipal;
import com.exam.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    @GetMapping("/profile")
    public Result<User> getProfile(@AuthenticationPrincipal UserPrincipal user) {
        return userService.getProfile(user.getUserId());
    }
    
    @PutMapping("/profile")
    public Result<User> updateProfile(@RequestBody User user,
                                        @AuthenticationPrincipal UserPrincipal principal) {
        return userService.updateProfile(user, principal);
    }
    
    @PostMapping("/change-password")
    public Result<Void> changePassword(@Valid @RequestBody PasswordDTO dto,
                                         @AuthenticationPrincipal UserPrincipal principal) {
        return userService.changePassword(dto, principal);
    }
}
