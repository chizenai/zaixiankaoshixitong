package com.exam.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.annotation.LogOperation;
import com.exam.common.Result;
import com.exam.dto.BatchUpdateCategoryDTO;
import com.exam.dto.QuestionQueryDTO;
import com.exam.entity.Question;
import com.exam.security.UserPrincipal;
import com.exam.service.QuestionImportExportService;
import com.exam.service.QuestionService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/question")
@RequiredArgsConstructor
public class QuestionController {
    
    private final QuestionService questionService;
    private final QuestionImportExportService importExportService;
    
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
    @LogOperation(module = "题库管理", operation = "新增题目")
    public Result<Question> add(@Valid @RequestBody Question question,
                                @AuthenticationPrincipal UserPrincipal user) {
        return questionService.add(question, user);
    }
    
    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    @LogOperation(module = "题库管理", operation = "修改题目")
    public Result<Question> update(@RequestBody Question question) {
        return questionService.update(question);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    @LogOperation(module = "题库管理", operation = "删除题目")
    public Result<Void> delete(@PathVariable Long id) {
        return questionService.delete(id);
    }
    
    @DeleteMapping("/batch")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    @LogOperation(module = "题库管理", operation = "批量删除题目")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        return questionService.batchDelete(ids);
    }
    
    @PutMapping("/batch/category")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    @LogOperation(module = "题库管理", operation = "批量修改分类")
    public Result<Void> batchUpdateCategory(@RequestBody BatchUpdateCategoryDTO dto) {
        return questionService.batchUpdateCategory(dto.getIds(), dto.getCategoryId());
    }
    
    @PostMapping("/import/excel")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    @LogOperation(module = "题库管理", operation = "Excel导入题目")
    public Result<Map<String, Object>> importFromExcel(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserPrincipal user) {
        try {
            Map<String, Object> result = importExportService.importFromExcel(file, user);
            return Result.success(result, "导入完成");
        } catch (IOException e) {
            return Result.error(500, "导入失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/import/word")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    @LogOperation(module = "题库管理", operation = "Word导入题目")
    public Result<Map<String, Object>> importFromWord(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserPrincipal user) {
        try {
            Map<String, Object> result = importExportService.importFromWord(file, user);
            return Result.success(result, "导入完成");
        } catch (IOException e) {
            return Result.error(500, "导入失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/export/excel")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    @LogOperation(module = "题库管理", operation = "导出题目")
    public void exportToExcel(
            @RequestParam(required = false) List<Long> ids,
            HttpServletResponse response) {
        try {
            importExportService.exportToExcel(ids, response);
        } catch (IOException e) {
            throw new RuntimeException("导出失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/export/template")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    @LogOperation(module = "题库管理", operation = "导出题目模板")
    public void exportTemplate(HttpServletResponse response) {
        try {
            importExportService.exportToExcel(null, response);
        } catch (IOException e) {
            throw new RuntimeException("导出模板失败: " + e.getMessage());
        }
    }
}
