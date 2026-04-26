package com.exam.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.common.Result;
import com.exam.dto.AnswerDTO;
import com.exam.entity.*;
import com.exam.mapper.*;
import com.exam.security.UserPrincipal;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExamAnswerService {
    
    private final ExamMapper examMapper;
    private final ExamRecordMapper examRecordMapper;
    private final AnswerRecordMapper answerRecordMapper;
    private final WrongQuestionMapper wrongQuestionMapper;
    private final DraftMapper draftMapper;
    private final QuestionMapper questionMapper;
    private final ExamQuestionMapper examQuestionMapper;
    
    private final ConcurrentMap<String, AnswerCacheEntry> answerCache = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, DraftCacheEntry> draftCache = new ConcurrentHashMap<>();
    
    private static final long CACHE_EXPIRE_MS = 2 * 60 * 60 * 1000;
    
    @Data
    private static class AnswerCacheEntry {
        Long examId;
        Long questionId;
        Long userId;
        String userAnswer;
        long saveTime;
        
        public AnswerCacheEntry(Long examId, Long questionId, Long userId, String userAnswer) {
            this.examId = examId;
            this.questionId = questionId;
            this.userId = userId;
            this.userAnswer = userAnswer;
            this.saveTime = System.currentTimeMillis();
        }
        
        public boolean isExpired() {
            return System.currentTimeMillis() - saveTime > CACHE_EXPIRE_MS;
        }
    }
    
    @Data
    private static class DraftCacheEntry {
        Long examId;
        Long questionId;
        Long userId;
        String content;
        long saveTime;
        
        public DraftCacheEntry(Long examId, Long questionId, Long userId, String content) {
            this.examId = examId;
            this.questionId = questionId;
            this.userId = userId;
            this.content = content;
            this.saveTime = System.currentTimeMillis();
        }
        
        public boolean isExpired() {
            return System.currentTimeMillis() - saveTime > CACHE_EXPIRE_MS;
        }
    }
    
    private String getAnswerKey(Long userId, Long examId, Long questionId) {
        return userId + ":" + examId + ":" + questionId;
    }
    
    private String getDraftKey(Long userId, Long examId, Long questionId) {
        return userId + ":" + examId + ":" + questionId;
    }
    
    @Scheduled(fixedRate = 60000)
    public void cleanExpiredCache() {
        long now = System.currentTimeMillis();
        answerCache.entrySet().removeIf(entry -> entry.getValue().isExpired());
        draftCache.entrySet().removeIf(entry -> entry.getValue().isExpired());
        log.debug("清理过期缓存完成");
    }
    
    @Transactional
    public Result<ExamRecord> startExam(Long examId, UserPrincipal user) {
        Exam exam = examMapper.selectById(examId);
        if (exam == null) {
            return Result.error(4001, "考试不存在");
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (exam.getStartTime() != null && now.isBefore(exam.getStartTime())) {
            return Result.error(4002, "考试未开始");
        }
        if (exam.getEndTime() != null && now.isAfter(exam.getEndTime())) {
            return Result.error(4003, "考试已结束");
        }
        
        ExamRecord existRecord = examRecordMapper.selectOne(
                new LambdaQueryWrapper<ExamRecord>()
                        .eq(ExamRecord::getExamId, examId)
                        .eq(ExamRecord::getUserId, user.getUserId())
        );
        
        if (existRecord != null) {
            if (existRecord.getStatus() == 2) {
                return Result.error(4004, "已提交考试，不可重复提交");
            }
            return Result.success(existRecord);
        }
        
        ExamRecord record = new ExamRecord();
        record.setExamId(examId);
        record.setUserId(user.getUserId());
        record.setUsername(user.getUsername());
        record.setTotalScore(exam.getTotalScore());
        record.setStatus(1);
        record.setStartTime(LocalDateTime.now());
        
        examRecordMapper.insert(record);
        
        return Result.success(record, "考试开始");
    }
    
    public Result<Void> saveAnswer(AnswerDTO answerDTO, UserPrincipal user) {
        String cacheKey = getAnswerKey(user.getUserId(), answerDTO.getExamId(), answerDTO.getQuestionId());
        
        AnswerCacheEntry entry = new AnswerCacheEntry(
                answerDTO.getExamId(),
                answerDTO.getQuestionId(),
                user.getUserId(),
                answerDTO.getUserAnswer()
        );
        
        answerCache.put(cacheKey, entry);
        
        log.info("用户{}保存题目{}答案: {}", user.getUserId(), answerDTO.getQuestionId(), answerDTO.getUserAnswer());
        
        return Result.success();
    }
    
    public Result<Void> saveDraft(AnswerDTO answerDTO, UserPrincipal user) {
        String cacheKey = getDraftKey(user.getUserId(), answerDTO.getExamId(), answerDTO.getQuestionId());
        
        DraftCacheEntry entry = new DraftCacheEntry(
                answerDTO.getExamId(),
                answerDTO.getQuestionId(),
                user.getUserId(),
                answerDTO.getDraft()
        );
        
        draftCache.put(cacheKey, entry);
        
        Draft draft = draftMapper.selectOne(
                new LambdaQueryWrapper<Draft>()
                        .eq(Draft::getExamId, answerDTO.getExamId())
                        .eq(Draft::getUserId, user.getUserId())
                        .eq(Draft::getQuestionId, answerDTO.getQuestionId())
        );
        
        if (draft == null) {
            draft = new Draft();
            draft.setExamId(answerDTO.getExamId());
            draft.setUserId(user.getUserId());
            draft.setQuestionId(answerDTO.getQuestionId());
            draft.setContent(answerDTO.getDraft());
            draftMapper.insert(draft);
        } else {
            draft.setContent(answerDTO.getDraft());
            draftMapper.updateById(draft);
        }
        
        return Result.success();
    }
    
    public Result<Map<String, Object>> getProgress(Long examId, UserPrincipal user) {
        String prefix = user.getUserId() + ":" + examId + ":";
        
        long answeredCount = answerCache.entrySet().stream()
                .filter(entry -> entry.getKey().startsWith(prefix))
                .filter(entry -> entry.getValue().getUserAnswer() != null && !entry.getValue().getUserAnswer().isEmpty())
                .count();
        
        List<ExamQuestion> examQuestions = examQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamQuestion>()
                        .eq(ExamQuestion::getExamId, examId)
        );
        
        int total = examQuestions.size();
        int answered = (int) answeredCount;
        
        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("answered", answered);
        result.put("progress", total > 0 ? (double) answered / total : 0);
        
        return Result.success(result);
    }
    
    @Transactional
    public Result<ExamRecord> submitExam(Long examId, UserPrincipal user) {
        ExamRecord record = examRecordMapper.selectOne(
                new LambdaQueryWrapper<ExamRecord>()
                        .eq(ExamRecord::getExamId, examId)
                        .eq(ExamRecord::getUserId, user.getUserId())
        );
        
        if (record == null) {
            return Result.error("考试记录不存在");
        }
        
        if (record.getStatus() == 2) {
            return Result.success(record);
        }
        
        String prefix = user.getUserId() + ":" + examId + ":";
        
        List<ExamQuestion> examQuestions = examQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamQuestion>()
                        .eq(ExamQuestion::getExamId, examId)
        );
        
        Map<Long, Integer> scoreMap = examQuestions.stream()
                .collect(Collectors.toMap(
                        ExamQuestion::getQuestionId,
                        ExamQuestion::getScore
                ));
        
        List<Long> questionIds = examQuestions.stream()
                .map(ExamQuestion::getQuestionId)
                .toList();
        
        List<Question> questions = questionMapper.selectBatchIds(questionIds);
        Map<Long, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(
                        Question::getId,
                        q -> q
                ));
        
        int totalScore = 0;
        int correctCount = 0;
        int wrongCount = 0;
        
        for (Long questionId : questionIds) {
            String cacheKey = getAnswerKey(user.getUserId(), examId, questionId);
            AnswerCacheEntry cacheEntry = answerCache.get(cacheKey);
            
            String userAnswer = cacheEntry != null ? cacheEntry.getUserAnswer() : null;
            Question question = questionMap.get(questionId);
            String correctAnswer = question != null ? question.getAnswer() : null;
            Integer questionScore = scoreMap.getOrDefault(questionId, 0);
            
            AnswerRecord answerRecord = new AnswerRecord();
            answerRecord.setExamRecordId(record.getId());
            answerRecord.setExamId(examId);
            answerRecord.setUserId(user.getUserId());
            answerRecord.setQuestionId(questionId);
            answerRecord.setUserAnswer(userAnswer);
            answerRecord.setCorrectAnswer(correctAnswer);
            answerRecord.setScore(questionScore);
            
            boolean isCorrect = userAnswer != null && userAnswer.equals(correctAnswer);
            
            if (isCorrect) {
                answerRecord.setUserScore(questionScore);
                answerRecord.setIsCorrect(1);
                totalScore += questionScore;
                correctCount++;
            } else {
                answerRecord.setUserScore(0);
                answerRecord.setIsCorrect(0);
                wrongCount++;
                
                if (userAnswer != null) {
                    WrongQuestion wrongQuestion = wrongQuestionMapper.selectOne(
                            new LambdaQueryWrapper<WrongQuestion>()
                                    .eq(WrongQuestion::getUserId, user.getUserId())
                                    .eq(WrongQuestion::getQuestionId, questionId)
                    );
                    
                    if (wrongQuestion == null) {
                        wrongQuestion = new WrongQuestion();
                        wrongQuestion.setUserId(user.getUserId());
                        wrongQuestion.setQuestionId(questionId);
                        wrongQuestion.setExamRecordId(record.getId());
                        wrongQuestion.setUserAnswer(userAnswer);
                        wrongQuestion.setCorrectAnswer(correctAnswer);
                        wrongQuestion.setWrongCount(1);
                        wrongQuestion.setIsMastered(0);
                        wrongQuestionMapper.insert(wrongQuestion);
                    } else {
                        wrongQuestion.setWrongCount(wrongQuestion.getWrongCount() + 1);
                        wrongQuestion.setUserAnswer(userAnswer);
                        wrongQuestionMapper.updateById(wrongQuestion);
                    }
                }
            }
            
            answerRecordMapper.insert(answerRecord);
        }
        
        record.setScore(totalScore);
        record.setCorrectCount(correctCount);
        record.setWrongCount(wrongCount);
        record.setStatus(2);
        record.setSubmitTime(LocalDateTime.now());
        
        if (record.getStartTime() != null) {
            long duration = Duration.between(record.getStartTime(), record.getSubmitTime()).toSeconds();
            record.setDuration((int) duration);
        }
        
        Exam exam = examMapper.selectById(examId);
        if (exam != null && exam.getPassScore() != null) {
            record.setIsPassed(totalScore >= exam.getPassScore() ? 1 : 0);
        }
        
        examRecordMapper.updateById(record);
        
        answerCache.entrySet().removeIf(entry -> entry.getKey().startsWith(prefix));
        draftCache.entrySet().removeIf(entry -> entry.getKey().startsWith(prefix));
        
        return Result.success(record, "提交成功");
    }
}
