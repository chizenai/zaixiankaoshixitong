package com.exam.controller;

import com.exam.common.Result;
import com.exam.dto.AnswerDTO;
import com.exam.entity.ExamRecord;
import com.exam.security.UserPrincipal;
import com.exam.service.ExamAnswerService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/exam-answer")
@RequiredArgsConstructor
public class ExamAnswerController {
    
    private final ExamAnswerService examAnswerService;
    
    @PostMapping("/start/{examId}")
    public Result<ExamRecord> startExam(@PathVariable Long examId,
                                          @AuthenticationPrincipal UserPrincipal user) {
        return examAnswerService.startExam(examId, user);
    }
    
    @PostMapping("/answer")
    public Result<Void> saveAnswer(@RequestBody AnswerDTO answerDTO,
                                     @AuthenticationPrincipal UserPrincipal user) {
        return examAnswerService.saveAnswer(answerDTO, user);
    }
    
    @PostMapping("/draft")
    public Result<Void> saveDraft(@RequestBody AnswerDTO answerDTO,
                                    @AuthenticationPrincipal UserPrincipal user) {
        return examAnswerService.saveDraft(answerDTO, user);
    }
    
    @GetMapping("/progress/{examId}")
    public Result<Map<String, Object>> getProgress(@PathVariable Long examId,
                                                      @AuthenticationPrincipal UserPrincipal user) {
        return examAnswerService.getProgress(examId, user);
    }
    
    @PostMapping("/submit/{examId}")
    public Result<ExamRecord> submitExam(@PathVariable Long examId,
                                           @AuthenticationPrincipal UserPrincipal user) {
        return examAnswerService.submitExam(examId, user);
    }
}
