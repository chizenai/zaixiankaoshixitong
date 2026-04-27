package com.exam.controller;

import com.exam.common.Result;
import com.exam.entity.ExamRecord;
import com.exam.security.UserPrincipal;
import com.exam.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {
    
    private final StatisticsService statisticsService;
    
    @GetMapping("/my-records")
    public Result<List<ExamRecord>> getPersonalRecords(@AuthenticationPrincipal UserPrincipal user) {
        return statisticsService.getPersonalRecords(user);
    }
    
    @GetMapping("/exam-detail/{examRecordId}")
    public Result<Map<String, Object>> getExamDetail(@PathVariable Long examRecordId,
                                                        @AuthenticationPrincipal UserPrincipal user) {
        return statisticsService.getExamDetail(examRecordId, user);
    }
    
    @GetMapping("/ranking/{examId}")
    public Result<Map<String, Object>> getRanking(@PathVariable Long examId,
                                                     @AuthenticationPrincipal UserPrincipal user) {
        return statisticsService.getRanking(examId, user);
    }
    
    @GetMapping("/class")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<Map<String, Object>> getClassStatistics(
            @RequestParam(required = false) Long classId,
            @RequestParam Long examId) {
        return statisticsService.getClassStatistics(classId, examId);
    }
    
    @GetMapping("/wrong-analysis")
    public Result<Map<String, Object>> getWrongQuestionAnalysis(@AuthenticationPrincipal UserPrincipal user) {
        return statisticsService.getWrongQuestionAnalysis(user);
    }
    
    @GetMapping("/personal-trend")
    public Result<Map<String, Object>> getPersonalScoreTrend(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam(defaultValue = "30") int days) {
        return statisticsService.getPersonalScoreTrend(user, days);
    }
    
    @GetMapping("/class-trend")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<Map<String, Object>> getClassScoreTrend(
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long examTemplateId,
            @RequestParam(defaultValue = "30") int days) {
        return statisticsService.getClassScoreTrend(classId, examTemplateId, days);
    }
    
    @GetMapping("/exam-analysis/{examId}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public Result<Map<String, Object>> getExamAnalysis(@PathVariable Long examId) {
        return statisticsService.getExamAnalysis(examId);
    }
}
