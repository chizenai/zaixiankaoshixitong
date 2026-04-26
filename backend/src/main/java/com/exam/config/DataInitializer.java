package com.exam.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.entity.User;
import com.exam.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    
    private static final String DEFAULT_PASSWORD = "123456";
    
    @Override
    public void run(String... args) {
        log.info("========================================");
        log.info("正在检查并初始化用户数据...");
        log.info("========================================");
        
        String encodedPassword = passwordEncoder.encode(DEFAULT_PASSWORD);
        log.info("默认密码: {}", DEFAULT_PASSWORD);
        log.info("BCrypt加密后: {}", encodedPassword);
        
        initializeOrUpdateUser("admin", "管理员", 1, encodedPassword);
        initializeOrUpdateUser("teacher", "教师", 2, encodedPassword);
        initializeOrUpdateUser("student", "学生", 3, encodedPassword);
        
        for (int i = 1; i <= 10; i++) {
            initializeOrUpdateUser("student" + i, "学生" + i, 3, encodedPassword);
        }
        
        log.info("========================================");
        log.info("用户账号列表（密码均为: {}）：", DEFAULT_PASSWORD);
        log.info("  管理员: admin");
        log.info("  教师: teacher");
        log.info("  学生: student");
        log.info("  测试学生: student1~student10");
        log.info("========================================");
        log.info("用户数据初始化完成！请使用上述账号登录。");
        log.info("========================================");
    }
    
    private void initializeOrUpdateUser(String username, String nickname, Integer role, String encodedPassword) {
        User existUser = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username)
        );
        
        if (existUser == null) {
            User user = new User();
            user.setUsername(username);
            user.setPassword(encodedPassword);
            user.setNickname(nickname);
            user.setRole(role);
            user.setStatus(1);
            userMapper.insert(user);
            log.info("创建用户: {} ({})", username, nickname);
        } else {
            existUser.setPassword(encodedPassword);
            existUser.setStatus(1);
            userMapper.updateById(existUser);
            log.info("更新用户密码: {} ({})", username, nickname);
        }
    }
}
