package com.exam.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.Result;
import com.exam.dto.ExamTemplateDTO;
import com.exam.entity.ExamTemplate;
import com.exam.security.UserPrincipal;
import com.exam.service.ExamTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/exam-template")
@RequiredArgsConstructor
public class ExamTemplateController {
    
    private final ExamTemplateService templateService;
    
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<Page<ExamTemplate>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            String keyword) {
        return templateService.list(pageNum, pageSize, keyword);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<ExamTemplate> getById(@PathVariable Long id) {
        return templateService.getById(id);
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<ExamTemplate> add(@RequestBody ExamTemplateDTO dto,
                                      @AuthenticationPrincipal UserPrincipal user) {
        return templateService.add(dto, user);
    }
    
    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<ExamTemplate> update(@RequestBody ExamTemplateDTO dto) {
        return templateService.update(dto);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<Void> delete(@PathVariable Long id) {
        return templateService.delete(id);
    }
}
