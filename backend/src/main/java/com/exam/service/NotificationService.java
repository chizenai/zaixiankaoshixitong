package com.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.Result;
import com.exam.entity.Notification;
import com.exam.mapper.NotificationMapper;
import com.exam.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {
    
    private final NotificationMapper notificationMapper;
    
    @Transactional
    public Result<Notification> create(Notification notification, UserPrincipal user) {
        if (!StringUtils.hasText(notification.getTitle())) {
            return Result.error(400, "通知标题不能为空");
        }
        if (!StringUtils.hasText(notification.getContent())) {
            return Result.error(400, "通知内容不能为空");
        }
        
        notification.setCreatorId(user.getUserId());
        notification.setCreatorName(user.getUsername());
        notification.setStatus(1);
        
        if (notification.getExpireTime() == null) {
            notification.setExpireTime(LocalDateTime.now().plusDays(7));
        }
        
        notificationMapper.insert(notification);
        return Result.success(notification, "通知创建成功");
    }
    
    @Transactional
    public Result<Notification> update(Notification notification) {
        Notification exist = notificationMapper.selectById(notification.getId());
        if (exist == null) {
            return Result.error(404, "通知不存在");
        }
        
        notificationMapper.updateById(notification);
        return Result.success(notification, "通知更新成功");
    }
    
    @Transactional
    public Result<Void> delete(Long id) {
        Notification exist = notificationMapper.selectById(id);
        if (exist == null) {
            return Result.error(404, "通知不存在");
        }
        
        notificationMapper.deleteById(id);
        return Result.success();
    }
    
    public Result<Page<Notification>> list(Integer pageNum, Integer pageSize, UserPrincipal user) {
        Page<Notification> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getCreatorId, user.getUserId())
                .orderByDesc(Notification::getCreateTime);
        
        Page<Notification> result = notificationMapper.selectPage(page, wrapper);
        return Result.success(result);
    }
    
    public Result<List<Notification>> getActiveNotifications(UserPrincipal user) {
        try {
            LocalDateTime now = LocalDateTime.now();
            
            LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
            
            if (user.getRole() == 1) {
                wrapper.eq(Notification::getStatus, 1)
                        .gt(Notification::getExpireTime, now)
                        .orderByDesc(Notification::getCreateTime);
            } else {
                wrapper.eq(Notification::getStatus, 1)
                        .gt(Notification::getExpireTime, now)
                        .and(w -> w
                            .isNull(Notification::getTargetClassId)
                            .or().eq(Notification::getTargetClassId, 0)
                        )
                        .orderByDesc(Notification::getCreateTime);
            }
            
            List<Notification> result = notificationMapper.selectList(wrapper);
            return Result.success(result);
        } catch (Exception e) {
            return Result.success(java.util.Collections.emptyList());
        }
    }
    
    public Result<Long> getUnreadCount(UserPrincipal user) {
        try {
            LocalDateTime now = LocalDateTime.now();
            
            LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
            
            if (user.getRole() == 1) {
                wrapper.eq(Notification::getStatus, 1)
                        .gt(Notification::getExpireTime, now);
            } else {
                wrapper.eq(Notification::getStatus, 1)
                        .gt(Notification::getExpireTime, now)
                        .and(w -> w
                            .isNull(Notification::getTargetClassId)
                            .or().eq(Notification::getTargetClassId, 0)
                        );
            }
            
            Long count = notificationMapper.selectCount(wrapper);
            return Result.success(count);
        } catch (Exception e) {
            return Result.success(0L);
        }
    }
    
    public Result<Notification> getById(Long id) {
        Notification notification = notificationMapper.selectById(id);
        if (notification == null) {
            return Result.error(404, "通知不存在");
        }
        return Result.success(notification);
    }
}
