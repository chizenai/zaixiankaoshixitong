package com.exam.service;

import com.exam.common.Result;
import com.exam.dto.PasswordDTO;
import com.exam.entity.User;
import com.exam.exception.BusinessException;
import com.exam.mapper.UserMapper;
import com.exam.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    
    public Result<User> getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }
    
    @Transactional
    public Result<User> updateProfile(User user, UserPrincipal principal) {
        User exist = userMapper.selectById(principal.getUserId());
        if (exist == null) {
            return Result.error("用户不存在");
        }
        
        exist.setNickname(user.getNickname());
        exist.setAvatar(user.getAvatar());
        exist.setEmail(user.getEmail());
        exist.setPhone(user.getPhone());
        exist.setGender(user.getGender());
        
        userMapper.updateById(exist);
        exist.setPassword(null);
        return Result.success(exist, "更新成功");
    }
    
    @Transactional
    public Result<Void> changePassword(PasswordDTO dto, UserPrincipal principal) {
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            return Result.error("两次输入的密码不一致");
        }
        
        if (dto.getNewPassword().length() < 6) {
            return Result.error("密码长度不能少于6位");
        }
        
        User user = userMapper.selectById(principal.getUserId());
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            return Result.error(1004, "原密码错误");
        }
        
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userMapper.updateById(user);
        
        return Result.success(null, "密码修改成功");
    }
}
