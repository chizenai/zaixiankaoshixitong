package com.exam.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.Result;
import com.exam.dto.QuestionQueryDTO;
import com.exam.entity.Question;
import com.exam.security.UserPrincipal;
import com.exam.service.QuestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/question")
@RequiredArgsConstructor
public class QuestionController {
    
    private final QuestionService questionService;
    
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<Page<Question>> list(QuestionQueryDTO queryDTO, 
                                        @AuthenticationPrincipal UserPrincipal user) {
        return questionService.list(queryDTO, user);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<Question> getById(@PathVariable Long id) {
        return questionService.getById(id);
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<Question> add(@Valid @RequestBody Question question,
                                @AuthenticationPrincipal UserPrincipal user) {
        return questionService.add(question, user);
    }
    
    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<Question> update(@RequestBody Question question) {
        return questionService.update(question);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<Void> delete(@PathVariable Long id) {
        return questionService.delete(id);
    }
    
    @DeleteMapping("/batch")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        return questionService.batchDelete(ids);
    }
}
