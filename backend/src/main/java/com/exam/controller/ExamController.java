package com.exam.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.Result;
import com.exam.entity.Exam;
import com.exam.entity.ExamQuestion;
import com.exam.entity.Question;
import com.exam.security.UserPrincipal;
import com.exam.service.ExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exam")
@RequiredArgsConstructor
public class ExamController {
    
    private final ExamService examService;
    
    @GetMapping("/list")
    public Result<Page<Exam>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            String keyword,
            @AuthenticationPrincipal UserPrincipal user) {
        return examService.list(pageNum, pageSize, keyword, user);
    }
    
    @GetMapping("/{id}")
    public Result<Exam> getById(@PathVariable Long id) {
        return examService.getById(id);
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<Exam> create(@RequestBody Exam exam,
                                @AuthenticationPrincipal UserPrincipal user) {
        return examService.create(exam, user);
    }
    
    @PostMapping("/from-template/{templateId}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<Exam> createFromTemplate(@PathVariable Long templateId,
                                             @RequestBody Exam exam,
                                             @AuthenticationPrincipal UserPrincipal user) {
        return examService.createFromTemplate(templateId, exam, user);
    }
    
    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<Exam> update(@RequestBody Exam exam) {
        return examService.update(exam);
    }
    
    @PostMapping("/publish/{examId}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<Void> publish(@PathVariable Long examId) {
        return examService.publish(examId);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<Void> delete(@PathVariable Long id) {
        return examService.delete(id);
    }
    
    @GetMapping("/{examId}/questions")
    public Result<List<ExamQuestion>> getExamQuestions(@PathVariable Long examId) {
        return Result.success(examService.getExamQuestions(examId));
    }
    
    @GetMapping("/{examId}/questions/detail")
    public Result<List<Question>> getQuestionsWithDetail(@PathVariable Long examId) {
        return Result.success(examService.getQuestionsWithDetail(examId));
    }
}
