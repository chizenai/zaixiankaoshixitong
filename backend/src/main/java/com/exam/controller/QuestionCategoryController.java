package com.exam.controller;

import com.exam.common.Result;
import com.exam.entity.QuestionCategory;
import com.exam.security.UserPrincipal;
import com.exam.service.QuestionCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/question-category")
@RequiredArgsConstructor
public class QuestionCategoryController {
    
    private final QuestionCategoryService categoryService;
    
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<List<QuestionCategory>> list() {
        return categoryService.list();
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<QuestionCategory> add(@RequestBody QuestionCategory category,
                                         @AuthenticationPrincipal UserPrincipal user) {
        return categoryService.add(category, user);
    }
    
    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<QuestionCategory> update(@RequestBody QuestionCategory category) {
        return categoryService.update(category);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<Void> delete(@PathVariable Long id) {
        return categoryService.delete(id);
    }
}
