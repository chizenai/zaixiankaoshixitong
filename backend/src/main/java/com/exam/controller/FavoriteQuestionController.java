package com.exam.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.annotation.LogOperation;
import com.exam.common.Result;
import com.exam.entity.FavoriteQuestion;
import com.exam.security.UserPrincipal;
import com.exam.service.FavoriteQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorite")
@RequiredArgsConstructor
public class FavoriteQuestionController {
    
    private final FavoriteQuestionService favoriteQuestionService;
    
    @PostMapping("/toggle/{questionId}")
    @PreAuthorize("isAuthenticated()")
    @LogOperation(module = "收藏管理", operation = "切换收藏状态")
    public Result<FavoriteQuestion> toggleFavorite(@PathVariable Long questionId,
                                                    @AuthenticationPrincipal UserPrincipal user) {
        return favoriteQuestionService.toggleFavorite(user, questionId);
    }
    
    @GetMapping("/check/{questionId}")
    @PreAuthorize("isAuthenticated()")
    public Result<Boolean> checkFavorite(@PathVariable Long questionId,
                                          @AuthenticationPrincipal UserPrincipal user) {
        return favoriteQuestionService.checkFavorite(user, questionId);
    }
    
    @GetMapping("/list")
    @PreAuthorize("isAuthenticated()")
    public Result<Page<FavoriteQuestion>> getFavoriteList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @AuthenticationPrincipal UserPrincipal user) {
        return favoriteQuestionService.getFavoriteList(user, pageNum, pageSize);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @LogOperation(module = "收藏管理", operation = "取消收藏")
    public Result<Void> removeFavorite(@PathVariable Long id,
                                        @AuthenticationPrincipal UserPrincipal user) {
        return favoriteQuestionService.removeFavorite(user, id);
    }
    
    @DeleteMapping("/batch")
    @PreAuthorize("isAuthenticated()")
    @LogOperation(module = "收藏管理", operation = "批量取消收藏")
    public Result<Void> batchRemoveFavorite(@RequestBody List<Long> ids,
                                             @AuthenticationPrincipal UserPrincipal user) {
        return favoriteQuestionService.batchRemoveFavorite(user, ids);
    }
}
