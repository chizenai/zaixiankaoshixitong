package com.exam.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.annotation.LogOperation;
import com.exam.common.Result;
import com.exam.entity.Notification;
import com.exam.security.UserPrincipal;
import com.exam.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notification")
@RequiredArgsConstructor
public class NotificationController {
    
    private final NotificationService notificationService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    @LogOperation(module = "通知管理", operation = "创建通知")
    public Result<Notification> create(@Valid @RequestBody Notification notification,
                                        @AuthenticationPrincipal UserPrincipal user) {
        return notificationService.create(notification, user);
    }
    
    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    @LogOperation(module = "通知管理", operation = "更新通知")
    public Result<Notification> update(@RequestBody Notification notification) {
        return notificationService.update(notification);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    @LogOperation(module = "通知管理", operation = "删除通知")
    public Result<Void> delete(@PathVariable Long id) {
        return notificationService.delete(id);
    }
    
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<Page<Notification>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @AuthenticationPrincipal UserPrincipal user) {
        return notificationService.list(pageNum, pageSize, user);
    }
    
    @GetMapping("/active")
    @PreAuthorize("isAuthenticated()")
    public Result<List<Notification>> getActiveNotifications(@AuthenticationPrincipal UserPrincipal user) {
        return notificationService.getActiveNotifications(user);
    }
    
    @GetMapping("/unread-count")
    @PreAuthorize("isAuthenticated()")
    public Result<Long> getUnreadCount(@AuthenticationPrincipal UserPrincipal user) {
        return notificationService.getUnreadCount(user);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Result<Notification> getById(@PathVariable Long id) {
        return notificationService.getById(id);
    }
}
